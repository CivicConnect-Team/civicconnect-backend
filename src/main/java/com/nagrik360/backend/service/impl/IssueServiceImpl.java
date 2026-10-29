package com.nagrik360.backend.service.impl;

import com.nagrik360.backend.Model.Department;
import com.nagrik360.backend.Model.Issue;
import com.nagrik360.backend.Model.User;
import com.nagrik360.backend.constants.IssueCategory;
import com.nagrik360.backend.constants.IssuePriority;
import com.nagrik360.backend.constants.IssueStatus;
// import org.springframework.data.mongodb.core.geo.GeoJsonPoint; // Removed

import com.nagrik360.backend.domain.GeoLocation;
import com.nagrik360.backend.domain.StatusUpdate;
import com.nagrik360.backend.dto.IssueRequest;
import com.nagrik360.backend.dto.IssueResponse;
import com.nagrik360.backend.dto.StatusUpdateRequest;
import com.nagrik360.backend.repo.DepartmentRepository;
import com.nagrik360.backend.repo.IssueRepository;
import com.nagrik360.backend.repo.UserRepository;
import com.nagrik360.backend.service.FileUploadService;
import com.nagrik360.backend.service.IssueService;
import com.nagrik360.backend.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.Metrics;
import org.springframework.data.geo.Point;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
@Slf4j
@RequiredArgsConstructor
public class IssueServiceImpl implements IssueService {

    private final IssueRepository issueRepository;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final FileUploadService fileUploadService;
    private final NotificationService notificationService;
    private final MongoTemplate mongoTemplate;

    @Override
    public Issue reportIssue(IssueRequest request, MultipartFile[] files, User reporter) throws IOException {
        log.info("Reporting new issue by user: {}", reporter.getEmail());

        // Validate location
        if (request.getLatitude() == null || request.getLongitude() == null) {
            throw new IllegalArgumentException("Location coordinates are required");
        }

        // Determine priority
        IssuePriority priority = determinePriority(request.getCategory(), request.isEmergency());

        // Create issue
        Issue issue = new Issue();
        issue.setTitle(request.getTitle());
        issue.setDescription(request.getDescription());
        issue.setCategory(request.getCategory());
        issue.setPriority(priority);
        issue.setStatus(IssueStatus.REPORTED);

        // Set location (Issue stores Double[] as [longitude, latitude] for legacy coordinate pairs)
        Double[] location = new Double[]{request.getLongitude(), request.getLatitude()};
        issue.setLocation(location);

        issue.setAddress(request.getAddress());
        issue.setCity(request.getCity());
        issue.setWardNo(request.getWardNo());
        issue.setLandmark(request.getLandmark());
        issue.setPinCode(request.getPinCode());

        // Set reporter info
        issue.setReportedBy(reporter.getId());
        issue.setAnonymous(request.isAnonymous());
        if (!request.isAnonymous()) {
            issue.setContactEmail(request.getContactEmail() != null ? request.getContactEmail() : reporter.getEmail());
            issue.setContactPhone(request.getContactPhone() != null ? request.getContactPhone() : reporter.getMobile());
        }

        // Set timestamps
        issue.setCreatedAt(LocalDateTime.now());
        issue.setUpdatedAt(LocalDateTime.now());

        // Upload files to Cloudinary
        if (files != null && files.length > 0) {
            uploadFilesToIssue(issue, files, reporter);
        }

        // Check for potential duplicates
        List<Issue> potentialDuplicates = findPotentialDuplicates(issue, 0.5); // 500m radius
        if (!potentialDuplicates.isEmpty()) {
            issue.setDuplicateReportCount(potentialDuplicates.size());
            issue.setDuplicateOf(potentialDuplicates.get(0).getId());
            log.info("Potential duplicate found. Existing issue: {}", potentialDuplicates.get(0).getId());
        }

        // Auto-assign to department
        assignToDepartment(issue);

        // Set SLA
        setSlaForIssue(issue);

        // Save issue
        Issue savedIssue = issueRepository.save(issue);

        // Update reporter stats
        updateReporterStats(reporter);

        // Send notifications
        notificationService.sendIssueConfirmation(reporter, savedIssue);
        if (issue.getAssignedTo() != null) {
            notificationService.notifyDepartment(issue.getAssignedTo(), savedIssue);
        }

        log.info("Issue reported successfully. ID: {}", savedIssue.getId());
        return savedIssue;
    }

