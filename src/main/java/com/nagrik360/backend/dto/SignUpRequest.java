package com.nagrik360.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SignUpRequest {
    private String email;
    private String password;
    private String confirmPassword;
    private String fullName;
    private String mobileNumber;
    private String otp;
}