
package com.nagrik360.backend.controller;

import com.nagrik360.backend.Model.User;
import com.nagrik360.backend.dto.ChangePasswordRequest;
import com.nagrik360.backend.repo.UserRepository;
import com.nagrik360.backend.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/nagrik360")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final UserRepository userRepo;

    @GetMapping("/user/profile")
    public ResponseEntity<User> getAllDetails(
            @RequestHeader("Authorization") String jwt
    ) throws Exception {
        User user = userService.findUserByJwtToken(jwt);
        return ResponseEntity.ok(user);
    }

    @PatchMapping("/update")
    public ResponseEntity<User> updateUser(
            @RequestHeader("Authorization") String jwt,
            @RequestBody User user
    ) throws Exception {
        User profile = userService.getUserProfile(jwt);
        User updatedUser = userService.updateUser(profile.getId(), user);
        return ResponseEntity.ok(updatedUser);
    }

    @DeleteMapping("/user/delete")
    public ResponseEntity<Void> deleteUser(
            @PathVariable String id
    ) throws Exception {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/users/{id}/change-password")
    public ResponseEntity<?> changePassword(
            @PathVariable String id,
            @RequestBody ChangePasswordRequest request
    ) {
        try {
            User updatedUser = userService.updateUserPassword(id, request);
            return ResponseEntity.ok("Password updated successfully!");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/user/{id}")
    public ResponseEntity<User> getUserById(
            @PathVariable String id
    ) {
        if (id == null) {
            return ResponseEntity.badRequest().build();
        }

        return userRepo.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PatchMapping(
            value = "/user/update-profile-pic",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<User> updateProfilePic(
            @RequestHeader(value = "Authorization", required = false) String jwt,
            @RequestParam(value = "id", required = false) String id,
            @RequestPart("profileImage") MultipartFile profilePic
    ) throws Exception {
        if (profilePic == null || profilePic.isEmpty()) {
            throw new IllegalArgumentException("Profile image is required!");
        }

        User updatedUser = userService.updateUserProfilePic(
                id,
                jwt,
                profilePic
        );

        return ResponseEntity.ok(updatedUser);
    }
}