    private void uploadFilesToIssue(Issue issue, MultipartFile[] files, User reporter) throws IOException {
        List<String> imageUrls = new ArrayList<>();
        List<String> videoUrls = new ArrayList<>();

        for (MultipartFile file : files) {
            try {
                String folderPath = "issues/" + reporter.getId() + "/" + LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                String fileUrl = fileUploadService.uploadFile(file, folderPath);

                if (file.getContentType().startsWith("image/")) {
                    imageUrls.add(fileUrl);
                } else if (file.getContentType().startsWith("video/")) {
                    videoUrls.add(fileUrl);
                }

                log.debug("File uploaded: {}", file.getOriginalFilename());
            } catch (IOException e) {
                log.error("Failed to upload file: {}", file.getOriginalFilename(), e);
                throw e;
            }
        }

        if (!imageUrls.isEmpty()) {
            issue.setImageUrls(imageUrls);
        }
        if (!videoUrls.isEmpty()) {
            issue.setVideoUrls(videoUrls);
        }
    }

    private IssuePriority determinePriority(IssueCategory category, boolean isEmergency) {
        if (isEmergency) {
            return IssuePriority.CRITICAL;
        }

        // Based on problem statement priorities
        switch (category) {
            case POTHOLE: // 12,000 pothole deaths yearly
            case DRAINAGE: // 80% flooding during monsoon
                return IssuePriority.HIGH;
            case WATER_LEAK: // 25% water wastage
                return IssuePriority.HIGH;
            case STREETLIGHT: // Unsafe streets
                return IssuePriority.MEDIUM;
            case GARBAGE:
            case SEWAGE:
                return IssuePriority.MEDIUM;
            default:
                return IssuePriority.LOW;
        }
    }

    private void assignToDepartment(Issue issue) {
        // Find department based on category and ward
        List<Department> departments = departmentRepository.findByHandledCategoriesContaining(issue.getCategory());

        if (!departments.isEmpty()) {
            // Try to find department for specific ward
            Department departmentForWard = departments.stream()
                    .filter(dept -> dept.getWards().contains(issue.getWardNo()))
                    .findFirst()
                    .orElse(null);

            if (departmentForWard != null) {
                issue.setAssignedTo(departmentForWard.getId());
                issue.setStatus(IssueStatus.ASSIGNED);
                log.info("Assigned issue to department: {}", departmentForWard.getName());
            } else if (!departments.isEmpty()) {
                // Assign to first available department for the category
                issue.setAssignedTo(departments.get(0).getId());
                issue.setStatus(IssueStatus.ASSIGNED);
                log.info("Assigned issue to department: {}", departments.get(0).getName());
            }
        }
    }

    private void setSlaForIssue(Issue issue) {
        int slaDays = issue.getPriority().getSlaDays();
        issue.setSlaDays(slaDays);
        issue.setSlaDeadline(LocalDateTime.now().plusDays(slaDays));

        log.debug("Set SLA: {} days, Deadline: {}", slaDays, issue.getSlaDeadline());
    }

    private void updateReporterStats(User reporter) {
        reporter.setTotalIssuesReported(reporter.getTotalIssuesReported() + 1);
        userRepository.save(reporter);
    }

    @Override
    public IssueResponse getIssueById(String issueId) {
        Issue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new RuntimeException("Issue not found"));

