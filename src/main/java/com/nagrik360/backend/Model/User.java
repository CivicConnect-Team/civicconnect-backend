package com.nagrik360.backend.Model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.nagrik360.backend.constants.USER_ROLE;
import com.nagrik360.backend.domain.Address;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "users")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class User {
    @Id
    private String id;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    private String email;
    private String fullName;
    private String mobile;
    private USER_ROLE role;
    private String profilePic;
    private Address address;

    private boolean isEmailVerified = false;
    private boolean isMobileVerified = false;
    private boolean isActive = true;
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime lastLoginAt;
    private int totalIssuesReported = 0;
    private int totalIssuesResolved = 0;

    // Additional fields for user profile
    private String aadharNumber;
    private String voterId;
    private String occupation;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String emergencyContact;
}