package com.nagrik360.backend.service;

import com.nagrik360.backend.Model.Issue;
import com.nagrik360.backend.Model.User;

public interface NotificationService {
    void sendIssueConfirmation(User reporter, Issue issue);
    void sendStatusUpdate(String userId, Issue issue);
    void notifyDepartment(String departmentId, Issue issue);
    void sendEscalationNotification(Issue issue);
    void sendSlaWarningNotification(Issue issue);
    void sendResolutionNotification(Issue issue);
    void sendWeeklyReport(String userId);
    void sendMonthlyDepartmentReport(String departmentId);
}