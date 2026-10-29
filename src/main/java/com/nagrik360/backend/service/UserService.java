package com.nagrik360.backend.service;

import com.nagrik360.backend.dto.ChangePasswordRequest;
import com.nagrik360.backend.Model.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.multipart.MultipartFile;

public interface UserService extends UserDetailsService {
    User getUserProfile(String jwt);
    User findUserByJwtToken(String jwt) throws Exception;
    User findUserByEmail(String email) throws Exception;
    User updateUser(String id, User user) throws Exception;
    User getUserById(String id) throws Exception;
    void deleteUser(String id) throws Exception;
    User updateUserPassword(String id, ChangePasswordRequest request) throws Exception;
    User updateUserProfilePic(String id, String jwt, MultipartFile profilePic) throws Exception;
}