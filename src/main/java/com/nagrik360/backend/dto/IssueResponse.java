package com.nagrik360.backend.dto;

import com.nagrik360.backend.Model.Department;
import com.nagrik360.backend.Model.User;
import com.nagrik360.backend.constants.IssueCategory;
import com.nagrik360.backend.constants.IssuePriority;
import com.nagrik360.backend.constants.IssueStatus;
import com.nagrik360.backend.domain.GeoLocation;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class IssueResponse {
    private String id;
    private String title;
    private String description;
    private IssueCategory category;
    private IssuePriority priority;
    private IssueStatus status;

    // Location
    private GeoLocation location;
    private String address;
    private String city;
    private String wardNo;

    // Media
    private List<String> imageUrls;
    private List<String> videoUrls;

    // User Information
    private User reporter;
    private boolean isAnonymous;

    // Department Information
    private Department assignedDepartment;
    private User assignedOfficer;

    // Timestamps
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime resolvedAt;
    private LocalDateTime slaDeadline;

    // Tracking
    private int upvoteCount;
    private boolean hasUpvoted;
    private int duplicateReportCount;

    // SLA
    private int slaDays;
    private boolean isOverdue;
    private long daysOpen;
    private long daysRemaining;

    // Performance
    private String resolutionRemarks;
    private int citizenRating;
    private String citizenFeedback;
}