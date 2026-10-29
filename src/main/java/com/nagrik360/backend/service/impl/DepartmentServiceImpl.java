package com.nagrik360.backend.service.impl;

import com.nagrik360.backend.Model.Department;
import com.nagrik360.backend.dto.DepartmentRequest;
import com.nagrik360.backend.repo.DepartmentRepository;
import com.nagrik360.backend.service.DepartmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;

    @Override
    public Department createDepartment(DepartmentRequest request) {
        // Check if department with same code already exists
        if (departmentRepository.existsByCode(request.getCode())) {
            throw new RuntimeException("Department with code " + request.getCode() + " already exists");
        }

        // Check if department with same name already exists
        if (departmentRepository.existsByName(request.getName())) {
            throw new RuntimeException("Department with name " + request.getName() + " already exists");
        }

        Department department = new Department();
        department.setName(request.getName());
        department.setCode(request.getCode());
        department.setDescription(request.getDescription());
        department.setHandledCategories(request.getHandledCategories());
        department.setEmail(request.getEmail());
        department.setPhone(request.getPhone());
        department.setAddress(request.getAddress());
        department.setHeadOfficerName(request.getHeadOfficerName());
        department.setJurisdictionArea(request.getJurisdictionArea());
        department.setWards(request.getWards());
        department.setZone(request.getZone());
        department.setDefaultSlaDays(request.getDefaultSlaDays());
        department.setCreatedAt(LocalDateTime.now());
        department.setUpdatedAt(LocalDateTime.now());

        Department savedDepartment = departmentRepository.save(department);
        log.info("Department created: {} ({})", savedDepartment.getName(), savedDepartment.getCode());

        return savedDepartment;
    }

    @Override
    public Department updateDepartment(String departmentId, DepartmentRequest request) {
        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new RuntimeException("Department not found"));

        // Update fields
        if (request.getName() != null) {
            department.setName(request.getName());
        }
        if (request.getDescription() != null) {
            department.setDescription(request.getDescription());
        }
        if (request.getHandledCategories() != null) {
            department.setHandledCategories(request.getHandledCategories());
        }
        if (request.getEmail() != null) {
            department.setEmail(request.getEmail());
        }
        if (request.getPhone() != null) {
            department.setPhone(request.getPhone());
        }
        if (request.getAddress() != null) {
            department.setAddress(request.getAddress());
        }
        if (request.getHeadOfficerName() != null) {
            department.setHeadOfficerName(request.getHeadOfficerName());
        }
        if (request.getJurisdictionArea() != null) {
            department.setJurisdictionArea(request.getJurisdictionArea());
        }
        if (request.getWards() != null) {
            department.setWards(request.getWards());
        }
        if (request.getZone() != null) {
            department.setZone(request.getZone());
        }
        if (request.getDefaultSlaDays() > 0) {
            department.setDefaultSlaDays(request.getDefaultSlaDays());
        }

        department.setUpdatedAt(LocalDateTime.now());

        return departmentRepository.save(department);
    }

    @Override
    public Department getDepartmentById(String departmentId) {
        return departmentRepository.findById(departmentId)
                .orElseThrow(() -> new RuntimeException("Department not found"));
    }

    @Override
    public Department getDepartmentByCode(String code) {
        return departmentRepository.findByCode(code);
    }

    @Override
    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }

    @Override
    public List<Department> getDepartmentsByCategory(String category) {
        return departmentRepository.findByHandledCategoriesContaining(
                com.nagrik360.backend.constants.IssueCategory.valueOf(category)
        );
    }

    @Override
    public List<Department> getDepartmentsByArea(String area) {
        return departmentRepository.findByJurisdictionArea(area);
    }

    @Override
    public void deleteDepartment(String departmentId) {
        Department department = getDepartmentById(departmentId);
        department.setActive(false);
        department.setUpdatedAt(LocalDateTime.now());
        departmentRepository.save(department);
        log.info("Department deactivated: {}", department.getName());
    }

    @Override
    public Department assignOfficer(String departmentId, String officerId) {
        Department department = getDepartmentById(departmentId);

        if (!department.getOfficerIds().contains(officerId)) {
            department.getOfficerIds().add(officerId);
            department.setUpdatedAt(LocalDateTime.now());
            department = departmentRepository.save(department);
            log.info("Officer {} assigned to department {}", officerId, department.getName());
        }

        return department;
    }

    @Override
    public Department removeOfficer(String departmentId, String officerId) {
        Department department = getDepartmentById(departmentId);

        department.getOfficerIds().remove(officerId);
        department.setUpdatedAt(LocalDateTime.now());

        return departmentRepository.save(department);
    }

    @Override
    public Map<String, Object> getDepartmentPerformance(String departmentId) {
        Department department = getDepartmentById(departmentId);

        // Calculate performance metrics
        int totalAssigned = department.getTotalAssignedIssues();
        int totalResolved = department.getTotalResolvedIssues();
        double resolutionRate = totalAssigned > 0 ? (double) totalResolved / totalAssigned * 100 : 0;
        double avgResolutionTime = department.getAverageResolutionTime();
        double satisfactionRating = department.getSatisfactionRating();

        // Create performance map
        Map<String, Object> performance = new java.util.HashMap<>();
        performance.put("departmentName", department.getName());
        performance.put("departmentCode", department.getCode());
        performance.put("totalAssignedIssues", totalAssigned);
        performance.put("totalResolvedIssues", totalResolved);
        performance.put("pendingIssues", totalAssigned - totalResolved);
        performance.put("resolutionRate", Math.round(resolutionRate * 100.0) / 100.0);
        performance.put("averageResolutionTime", Math.round(avgResolutionTime * 100.0) / 100.0);
        performance.put("satisfactionRating", Math.round(satisfactionRating * 100.0) / 100.0);
        performance.put("officerCount", department.getOfficerIds().size());
        performance.put("isActive", department.isActive());

        // Performance rating
        String performanceRating;
        if (resolutionRate >= 80 && avgResolutionTime <= department.getDefaultSlaDays() && satisfactionRating >= 4.0) {
            performanceRating = "Excellent";
        } else if (resolutionRate >= 60 && avgResolutionTime <= department.getDefaultSlaDays() * 1.5 && satisfactionRating >= 3.0) {
            performanceRating = "Good";
        } else if (resolutionRate >= 40 && avgResolutionTime <= department.getDefaultSlaDays() * 2 && satisfactionRating >= 2.0) {
            performanceRating = "Average";
        } else {
            performanceRating = "Needs Improvement";
        }

        performance.put("performanceRating", performanceRating);

        return performance;
    }

    @Override
    public List<Department> getTopPerformingDepartments(int limit) {
        List<Department> allDepartments = departmentRepository.findByIsActive(true);

        return allDepartments.stream()
                .filter(dept -> dept.getTotalAssignedIssues() > 0)
                .sorted((d1, d2) -> {
                    // Sort by resolution rate
                    double rate1 = (double) d1.getTotalResolvedIssues() / d1.getTotalAssignedIssues();
                    double rate2 = (double) d2.getTotalResolvedIssues() / d2.getTotalAssignedIssues();
                    return Double.compare(rate2, rate1);
                })
                .limit(limit)
                .collect(Collectors.toList());
    }

    @Override
    public List<Department> getDepartmentsNeedingAttention(int limit) {
        List<Department> allDepartments = departmentRepository.findByIsActive(true);

        return allDepartments.stream()
                .filter(dept -> dept.getTotalAssignedIssues() > 0)
                .sorted((d1, d2) -> {
                    // Sort by pending issues (descending)
                    int pending1 = d1.getTotalAssignedIssues() - d1.getTotalResolvedIssues();
                    int pending2 = d2.getTotalAssignedIssues() - d2.getTotalResolvedIssues();
                    return Integer.compare(pending2, pending1);
                })
                .limit(limit)
                .collect(Collectors.toList());
    }
}