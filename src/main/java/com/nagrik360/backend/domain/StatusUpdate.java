package com.nagrik360.backend.domain;

import com.nagrik360.backend.constants.IssueStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StatusUpdate {
    private IssueStatus status;
    private String comment;
    private String updatedBy; // userId or departmentId
    private LocalDateTime updatedAt;
    private boolean isPublic = true;
}