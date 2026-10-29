package com.nagrik360.backend.service.impl;

import com.nagrik360.backend.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;

import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Override
    @Async
    public void sendVerificationOtpEmail(String to, String otp, String subject, String text) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(text, true); // true indicates HTML

            mailSender.send(message);
            log.info("Email sent successfully to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
            throw new RuntimeException("Failed to send email");
        }
    }

    @Override
    @Async
    public void sendIssueReportEmail(String to, String issueId, String issueTitle) {
        String subject = "New Issue Reported - Action Required";
        String text = buildIssueReportEmail(issueId, issueTitle);
        sendVerificationOtpEmail(to, "", subject, text);
    }

    @Override
    @Async
    public void sendStatusUpdateEmail(String to, String issueId, String status, String remarks) {
        String subject = "Issue Status Updated";
        String text = buildStatusUpdateEmail(issueId, status, remarks);
        sendVerificationOtpEmail(to, "", subject, text);
    }

    // Department-specific email methods
    @Async
    public void sendDepartmentAssignmentEmail(String officerEmail, String issueId, String issueTitle, String departmentName) {
        String subject = "New Issue Assigned to Your Department";
        String text = buildDepartmentAssignmentEmail(issueId, issueTitle, departmentName);
        sendVerificationOtpEmail(officerEmail, "", subject, text);
    }

    @Async
    public void sendDailyDigestEmail(String officerEmail, String officerName, Map<String, Object> dailyStats) {
        String subject = "Daily Work Digest - " + java.time.LocalDate.now();
        String text = buildDailyDigestEmail(officerName, dailyStats);
        sendVerificationOtpEmail(officerEmail, "", subject, text);
    }

    @Async
    public void sendEscalationEmail(String to, String issueId, String issueTitle, int escalationLevel) {
        String subject = "URGENT: Issue Escalated to Level " + escalationLevel;
        String text = buildEscalationEmail(issueId, issueTitle, escalationLevel);
        sendVerificationOtpEmail(to, "", subject, text);
    }

    private String buildIssueReportEmail(String issueId, String issueTitle) {
        return "<!DOCTYPE html>" +
                "<html>" +
                "<head><meta charset='UTF-8'><title>Issue Report</title></head>" +
                "<body>" +
                "<div style='max-width: 600px; margin: 0 auto; padding: 20px;'>" +
                "<h2>New Issue Report Received</h2>" +
                "<p><strong>Issue ID:</strong> " + issueId + "</p>" +
                "<p><strong>Title:</strong> " + issueTitle + "</p>" +
                "<p>Please review and take necessary action.</p>" +
                "</div>" +
                "</body>" +
                "</html>";
    }

    private String buildDepartmentAssignmentEmail(String issueId, String issueTitle, String departmentName) {
        return "<!DOCTYPE html>" +
                "<html>" +
                "<head><meta charset='UTF-8'><title>Department Assignment</title></head>" +
                "<body>" +
                "<div style='max-width: 600px; margin: 0 auto; padding: 20px;'>" +
                "<h2>New Issue Assigned to " + departmentName + "</h2>" +
                "<p><strong>Issue ID:</strong> " + issueId + "</p>" +
                "<p><strong>Title:</strong> " + issueTitle + "</p>" +
                "<p>Please review and assign to an officer if needed.</p>" +
                "</div>" +
                "</body>" +
                "</html>";
    }

    private String buildDailyDigestEmail(String officerName, Map<String, Object> stats) {
        return "<!DOCTYPE html>" +
                "<html>" +
                "<head><meta charset='UTF-8'><title>Daily Digest</title></head>" +
                "<body>" +
                "<div style='max-width: 600px; margin: 0 auto; padding: 20px;'>" +
                "<h2>Daily Work Digest - " + java.time.LocalDate.now() + "</h2>" +
                "<p>Hello " + officerName + ",</p>" +
                "<h3>Today's Summary:</h3>" +
                "<ul>" +
                "<li>New Issues: " + stats.get("newIssues") + "</li>" +
                "<li>Issues Resolved: " + stats.get("resolvedIssues") + "</li>" +
                "<li>Pending Issues: " + stats.get("pendingIssues") + "</li>" +
                "<li>Overdue Issues: " + stats.get("overdueIssues") + "</li>" +
                "</ul>" +
                "<p>Have a productive day!</p>" +
                "</div>" +
                "</body>" +
                "</html>";
    }
    private String buildStatusUpdateEmail(String issueId, String status, String remarks) {
        return "<!DOCTYPE html>" +
                "<html>" +
                "<head><meta charset='UTF-8'><title>Status Update</title></head>" +
                "<body>" +
                "<div style='max-width: 600px; margin: 0 auto; padding: 20px;'>" +
                "<h2>Issue Status Updated</h2>" +
                "<p><strong>Issue ID:</strong> " + issueId + "</p>" +
                "<p><strong>Status:</strong> " + status + "</p>" +
                "<p><strong>Remarks:</strong> " + remarks + "</p>" +
                "<p>Please check the portal for more details.</p>" +
                "</div>" +
                "</body>" +
                "</html>";
    }
    private String buildEscalationEmail(String issueId, String issueTitle, int escalationLevel) {
        return "<!DOCTYPE html>" +
                "<html>" +
                "<head><meta charset='UTF-8'><title>Issue Escalation</title></head>" +
                "<body>" +
                "<div style='max-width: 600px; margin: 0 auto; padding: 20px;'>" +
                "<h2 style='color: red;'>URGENT: Issue Escalated</h2>" +
                "<p><strong>Issue ID:</strong> " + issueId + "</p>" +
                "<p><strong>Title:</strong> " + issueTitle + "</p>" +
                "<p><strong>Escalation Level:</strong> Level " + escalationLevel + "</p>" +
                "<p>This issue requires immediate attention.</p>" +
                "</div>" +
                "</body>" +
                "</html>";
    }


}