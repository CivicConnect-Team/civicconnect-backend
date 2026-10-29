package com.nagrik360.backend.repo;

import com.nagrik360.backend.domain.VerificationCode;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VerificationRepo extends MongoRepository<VerificationCode, String> {
    VerificationCode findByEmail(String email);
    void deleteByEmail(String email);
    void deleteByExpiresAtBefore(java.time.LocalDateTime dateTime);
}