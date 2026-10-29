package com.nagrik360.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DashboardStats {
    private long totalIssues;
    private long resolvedIssues;
    private long pendingIssues;
    private long criticalIssues;
    private double resolutionRate;
    private double averageResolutionTime;

    private Map<String, Long> issuesByCategory;
    private Map<String, Long> issuesByStatus;
    private Map<String, Long> issuesByWard;

    private long totalUsers;
    private long activeUsers;
    private long totalDepartments;

    private Map<String, Long> dailyReportTrend;
    private Map<String, Long> weeklyReportTrend;

    private String mostReportedCategory;
    private String bestPerformingDepartment;
    private String worstPerformingDepartment;

    private long slaViolations;
    private long escalatedIssues;
    private long reopenedIssues;
}