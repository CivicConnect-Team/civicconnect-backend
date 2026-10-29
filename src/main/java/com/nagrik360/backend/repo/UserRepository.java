package com.nagrik360.backend.repo;

import com.nagrik360.backend.Model.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserRepository extends MongoRepository<User, String> {
    User findByEmail(String email);
    List<User> findByRole(String role);
//    List<User> findByCity(String city);
    boolean existsByEmail(String email);
    boolean existsByMobile(String mobile);
}