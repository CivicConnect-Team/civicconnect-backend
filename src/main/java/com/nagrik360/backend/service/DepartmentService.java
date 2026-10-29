package com.nagrik360.backend.service;

import com.nagrik360.backend.Model.Department;
import com.nagrik360.backend.dto.DepartmentRequest;

import java.util.List;
import java.util.Map;

public interface DepartmentService {
    Department createDepartment(DepartmentRequest request);
    Department updateDepartment(String departmentId, DepartmentRequest request);
    Department getDepartmentById(String departmentId);
    Department getDepartmentByCode(String code);
    List<Department> getAllDepartments();
    List<Department> getDepartmentsByCategory(String category);
    List<Department> getDepartmentsByArea(String area);
    void deleteDepartment(String departmentId);
    Department assignOfficer(String departmentId, String officerId);
    Department removeOfficer(String departmentId, String officerId);
    Map<String, Object> getDepartmentPerformance(String departmentId);
    List<Department> getTopPerformingDepartments(int limit);
    List<Department> getDepartmentsNeedingAttention(int limit);
}