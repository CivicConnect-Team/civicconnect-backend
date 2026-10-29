package com.nagrik360.backend.repo;

import com.nagrik360.backend.Model.Issue;
import com.nagrik360.backend.constants.IssueCategory;
import com.nagrik360.backend.constants.IssueStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.geo.Point;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface IssueRepository extends MongoRepository<Issue, String> {

    // Find by reporter
    List<Issue> findByReportedBy(String userId);
    Page<Issue> findByReportedBy(String userId, Pageable pageable);

    // Find by department
    List<Issue> findByAssignedTo(String departmentId);
    Page<Issue> findByAssignedTo(String departmentId, Pageable pageable);

    // Find by officer
    List<Issue> findByAssignedOfficerId(String officerId);

    // Find by status
    List<Issue> findByStatus(IssueStatus status);
    Page<Issue> findByStatus(IssueStatus status, Pageable pageable);

    // Find by category
    List<Issue> findByCategory(IssueCategory category);
    Page<Issue> findByCategory(IssueCategory category, Pageable pageable);

    // Find by city/ward
    List<Issue> findByCity(String city);
    List<Issue> findByWardNo(String wardNo);
    List<Issue> findByCityAndWardNo(String city, String wardNo);

    // Find by priority
    List<Issue> findByPriority(String priority);

    // Find overdue issues
    List<Issue> findBySlaDeadlineBeforeAndStatusNot(LocalDateTime date, IssueStatus status);

    // Find issues created between dates
    List<Issue> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    // Find resolved issues in date range
    List<Issue> findByResolvedAtBetween(LocalDateTime start, LocalDateTime end);

    // Search by title or description
    @Query("{ $or: [ { 'title': { $regex: ?0, $options: 'i' } }, { 'description': { $regex: ?0, $options: 'i' } } ] }")
    List<Issue> searchIssues(String keyword);

    // Count methods
    long countByReportedBy(String userId);
    long countByAssignedTo(String departmentId);
    long countByStatus(IssueStatus status);
    long countByCategory(IssueCategory category);
    long countByCity(String city);
    long countByWardNo(String wardNo);

    // Statistics methods
    long countByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
    long countByResolvedAtBetween(LocalDateTime start, LocalDateTime end);

    // Find issues near location (requires geospatial index)
    @Query("{ 'location': { $near: { $geometry: { type: 'Point', coordinates: [ ?0, ?1 ] }, $maxDistance: ?2 } } }")
    List<Issue> findNearbyIssues(double longitude, double latitude, double maxDistance);

    // Find duplicates in area
    @Query("{ 'location': { $near: { $geometry: { type: 'Point', coordinates: [ ?0, ?1 ] }, $maxDistance: ?2 } }, 'category': ?3, 'status': { $nin: [ 'RESOLVED', 'CLOSED', 'REJECTED' ] } }")
    List<Issue> findPotentialDuplicates(double longitude, double latitude, double maxDistance, String category);
}