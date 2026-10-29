package com.nagrik360.backend.constants;

public enum IssueStatus {
    REPORTED("Reported"),
    UNDER_REVIEW("Under Review"),
    ASSIGNED("Assigned to Department"),
    IN_PROGRESS("Work in Progress"),
    RESOLVED("Resolved"),
    REJECTED("Rejected"),
    REOPENED("Reopened"),
    ESCALATED("Escalated"),
    DUPLICATE("Duplicate"),
    CLOSED("Closed");
    private final String displayName;
    IssueStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}