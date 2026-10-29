package com.nagrik360.backend.dto;

import com.nagrik360.backend.constants.IssueCategory;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DepartmentRequest {
    private String name;
    private String code;
    private String description;
    private List<IssueCategory> handledCategories;

    // Contact Information
    private String email;
    private String phone;
    private String address;
    private String headOfficerName;

    // Jurisdiction
    private String jurisdictionArea;
    private List<String> wards;
    private String zone;

    // SLA Configuration
    private int defaultSlaDays;
}