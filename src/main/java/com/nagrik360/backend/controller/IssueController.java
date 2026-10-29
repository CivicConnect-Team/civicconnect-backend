package com.nagrik360.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nagrik360.backend.Model.Issue;
import com.nagrik360.backend.Model.User;
import com.nagrik360.backend.dto.ApiResponse;
import com.nagrik360.backend.dto.IssueRequest;
import com.nagrik360.backend.dto.IssueResponse;
import com.nagrik360.backend.dto.StatusUpdateRequest;
import com.nagrik360.backend.service.IssueService;
import com.nagrik360.backend.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/nagrik360/issues")
@RequiredArgsConstructor
@Slf4j
public class IssueController {

    private final IssueService issueService;
    private final UserService userService;
    private final ObjectMapper objectMapper;

    @PostMapping(value = "/report", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse> reportIssue(
            @RequestHeader("Authorization") String jwt,
            @RequestPart("issue") String issueJson,
            @RequestPart(value = "files", required = false) MultipartFile[] files) {

        ApiResponse response = new ApiResponse();

        try {
            log.info("Received issue report request. JWT present: {}", jwt != null && !jwt.isEmpty());
            log.info("Issue JSON: {}", issueJson);
            log.info("Files count: {}", files != null ? files.length : 0);

            // Parse issue JSON
            IssueRequest request;
            try {
                request = objectMapper.readValue(issueJson, IssueRequest.class);
                log.info("Parsed IssueRequest: category={}, title={}", request.getCategory(), request.getTitle());
            } catch (Exception parseEx) {
                log.error("Failed to parse issue JSON: {}", parseEx.getMessage(), parseEx);
                response.setSuccess(false);
                response.setMessage("Invalid request format: " + parseEx.getMessage());
                return ResponseEntity.badRequest().body(response);
            }

            // Get user from JWT
            User reporter;
            try {
                reporter = userService.findUserByJwtToken(jwt);
                log.info("User authenticated: {}", reporter.getEmail());
            } catch (Exception authEx) {
                log.error("Authentication failed: {}", authEx.getMessage());
                response.setSuccess(false);
                response.setMessage("Authentication failed: " + authEx.getMessage());
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }

            // Report issue
            Issue issue = issueService.reportIssue(request, files, reporter);

            response.setSuccess(true);
            response.setMessage("Issue reported successfully!");
            response.setData(issue);

            log.info("Issue reported successfully by user: {}. Issue ID: {}", reporter.getEmail(), issue.getId());
            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            log.error("Validation error: {}", e.getMessage(), e);
            response.setSuccess(false);
            response.setMessage("Validation error: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            log.error("Unexpected error reporting issue: {}", e.getMessage(), e);
            response.setSuccess(false);
            String errorMsg = e.getMessage() != null ? e.getMessage() : "An unexpected error occurred";
            response.setMessage("Failed to report issue: " + errorMsg);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/{issueId}")
    public ResponseEntity<ApiResponse> getIssueById(@PathVariable String issueId) {
        ApiResponse response = new ApiResponse();

        try {
            IssueResponse issue = issueService.getIssueById(issueId);
            response.setSuccess(true);
            response.setMessage("Issue retrieved successfully");
            response.setData(issue);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.setSuccess(false);
            response.setMessage("Error retrieving issue: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/user/my-issues")
    public ResponseEntity<ApiResponse> getUserIssues(
            @RequestHeader("Authorization") String jwt,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        ApiResponse response = new ApiResponse();

        try {
            User user = userService.findUserByJwtToken(jwt);
            Page<Issue> issues = issueService.getIssuesByUser(user.getId(), page, size);

            response.setSuccess(true);
            response.setMessage("User issues retrieved");
            response.setData(issues);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.setSuccess(false);
            response.setMessage("Error retrieving user issues: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/nearby")
    public ResponseEntity<ApiResponse> getNearbyIssues(
            @RequestParam double latitude,
            @RequestParam double longitude,
            @RequestParam(defaultValue = "5") double radiusKm) {

        ApiResponse response = new ApiResponse();

        try {
            List<Issue> issues = issueService.getNearbyIssues(latitude, longitude, radiusKm);
            response.setSuccess(true);
            response.setMessage("Nearby issues retrieved");
            response.setData(issues);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.setSuccess(false);
            response.setMessage("Error retrieving nearby issues: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PutMapping("/{issueId}/status")
    public ResponseEntity<ApiResponse> updateIssueStatus(
            @PathVariable String issueId,
            @RequestBody StatusUpdateRequest request,
            @RequestHeader("Authorization") String jwt) {

        ApiResponse response = new ApiResponse();

        try {
            User updater = userService.findUserByJwtToken(jwt);
            Issue updatedIssue = issueService.updateIssueStatus(issueId, request, updater);

            response.setSuccess(true);
            response.setMessage("Issue status updated successfully");
            response.setData(updatedIssue);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.setSuccess(false);
            response.setMessage("Error updating issue status: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/{issueId}/upvote")
    public ResponseEntity<ApiResponse> upvoteIssue(
            @PathVariable String issueId,
            @RequestHeader("Authorization") String jwt) {

        ApiResponse response = new ApiResponse();

        try {
            User user = userService.findUserByJwtToken(jwt);
            Issue issue = issueService.upvoteIssue(issueId, user);

            response.setSuccess(true);
            response.setMessage("Issue upvoted successfully");
            response.setData(issue);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.setSuccess(false);
            response.setMessage("Error upvoting issue: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping(value = "/{issueId}/media", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse> uploadAdditionalMedia(
            @PathVariable String issueId,
            @RequestParam("files") MultipartFile[] files) {

        ApiResponse response = new ApiResponse();

        try {
            List<String> uploadedUrls = issueService.uploadAdditionalMedia(issueId, files);

            response.setSuccess(true);
            response.setMessage("Media uploaded successfully");
            response.setData(uploadedUrls);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.setSuccess(false);
            response.setMessage("Error uploading media: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/{issueId}/comment")
    public ResponseEntity<ApiResponse> addComment(
            @PathVariable String issueId,
            @RequestParam String comment,
            @RequestHeader("Authorization") String jwt) {

        ApiResponse response = new ApiResponse();

        try {
            User user = userService.findUserByJwtToken(jwt);
            Issue issue = issueService.addComment(issueId, comment, user);

            response.setSuccess(true);
            response.setMessage("Comment added successfully");
            response.setData(issue);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.setSuccess(false);
            response.setMessage("Error adding comment: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse> getIssueStatistics(
            @RequestParam(defaultValue = "monthly") String period) {

        ApiResponse response = new ApiResponse();

        try {
            Map<String, Object> stats = issueService.getIssueStatistics(period);
            response.setSuccess(true);
            response.setMessage("Statistics retrieved");
            response.setData(stats);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.setSuccess(false);
            response.setMessage("Error retrieving statistics: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse> getDashboardStats() {
        ApiResponse response = new ApiResponse();

        try {
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalIssues", issueService.getTotalIssueCount());
            stats.put("resolvedIssues", issueService.getResolvedIssueCount());
            stats.put("pendingIssues", issueService.getPendingIssueCount());
            stats.put("dailyStats", issueService.getIssueStatistics("daily"));
            stats.put("weeklyStats", issueService.getIssueStatistics("weekly"));

            response.setSuccess(true);
            response.setMessage("Dashboard statistics retrieved");
            response.setData(stats);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.setSuccess(false);
            response.setMessage("Error retrieving dashboard stats: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/hotspots")
    public ResponseEntity<ApiResponse> getHotspotIssues(
            @RequestParam String city,
            @RequestParam(defaultValue = "30") int days) {

        ApiResponse response = new ApiResponse();

        try {
            List<Issue> hotspots = issueService.getHotspotIssues(city, days);
            response.setSuccess(true);
            response.setMessage("Hotspot issues retrieved");
            response.setData(hotspots);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.setSuccess(false);
            response.setMessage("Error retrieving hotspots: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}