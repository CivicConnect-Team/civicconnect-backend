package com.nagrik360.backend.controller;

import com.nagrik360.backend.dto.*;
import com.nagrik360.backend.constants.USER_ROLE;
import com.nagrik360.backend.repo.UserRepository;
import com.nagrik360.backend.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/nagrik360")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepo;
    private final AuthService authService;

    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> createUserHandler(
            @RequestBody SignUpRequest req) throws Exception {

        AuthResponse res = authService.createUser(req);
        return ResponseEntity.ok(res);
    }

    @PostMapping("/sent/otp")
    public ResponseEntity<ApiResponse> sendOtpHandler(
            @RequestBody LoginOtpRequest req) {

        ApiResponse res = new ApiResponse();
        try {
            authService.sendLoginOtp(req.getEmail());
            res.setMessage("OTP sent successfully");
            return ResponseEntity.ok(res);
        } catch (Exception e) {
            res.setMessage(e.getMessage());
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(res);
        }
    }


    @PostMapping("/login")
    public ResponseEntity<AuthResponse> LoginHandler(
            @RequestBody LoginRequest req,
            HttpServletRequest request) throws Exception {

        String clientIp = authService.getClientIp(request);

        AuthResponse authResponse = authService.signing(req, clientIp);
        authResponse.setMessage("Login Successfully..");

        return ResponseEntity.ok(authResponse);
    }
}