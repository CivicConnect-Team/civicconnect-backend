package com.nagrik360.backend.Model;

import com.nagrik360.backend.constants.IssueCategory;
import com.nagrik360.backend.constants.IssuePriority;
import com.nagrik360.backend.constants.IssueStatus;
import com.nagrik360.backend.domain.GeoLocation;
import com.nagrik360.backend.domain.StatusUpdate;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "issues")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Issue {
    @Id
    private String id;

    private String title;
    private String description;
    private IssueCategory category;
    private IssuePriority priority;
    private IssueStatus status = IssueStatus.REPORTED;

    // Location - Using Double[] for simpler MongoDB serialization (Legacy Coordinate Pairs)
    private Double[] location;
    private String address;
    private String city;
    private String wardNo;
    private String landmark;
    private String pinCode;

    // Media
    private List<String> imageUrls = new ArrayList<>();
    private List<String> videoUrls = new ArrayList<>();
    private List<String> documentUrls = new ArrayList<>();

    // References
    private String reportedBy; // userId
    private String assignedTo; // departmentId
    private String assignedOfficerId; // officer userId

    // Timestamps
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();
    private LocalDateTime resolvedAt;
    private LocalDateTime slaDeadline;

    // Tracking
    private List<StatusUpdate> statusUpdates = new ArrayList<>();
    private int upvoteCount = 0;
    private List<String> upvotedBy = new ArrayList<>(); // userIds
    private int duplicateReportCount = 0;
    private String duplicateOf; // issueId if duplicate

    // SLA and performance metrics
    private int slaDays;
    private boolean isOverdue = false;
    private int escalationLevel = 0;

    // Additional info
    private boolean isAnonymous = false;
    private String contactEmail;
    private String contactPhone;

    // For analytics
    private String resolutionRemarks;
    private int citizenRating; // 1-5
    private String citizenFeedback;

    // Department tracking
    private String departmentRemarks;
    private double estimatedCost;
    private String workOrderNumber;
}