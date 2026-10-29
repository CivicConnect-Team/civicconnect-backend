package com.nagrik360.backend.constants;

public enum IssuePriority {
    LOW("Low", 15),
    MEDIUM("Medium", 7),
    HIGH("High", 3),
    CRITICAL("Critical", 1);

    private final String displayName;
    private final int slaDays;
    IssuePriority(String displayName, int slaDays) {
        this.displayName = displayName;
        this.slaDays = slaDays;
    }
    public String getDisplayName() {
        return displayName;
    }

    public int getSlaDays() {
        return slaDays;
    }
}