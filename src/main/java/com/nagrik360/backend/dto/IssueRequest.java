package com.nagrik360.backend.dto;

import com.nagrik360.backend.constants.IssueCategory;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class IssueRequest {
    private String title;
    private String description;
    private IssueCategory category;

    // Location
    private Double latitude;
    private Double longitude;
    private String address;
    private String city;
    private String wardNo;
    private String landmark;
    private String pinCode;

    // Contact Information (optional)
    private String contactEmail;
    private String contactPhone;
    private boolean isAnonymous = false;

    // Additional Information
    private String estimatedSeverity; // Low, Medium, High
    private boolean isEmergency = false;
}