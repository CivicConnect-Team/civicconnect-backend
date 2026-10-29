package com.nagrik360.backend.service;

import com.nagrik360.backend.Model.Issue;
import com.nagrik360.backend.Model.User;
import com.nagrik360.backend.dto.IssueRequest;
import com.nagrik360.backend.dto.IssueResponse;
import com.nagrik360.backend.dto.StatusUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public interface IssueService {
    Issue reportIssue(IssueRequest request, MultipartFile[] files, User reporter) throws IOException;
    IssueResponse getIssueById(String issueId);
    Page<Issue> getAllIssues(int page, int size, String sortBy, String sortDir);
    Page<Issue> getIssuesByUser(String userId, int page, int size);
    Page<Issue> getIssuesByDepartment(String departmentId, int page, int size);
    Page<Issue> getIssuesByCategory(String category, int page, int size);
    Page<Issue> getIssuesByStatus(String status, int page, int size);
    List<Issue> getNearbyIssues(double latitude, double longitude, double radiusKm);
    Issue updateIssueStatus(String issueId, StatusUpdateRequest request, User updater);
    Issue upvoteIssue(String issueId, User user);
    Issue addComment(String issueId, String comment, User user);
    List<String> uploadAdditionalMedia(String issueId, MultipartFile[] files) throws IOException;
    boolean deleteMedia(String issueId, String mediaUrl) throws Exception;
    List<Issue> findPotentialDuplicates(Issue issue, double radiusKm);
    Issue markAsDuplicate(String issueId, String originalIssueId, User user);
    Issue reopenIssue(String issueId, String reason, User user);
    Issue escalateIssue(String issueId, String reason, User user);
    void checkAndFlagOverdueIssues();
    void sendEscalationNotifications();
    long getTotalIssueCount();
    long getResolvedIssueCount();
    long getPendingIssueCount();
    Map<String, Object> getIssueStatistics(String period); // daily, weekly, monthly
    List<Issue> getHotspotIssues(String city, int days);
}