        return convertToResponse(issue);
    }

    @Override
    public Page<Issue> getAllIssues(int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return issueRepository.findAll(pageable);
    }

    @Override
    public List<Issue> getNearbyIssues(double latitude, double longitude, double radiusKm) {
        Point point = new Point(longitude, latitude);
        Distance distance = new Distance(radiusKm, Metrics.KILOMETERS);

        Query query = new Query(Criteria.where("location").nearSphere(point).maxDistance(distance.getNormalizedValue()));
        query.limit(50); // Limit results

        return mongoTemplate.find(query, Issue.class);
    }

    @Override
    public Issue updateIssueStatus(String issueId, StatusUpdateRequest request, User updater) {
        Issue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new RuntimeException("Issue not found"));

        // Create status update
        StatusUpdate statusUpdate = new StatusUpdate();
        statusUpdate.setStatus(request.getStatus());
        statusUpdate.setComment(request.getComment());
        statusUpdate.setUpdatedBy(updater.getId());
        statusUpdate.setUpdatedAt(LocalDateTime.now());

        // Add to history
        if (issue.getStatusUpdates() == null) {
            issue.setStatusUpdates(new ArrayList<>());
        }
        issue.getStatusUpdates().add(statusUpdate);

        // Update main status
        issue.setStatus(request.getStatus());
        issue.setUpdatedAt(LocalDateTime.now());

        // Set department remarks if provided
        if (request.getDepartmentRemarks() != null) {
            issue.setDepartmentRemarks(request.getDepartmentRemarks());
        }

        if (request.getWorkOrderNumber() != null) {
            issue.setWorkOrderNumber(request.getWorkOrderNumber());
        }

        if (request.getEstimatedCost() != null) {
            issue.setEstimatedCost(request.getEstimatedCost());
        }

        // Handle resolved status
        if (request.getStatus() == IssueStatus.RESOLVED) {
            issue.setResolvedAt(LocalDateTime.now());

            // Update reporter stats
            User reporter = userRepository.findById(issue.getReportedBy()).orElse(null);
            if (reporter != null) {
                reporter.setTotalIssuesResolved(reporter.getTotalIssuesResolved() + 1);
                userRepository.save(reporter);
            }

            // Update department stats
            if (issue.getAssignedTo() != null) {
                Department department = departmentRepository.findById(issue.getAssignedTo()).orElse(null);
                if (department != null) {
                    department.setTotalResolvedIssues(department.getTotalResolvedIssues() + 1);

                    // Calculate new average resolution time
                    long daysTaken = ChronoUnit.DAYS.between(issue.getCreatedAt(), issue.getResolvedAt());
                    double currentAvg = department.getAverageResolutionTime();
                    long totalResolved = department.getTotalResolvedIssues();

                    double newAvg = ((currentAvg * (totalResolved - 1)) + daysTaken) / totalResolved;
                    department.setAverageResolutionTime(newAvg);

                    departmentRepository.save(department);
                }
            }

            // Send resolution notification
            if (request.isNotifyReporter()) {
                notificationService.sendResolutionNotification(issue);
            }
        }

        Issue updatedIssue = issueRepository.save(issue);

        // Send status update notification
        if (request.isNotifyReporter()) {
            notificationService.sendStatusUpdate(issue.getReportedBy(), updatedIssue);
        }

        log.info("Issue status updated. ID: {}, New Status: {}, Updated By: {}",
                issueId, request.getStatus(), updater.getEmail());

        return updatedIssue;
    }

    @Override
    public Issue upvoteIssue(String issueId, User user) {
        Issue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new RuntimeException("Issue not found"));

        if (issue.getUpvotedBy() == null) {
            issue.setUpvotedBy(new ArrayList<>());
        }

        // Check if user already upvoted
        if (!issue.getUpvotedBy().contains(user.getId())) {
            issue.getUpvotedBy().add(user.getId());
            issue.setUpvoteCount(issue.getUpvoteCount() + 1);

            // Auto-escalate if enough upvotes
            if (issue.getUpvoteCount() >= 10 && issue.getEscalationLevel() == 0) {
                issue.setEscalationLevel(1);
                issue.setStatus(IssueStatus.ESCALATED);
                log.info("Issue escalated due to upvotes. ID: {}", issueId);
            }

            issue = issueRepository.save(issue);
            log.info("User {} upvoted issue {}", user.getEmail(), issueId);
        }

        return issue;
    }

    @Override
    public List<Issue> findPotentialDuplicates(Issue issue, double radiusKm) {
        return issueRepository.findPotentialDuplicates(
                issue.getLocation()[0], // longitude
                issue.getLocation()[1], // latitude
                radiusKm * 1000, // Convert to meters
                issue.getCategory().name()
        );
    }

    @Override
    @Scheduled(cron = "0 0 6 * * ?") // Run daily at 6 AM
    public void checkAndFlagOverdueIssues() {
        LocalDateTime now = LocalDateTime.now();
        List<Issue> overdueIssues = issueRepository.findBySlaDeadlineBeforeAndStatusNot(now, IssueStatus.RESOLVED);

        for (Issue issue : overdueIssues) {
            if (!issue.isOverdue()) {
                issue.setOverdue(true);
                issue.setEscalationLevel(issue.getEscalationLevel() + 1);

                // Send SLA warning
                notificationService.sendSlaWarningNotification(issue);

                issueRepository.save(issue);
                log.warn("Issue marked as overdue. ID: {}, SLA Deadline: {}", issue.getId(), issue.getSlaDeadline());
            }
        }
    }

    @Override
    public Map<String, Object> getIssueStatistics(String period) {
        LocalDateTime endDate = LocalDateTime.now();
        LocalDateTime startDate;

        switch (period.toLowerCase()) {
            case "daily":
                startDate = endDate.minusDays(1);
                break;
            case "weekly":
                startDate = endDate.minusWeeks(1);
                break;
            case "monthly":
                startDate = endDate.minusMonths(1);
                break;
            default:
                startDate = endDate.minusDays(30); // Default to monthly
        }

        Map<String, Object> stats = new HashMap<>();
        stats.put("period", period);
        stats.put("startDate", startDate);
        stats.put("endDate", endDate);

        // Total reported
        long totalReported = issueRepository.countByCreatedAtBetween(startDate, endDate);
        stats.put("totalReported", totalReported);

        // Total resolved
        long totalResolved = issueRepository.countByResolvedAtBetween(startDate, endDate);
        stats.put("totalResolved", totalResolved);

        // Resolution rate
        double resolutionRate = totalReported > 0 ? (double) totalResolved / totalReported * 100 : 0;
        stats.put("resolutionRate", Math.round(resolutionRate * 100.0) / 100.0);

        // By category
        Map<String, Long> byCategory = new HashMap<>();
        for (IssueCategory category : IssueCategory.values()) {
            long count = issueRepository.countByCategory(category);
            byCategory.put(category.getDisplayName(), count);
        }
        stats.put("byCategory", byCategory);

        // By status
        Map<String, Long> byStatus = new HashMap<>();
        for (IssueStatus status : IssueStatus.values()) {
            long count = issueRepository.countByStatus(status);
            byStatus.put(status.getDisplayName(), count);
        }
        stats.put("byStatus", byStatus);

        return stats;
    }

    private IssueResponse convertToResponse(Issue issue) {
        IssueResponse response = new IssueResponse();
        response.setId(issue.getId());
        response.setTitle(issue.getTitle());
        response.setDescription(issue.getDescription());
        response.setCategory(issue.getCategory());
        response.setPriority(issue.getPriority());
        response.setStatus(issue.getStatus());
        // Convert GeoJsonPoint to GeoLocation for API response
        if (issue.getLocation() != null) {
            GeoLocation geoLocation = new GeoLocation(
                issue.getLocation()[0], // longitude
                issue.getLocation()[1]  // latitude
            );
            response.setLocation(geoLocation);
        }
        response.setAddress(issue.getAddress());
        response.setCity(issue.getCity());
        response.setWardNo(issue.getWardNo());
        response.setImageUrls(issue.getImageUrls());
        response.setVideoUrls(issue.getVideoUrls());
        response.setAnonymous(issue.isAnonymous());
        response.setCreatedAt(issue.getCreatedAt());
        response.setUpdatedAt(issue.getUpdatedAt());
        response.setResolvedAt(issue.getResolvedAt());
        response.setSlaDeadline(issue.getSlaDeadline());
        response.setUpvoteCount(issue.getUpvoteCount());
        response.setDuplicateReportCount(issue.getDuplicateReportCount());
        response.setSlaDays(issue.getSlaDays());
        response.setOverdue(issue.isOverdue());
        response.setResolutionRemarks(issue.getResolutionRemarks());
        response.setCitizenRating(issue.getCitizenRating());
        response.setCitizenFeedback(issue.getCitizenFeedback());

        // Calculate days open and remaining
        if (issue.getCreatedAt() != null) {
            long daysOpen = ChronoUnit.DAYS.between(issue.getCreatedAt(), LocalDateTime.now());
            response.setDaysOpen(daysOpen);

            if (issue.getSlaDeadline() != null) {
                long daysRemaining = ChronoUnit.DAYS.between(LocalDateTime.now(), issue.getSlaDeadline());
                response.setDaysRemaining(Math.max(0, daysRemaining));
            }
        }

        // Fetch reporter info if not anonymous
        if (!issue.isAnonymous() && issue.getReportedBy() != null) {
            User reporter = userRepository.findById(issue.getReportedBy()).orElse(null);
            response.setReporter(reporter);
        }

        // Fetch department info
        if (issue.getAssignedTo() != null) {
            Department department = departmentRepository.findById(issue.getAssignedTo()).orElse(null);
            response.setAssignedDepartment(department);
        }

        // Fetch officer info
        if (issue.getAssignedOfficerId() != null) {
            User officer = userRepository.findById(issue.getAssignedOfficerId()).orElse(null);
            response.setAssignedOfficer(officer);
        }

        return response;
    }

    // Other implemented methods...
    @Override
    public Page<Issue> getIssuesByUser(String userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return issueRepository.findByReportedBy(userId, pageable);
    }

    @Override
    public Page<Issue> getIssuesByDepartment(String departmentId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return issueRepository.findByAssignedTo(departmentId, pageable);
    }

    @Override
    public Page<Issue> getIssuesByCategory(String category, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return issueRepository.findByCategory(IssueCategory.valueOf(category), pageable);
    }

    @Override
    public Page<Issue> getIssuesByStatus(String status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return issueRepository.findByStatus(IssueStatus.valueOf(status), pageable);
    }

    @Override
    public Issue addComment(String issueId, String comment, User user) {
        Issue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new RuntimeException("Issue not found"));

        StatusUpdate statusUpdate = new StatusUpdate();
        statusUpdate.setStatus(issue.getStatus()); // Keep same status
        statusUpdate.setComment("Comment: " + comment);
        statusUpdate.setUpdatedBy(user.getId());
        statusUpdate.setUpdatedAt(LocalDateTime.now());
        statusUpdate.setPublic(true);

        if (issue.getStatusUpdates() == null) {
            issue.setStatusUpdates(new ArrayList<>());
        }
        issue.getStatusUpdates().add(statusUpdate);
        issue.setUpdatedAt(LocalDateTime.now());

        return issueRepository.save(issue);
    }

    @Override
    public List<String> uploadAdditionalMedia(String issueId, MultipartFile[] files) throws IOException {
        Issue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new RuntimeException("Issue not found"));

        User reporter = userRepository.findById(issue.getReportedBy())
                .orElseThrow(() -> new RuntimeException("Reporter not found"));

        List<String> uploadedUrls = new ArrayList<>();

        for (MultipartFile file : files) {
            String folderPath = "issues/" + reporter.getId() + "/" + issueId + "/additional";
            String fileUrl = fileUploadService.uploadFile(file, folderPath);
            uploadedUrls.add(fileUrl);

            if (file.getContentType().startsWith("image/")) {
                if (issue.getImageUrls() == null) {
                    issue.setImageUrls(new ArrayList<>());
                }
                issue.getImageUrls().add(fileUrl);
            } else if (file.getContentType().startsWith("video/")) {
                if (issue.getVideoUrls() == null) {
                    issue.setVideoUrls(new ArrayList<>());
                }
                issue.getVideoUrls().add(fileUrl);
            }
        }

        issue.setUpdatedAt(LocalDateTime.now());
        issueRepository.save(issue);

        return uploadedUrls;
    }

    @Override
    public boolean deleteMedia(String issueId, String mediaUrl) throws Exception {
        Issue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new RuntimeException("Issue not found"));

        String publicId = fileUploadService.extractPublicIdFromUrl(mediaUrl);
        if (publicId == null) {
            throw new Exception("Invalid Cloudinary URL");
        }

        boolean deleted = fileUploadService.deleteFile(publicId);

        if (deleted) {
            if (issue.getImageUrls() != null) {
                issue.getImageUrls().remove(mediaUrl);
            }
            if (issue.getVideoUrls() != null) {
                issue.getVideoUrls().remove(mediaUrl);
            }

            issue.setUpdatedAt(LocalDateTime.now());
            issueRepository.save(issue);
        }

        return deleted;
    }

    @Override
    public Issue markAsDuplicate(String issueId, String originalIssueId, User user) {
        Issue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new RuntimeException("Issue not found"));

        Issue originalIssue = issueRepository.findById(originalIssueId)
                .orElseThrow(() -> new RuntimeException("Original issue not found"));

        issue.setStatus(IssueStatus.DUPLICATE);
        issue.setDuplicateOf(originalIssueId);

        // Increment duplicate count on original issue
        originalIssue.setDuplicateReportCount(originalIssue.getDuplicateReportCount() + 1);
        issueRepository.save(originalIssue);

        // Add status update
        StatusUpdate statusUpdate = new StatusUpdate();
        statusUpdate.setStatus(IssueStatus.DUPLICATE);
        statusUpdate.setComment("Marked as duplicate of issue: " + originalIssueId);
        statusUpdate.setUpdatedBy(user.getId());
        statusUpdate.setUpdatedAt(LocalDateTime.now());

        if (issue.getStatusUpdates() == null) {
            issue.setStatusUpdates(new ArrayList<>());
        }
        issue.getStatusUpdates().add(statusUpdate);

        return issueRepository.save(issue);
    }

    @Override
    public Issue reopenIssue(String issueId, String reason, User user) {
        Issue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new RuntimeException("Issue not found"));

        if (issue.getStatus() != IssueStatus.RESOLVED && issue.getStatus() != IssueStatus.CLOSED) {
            throw new RuntimeException("Issue can only be reopened from RESOLVED or CLOSED status");
        }

        issue.setStatus(IssueStatus.REOPENED);
        issue.setUpdatedAt(LocalDateTime.now());

        // Add status update
        StatusUpdate statusUpdate = new StatusUpdate();
        statusUpdate.setStatus(IssueStatus.REOPENED);
        statusUpdate.setComment("Reopened: " + reason);
        statusUpdate.setUpdatedBy(user.getId());
        statusUpdate.setUpdatedAt(LocalDateTime.now());

        if (issue.getStatusUpdates() == null) {
            issue.setStatusUpdates(new ArrayList<>());
        }
        issue.getStatusUpdates().add(statusUpdate);

        // Reset SLA
        issue.setSlaDeadline(LocalDateTime.now().plusDays(issue.getSlaDays()));
        issue.setOverdue(false);

        return issueRepository.save(issue);
    }

    @Override
    public Issue escalateIssue(String issueId, String reason, User user) {
        Issue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new RuntimeException("Issue not found"));

        issue.setStatus(IssueStatus.ESCALATED);
        issue.setEscalationLevel(issue.getEscalationLevel() + 1);
        issue.setUpdatedAt(LocalDateTime.now());

        // Add status update
        StatusUpdate statusUpdate = new StatusUpdate();
        statusUpdate.setStatus(IssueStatus.ESCALATED);
        statusUpdate.setComment("Escalated (Level " + issue.getEscalationLevel() + "): " + reason);
        statusUpdate.setUpdatedBy(user.getId());
        statusUpdate.setUpdatedAt(LocalDateTime.now());

        if (issue.getStatusUpdates() == null) {
            issue.setStatusUpdates(new ArrayList<>());
        }
        issue.getStatusUpdates().add(statusUpdate);

        // Send escalation notification
        notificationService.sendEscalationNotification(issue);

        return issueRepository.save(issue);
    }

    @Override
    public void sendEscalationNotifications() {
        // Implementation for sending escalation notifications
        log.info("Sending escalation notifications");
    }

    @Override
    public long getTotalIssueCount() {
        return issueRepository.count();
    }

    @Override
    public long getResolvedIssueCount() {
        return issueRepository.countByStatus(IssueStatus.RESOLVED);
    }

    @Override
    public long getPendingIssueCount() {
        return issueRepository.count() - getResolvedIssueCount();
    }

    @Override
    public List<Issue> getHotspotIssues(String city, int days) {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(days);

        Query query = new Query();
        query.addCriteria(Criteria.where("city").is(city)
                .and("createdAt").gte(cutoffDate)
                .and("status").ne(IssueStatus.RESOLVED));
        query.limit(100);

        return mongoTemplate.find(query, Issue.class);
    }
}