package com.nagrik360.backend.repo;

import com.nagrik360.backend.Model.Department;
import com.nagrik360.backend.constants.IssueCategory;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DepartmentRepository extends MongoRepository<Department, String> {
    Department findByCode(String code);
    Department findByName(String name);
    List<Department> findByHandledCategoriesContaining(IssueCategory category);
    List<Department> findByJurisdictionArea(String area);
    List<Department> findByWardsContaining(String ward);
    List<Department> findByIsActive(boolean isActive);
    boolean existsByCode(String code);
    boolean existsByName(String name);
}