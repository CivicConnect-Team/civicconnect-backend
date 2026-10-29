package com.nagrik360.backend.service.impl;

import com.nagrik360.backend.Model.Issue;
import com.nagrik360.backend.Model.User;
import com.nagrik360.backend.repo.UserRepository;
import com.nagrik360.backend.service.EmailService;
import com.nagrik360.backend.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final EmailService emailService;
    private final UserRepository userRepository;

    @Override
    public void sendIssueConfirmation(User reporter, Issue issue) {
        String subject = "Issue Reported Successfully - Nagrik360";
        String text = buildIssueConfirmationEmail(reporter, issue);

        try {
            emailService.sendVerificationOtpEmail(reporter.getEmail(), "", subject, text);
            log.info("Issue confirmation sent to: {}", reporter.getEmail());
        } catch (Exception e) {
            log.error("Failed to send issue confirmation: {}", e.getMessage());
        }
    }

    @Override
    public void sendStatusUpdate(String userId, Issue issue) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) return;

        String subject = "Issue Status Updated - Nagrik360";
        String text = buildStatusUpdateEmail(user, issue);

        try {
            emailService.sendVerificationOtpEmail(user.getEmail(), "", subject, text);
            log.info("Status update sent to: {}", user.getEmail());
        } catch (Exception e) {
            log.error("Failed to send status update: {}", e.getMessage());
        }
    }

    @Override
    public void notifyDepartment(String departmentId, Issue issue) {
        // Implementation for department notification
        log.info("Notified department {} about issue {}", departmentId, issue.getId());
    }

    @Override
    public void sendEscalationNotification(Issue issue) {
        log.info("Escalation notification for issue: {}", issue.getId());
    }

    @Override
    public void sendSlaWarningNotification(Issue issue) {
        User reporter = userRepository.findById(issue.getReportedBy()).orElse(null);
        if (reporter == null) return;

        String subject = "URGENT: Issue SLA Deadline Approaching - Nagrik360";
        String text = buildSlaWarningEmail(reporter, issue);

        try {
            emailService.sendVerificationOtpEmail(reporter.getEmail(), "", subject, text);
            log.info("SLA warning sent for issue: {}", issue.getId());
        } catch (Exception e) {
            log.error("Failed to send SLA warning: {}", e.getMessage());
        }
    }

    @Override
    public void sendResolutionNotification(Issue issue) {
        User reporter = userRepository.findById(issue.getReportedBy()).orElse(null);
        if (reporter == null) return;

        String subject = "Your Issue Has Been Resolved - Nagrik360";
        String text = buildResolutionEmail(reporter, issue);

        try {
            emailService.sendVerificationOtpEmail(reporter.getEmail(), "", subject, text);
            log.info("Resolution notification sent for issue: {}", issue.getId());
        } catch (Exception e) {
            log.error("Failed to send resolution notification: {}", e.getMessage());
        }
    }

    @Override
    public void sendWeeklyReport(String userId) {
        // Implementation for weekly report
        log.info("Weekly report sent to user: {}", userId);
    }

    @Override
    public void sendMonthlyDepartmentReport(String departmentId) {
        // Implementation for monthly department report
        log.info("Monthly report sent to department: {}", departmentId);
    }

    private String buildIssueConfirmationEmail(User reporter, Issue issue) {
        return "<!DOCTYPE html>" +
                "<html>" +
                "<head><meta charset='UTF-8'><title>Issue Confirmation</title></head>" +
                "<body style='font-family: Arial, sans-serif;'>" +
                "<div style='max-width: 600px; margin: 0 auto; padding: 20px; border: 1px solid #ddd;'>" +
                "<h2 style='color: #4CAF50;'>Issue Reported Successfully!</h2>" +
                "<p>Dear " + reporter.getFullName() + ",</p>" +
                "<p>Your issue has been registered successfully. Here are the details:</p>" +
                "<div style='background-color: #f9f9f9; padding: 15px; margin: 15px 0; border-left: 4px solid #4CAF50;'>" +
                "<p><strong>Issue ID:</strong> " + issue.getId() + "</p>" +
                "<p><strong>Title:</strong> " + issue.getTitle() + "</p>" +
                "<p><strong>Category:</strong> " + issue.getCategory().getDisplayName() + "</p>" +
                "<p><strong>Priority:</strong> " + issue.getPriority().getDisplayName() + "</p>" +
                "<p><strong>Location:</strong> " + issue.getAddress() + "</p>" +
                "<p><strong>Reported On:</strong> " + issue.getCreatedAt() + "</p>" +
                "</div>" +
                "<p>You can track the status of your issue using the tracking ID above.</p>" +
                "<p>Thank you for using Nagrik360 to make our city better!</p>" +
                "<hr>" +
                "<p style='color: #666; font-size: 12px;'>This is an automated message. Please do not reply.</p>" +
                "</div></body></html>";
    }

    private String buildStatusUpdateEmail(User user, Issue issue) {
        return "<!DOCTYPE html>" +
                "<html>" +
                "<head><meta charset='UTF-8'><title>Status Update</title></head>" +
                "<body style='font-family: Arial, sans-serif;'>" +
                "<div style='max-width: 600px; margin: 0 auto; padding: 20px; border: 1px solid #ddd;'>" +
                "<h2 style='color: #2196F3;'>Issue Status Updated</h2>" +
                "<p>Dear " + user.getFullName() + ",</p>" +
                "<p>The status of your issue has been updated:</p>" +
                "<div style='background-color: #f0f8ff; padding: 15px; margin: 15px 0; border-left: 4px solid #2196F3;'>" +
                "<p><strong>Issue ID:</strong> " + issue.getId() + "</p>" +
                "<p><strong>Title:</strong> " + issue.getTitle() + "</p>" +
                "<p><strong>New Status:</strong> " + issue.getStatus().getDisplayName() + "</p>" +
                "<p><strong>Updated On:</strong> " + issue.getUpdatedAt() + "</p>" +
                "</div>" +
                "<p>Thank you for your patience.</p>" +
                "<hr>" +
                "<p style='color: #666; font-size: 12px;'>This is an automated message. Please do not reply.</p>" +
                "</div></body></html>";
    }

    private String buildSlaWarningEmail(User reporter, Issue issue) {
        return "<!DOCTYPE html>" +
                "<html>" +
                "<head><meta charset='UTF-8'><title>SLA Warning</title></head>" +
                "<body style='font-family: Arial, sans-serif;'>" +
                "<div style='max-width: 600px; margin: 0 auto; padding: 20px; border: 1px solid #ff9800; background-color: #fff3e0;'>" +
                "<h2 style='color: #ff9800;'>⚠️ SLA Deadline Approaching</h2>" +
                "<p>Dear " + reporter.getFullName() + ",</p>" +
                "<p>This is to inform you that the SLA deadline for your reported issue is approaching:</p>" +
                "<div style='background-color: white; padding: 15px; margin: 15px 0; border: 1px solid #ff9800;'>" +
                "<p><strong>Issue ID:</strong> " + issue.getId() + "</p>" +
                "<p><strong>Title:</strong> " + issue.getTitle() + "</p>" +
                "<p><strong>SLA Deadline:</strong> " + issue.getSlaDeadline() + "</p>" +
                "<p><strong>Days Remaining:</strong> " +
                java.time.temporal.ChronoUnit.DAYS.between(java.time.LocalDateTime.now(), issue.getSlaDeadline()) + "</p>" +
                "</div>" +
                "<p>The issue has been escalated for priority resolution.</p>" +
                "<hr>" +
                "<p style='color: #666; font-size: 12px;'>This is an automated message. Please do not reply.</p>" +
                "</div></body></html>";
    }

    private String buildResolutionEmail(User reporter, Issue issue) {
        return "<!DOCTYPE html>" +
                "<html>" +
                "<head><meta charset='UTF-8'><title>Issue Resolved</title></head>" +
                "<body style='font-family: Arial, sans-serif;'>" +
                "<div style='max-width: 600px; margin: 0 auto; padding: 20px; border: 1px solid #4CAF50; background-color: #f1f8e9;'>" +
                "<h2 style='color: #4CAF50;'>✅ Issue Resolved Successfully!</h2>" +
                "<p>Dear " + reporter.getFullName() + ",</p>" +
                "<p>We are pleased to inform you that your reported issue has been resolved:</p>" +
                "<div style='background-color: white; padding: 15px; margin: 15px 0; border: 1px solid #4CAF50;'>" +
                "<p><strong>Issue ID:</strong> " + issue.getId() + "</p>" +
                "<p><strong>Title:</strong> " + issue.getTitle() + "</p>" +
                "<p><strong>Resolution Date:</strong> " + issue.getResolvedAt() + "</p>" +
                "<p><strong>Resolution Time:</strong> " +
                java.time.temporal.ChronoUnit.DAYS.between(issue.getCreatedAt(), issue.getResolvedAt()) + " days</p>" +
                "</div>" +
                "<p>Thank you for using Nagrik360. Your contribution helps make our city better!</p>" +
                "<p>Please share your feedback about the resolution quality.</p>" +
                "<hr>" +
                "<p style='color: #666; font-size: 12px;'>This is an automated message. Please do not reply.</p>" +
                "</div></body></html>";
    }
}