package com.nagrik360.backend.dto;

import com.nagrik360.backend.constants.IssueStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StatusUpdateRequest {
    private IssueStatus status;
    private String comment;
    private boolean notifyReporter = true;
    private String departmentRemarks;
    private String workOrderNumber;
    private Double estimatedCost;
}