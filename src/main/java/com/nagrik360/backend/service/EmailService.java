package com.nagrik360.backend.service;

public interface EmailService {
    void sendVerificationOtpEmail(String to, String otp, String subject, String text);
    void sendIssueReportEmail(String to, String issueId, String issueTitle);
    void sendStatusUpdateEmail(String to, String issueId, String status, String remarks);
}