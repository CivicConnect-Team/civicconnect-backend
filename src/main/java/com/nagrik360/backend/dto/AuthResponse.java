package com.nagrik360.backend.dto;

import com.nagrik360.backend.constants.USER_ROLE;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthResponse {
    private String jwt;
    private String message;
    private String role;
    private String userId;
    private String email;
    private String fullName;
}