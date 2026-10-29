package com.nagrik360.backend.controller;

import com.nagrik360.backend.dto.ApiResponse;
import com.nagrik360.backend.dto.DepartmentRequest;
import com.nagrik360.backend.service.DepartmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
@RestController
@RequestMapping("/nagrik360/departments")
@RequiredArgsConstructor
public class DepartmentController {

    private final DepartmentService departmentService;

    @PostMapping
    public ResponseEntity<ApiResponse> createDepartment(@RequestBody DepartmentRequest request) {
        ApiResponse response = new ApiResponse();

        try {
            var department = departmentService.createDepartment(request);
            response.setSuccess(true);
            response.setMessage("Department created successfully");
            response.setData(department);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.setSuccess(false);
            response.setMessage("Error creating department: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping
    public ResponseEntity<ApiResponse> getAllDepartments() {
        ApiResponse response = new ApiResponse();

        try {
            var departments = departmentService.getAllDepartments();
            response.setSuccess(true);
            response.setMessage("Departments retrieved");
            response.setData(departments);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.setSuccess(false);
            response.setMessage("Error retrieving departments: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/{departmentId}")
    public ResponseEntity<ApiResponse> getDepartmentById(@PathVariable String departmentId) {
        ApiResponse response = new ApiResponse();

        try {
            var department = departmentService.getDepartmentById(departmentId);
            response.setSuccess(true);
            response.setMessage("Department retrieved");
            response.setData(department);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.setSuccess(false);
            response.setMessage("Error retrieving department: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PutMapping("/{departmentId}")
    public ResponseEntity<ApiResponse> updateDepartment(
            @PathVariable String departmentId,
            @RequestBody DepartmentRequest request) {

        ApiResponse response = new ApiResponse();

        try {
            var department = departmentService.updateDepartment(departmentId, request);
            response.setSuccess(true);
            response.setMessage("Department updated successfully");
            response.setData(department);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.setSuccess(false);
            response.setMessage("Error updating department: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/{departmentId}/performance")
    public ResponseEntity<ApiResponse> getDepartmentPerformance(@PathVariable String departmentId) {
        ApiResponse response = new ApiResponse();

        try {
            Map<String, Object> performance = departmentService.getDepartmentPerformance(departmentId);
            response.setSuccess(true);
            response.setMessage("Department performance retrieved");
            response.setData(performance);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.setSuccess(false);
            response.setMessage("Error retrieving performance: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/top-performing")
    public ResponseEntity<ApiResponse> getTopPerformingDepartments(
            @RequestParam(defaultValue = "5") int limit) {
        ApiResponse response = new ApiResponse();
        try {
            var departments = departmentService.getTopPerformingDepartments(limit);
            response.setSuccess(true);
            response.setMessage("Top performing departments retrieved");
            response.setData(departments);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.setSuccess(false);
            response.setMessage("Error retrieving top departments: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}