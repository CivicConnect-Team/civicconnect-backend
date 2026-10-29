package com.nagrik360.backend.Model;

import com.nagrik360.backend.constants.IssueCategory;
import com.nagrik360.backend.constants.IssuePriority;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Document(collection = "departments")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Department {
    @Id
    private String id;

    private String name;
    private String code; // PWD, MCD, DJB, etc.
    private String description;
    private List<IssueCategory> handledCategories = new ArrayList<>();

    // Contact Information
    private String email;
    private String phone;
    private String alternatePhone;
    private String address;
    private String headOfficerName;

    // Jurisdiction
    private String jurisdictionArea; // City/District
    private List<String> wards = new ArrayList<>(); // Ward numbers
    private String zone;

    // Performance Metrics
    private int totalAssignedIssues = 0;
    private int totalResolvedIssues = 0;
    private double averageResolutionTime = 0.0; // in days
    private double satisfactionRating = 0.0;

    // Department Officers
    private List<String> officerIds = new ArrayList<>(); // userIds

    // SLA Configuration
    private int defaultSlaDays = 7;
    private Map<IssuePriority, Integer> prioritySla = new HashMap<>();

    // Department Status
    private boolean isActive = true;
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();

    // Additional Information
    private String website;
    private String workingHours;
    private String emergencyContact;
    private String jurisdictionMapUrl; // URL to jurisdiction map
}