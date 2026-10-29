package com.nagrik360.backend.service;

import com.nagrik360.backend.dto.AuthResponse;
import com.nagrik360.backend.dto.LoginRequest;
import com.nagrik360.backend.dto.SignUpRequest;
import jakarta.servlet.http.HttpServletRequest;

public interface AuthService {
    AuthResponse createUser(SignUpRequest req) throws Exception;
    void sendLoginOtp(String email) throws Exception;
    AuthResponse signing(LoginRequest request, String clientIp);
    String getClientIp(HttpServletRequest request);
}