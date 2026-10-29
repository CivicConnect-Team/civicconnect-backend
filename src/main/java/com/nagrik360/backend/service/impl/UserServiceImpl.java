
package com.nagrik360.backend.service.impl;

import com.nagrik360.backend.config.JwtProvider;
import com.nagrik360.backend.constants.USER_ROLE;
import com.nagrik360.backend.domain.Address;
import com.nagrik360.backend.dto.ChangePasswordRequest;
import com.nagrik360.backend.Model.User;
import com.nagrik360.backend.repo.UserRepository;
import com.nagrik360.backend.service.ImageService;
import com.nagrik360.backend.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepo;
    private static final String USER_PREFIX = "admin_";
    private final JwtProvider jwtProvider;
    private final PasswordEncoder passwordEncoder;
    private final ImageService imageService;

    @Override
    public User getUserProfile(String jwt) {
        if (jwt.startsWith("Bearer ")) {
            jwt = jwt.substring(7);
        }

        String email = jwtProvider.getEmailFromToken(jwt);
        return userRepo.findByEmail(email);
    }

    @Override
    public User findUserByJwtToken(String jwt) throws Exception {
        if (jwt == null || !jwt.startsWith("Bearer ")) {
            throw new Exception("Invalid JWT token");
        }

        jwt = jwt.substring(7);

        String email = jwtProvider.getEmailFromToken(jwt);

        return findUserByEmail(email);
    }

    @Override
    public User findUserByEmail(String email) throws Exception {
        User user = userRepo.findByEmail(email);

        if (user == null) {
            throw new Exception("User not found with this email ->" + email);
        }

        return user;
    }

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        if (username.startsWith(USER_PREFIX)) {
            String actualUserName =
                    username.substring(USER_PREFIX.length());

            User user = userRepo.findByEmail(actualUserName);

            if (user != null) {
                return buildUserDetails(
                        user.getEmail(),
                        user.getPassword(),
                        user.getRole()
                );
            }
        } else {
            User user = userRepo.findByEmail(username);

            if (user != null) {
                return buildUserDetails(
                        user.getEmail(),
                        user.getPassword(),
                        user.getRole()
                );
            }
        }

        throw new UsernameNotFoundException(
                "User not found by this email " + username
        );
    }

    @Override
    public User updateUser(String id, User user) throws Exception {

        User existUser = getUserById(id);

        if (user.getFullName() != null && !user.getFullName().isEmpty()) {
            existUser.setFullName(user.getFullName());
        }

        if (user.getMobile() != null && !user.getMobile().isEmpty()) {
            existUser.setMobile(user.getMobile());
        }

        if (user.getEmail() != null && !user.getEmail().isEmpty()) {
            existUser.setEmail(user.getEmail());
        }

        if (user.getOccupation() != null && !user.getOccupation().isEmpty()) {
            existUser.setOccupation(user.getOccupation());
        }

        if (user.getAddress() != null) {
            Address existingAddress = existUser.getAddress();

            if (existingAddress == null) {
                existingAddress = new Address();
            }

            Address newAddress = user.getAddress();

            if (newAddress.getLocality() != null) {
                existingAddress.setLocality(newAddress.getLocality());
            }

            if (newAddress.getCity() != null) {
                existingAddress.setCity(newAddress.getCity());
            }

            if (newAddress.getState() != null) {
                existingAddress.setState(newAddress.getState());
            }

            if (newAddress.getPinCode() != null) {
                existingAddress.setPinCode(newAddress.getPinCode());
            }

            existUser.setAddress(existingAddress);
        }

        return userRepo.save(existUser);
    }

    @Override
    public User getUserById(String id) throws Exception {
        return userRepo.findById(id)
                .orElseThrow(() ->
                        new Exception("User not found by this id ->" + id)
                );
    }

    @Override
    public void deleteUser(String id) throws Exception {
        User existById = getUserById(id);

        if (existById == null) {
            throw new Exception("User does not exist by this id");
        }

        userRepo.deleteById(id);
    }

    @Override
    public User updateUserPassword(
            String id,
            ChangePasswordRequest request
    ) throws Exception {

        User existUser = getUserById(id);

        if (!passwordEncoder.matches(
                request.getOldPassword(),
                existUser.getPassword()
        )) {
            throw new Exception("Old password is incorrect!");
        }

        if (!request.getNewPassword().equals(
                request.getConfirmPassword()
        )) {
            throw new Exception(
                    "New password and confirm password do not match!"
            );
        }

        if (passwordEncoder.matches(
                request.getNewPassword(),
                existUser.getPassword()
        )) {
            throw new Exception(
                    "New password cannot be the same as the old password!"
            );
        }

        existUser.setPassword(
                passwordEncoder.encode(request.getNewPassword())
        );

        return userRepo.save(existUser);
    }

    @Override
    public User updateUserProfilePic(
            String id,
            String jwt,
            MultipartFile profilePic
    ) throws Exception {

        User user;

        if (jwt != null && jwt.startsWith("Bearer ")) {
            jwt = jwt.substring(7);
            user = getUserProfile(jwt);
        } else if (id != null) {
            user = getUserById(id);
        } else {
            throw new IllegalArgumentException(
                    "Either JWT or ID must be provided!"
            );
        }

        String imageUrl = imageService.uploadImage(
                profilePic,
                "user_" + user.getId() + "_profile"
        );

        user.setProfilePic(imageUrl);

        return userRepo.save(user);
    }

    private UserDetails buildUserDetails(
            String email,
            String password,
            USER_ROLE role
    ) {

        if (role == null) {
            role = USER_ROLE.ROLE_USER;
        }

        List<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority(role.toString()));

        return new org.springframework.security.core.userdetails.User(
                email,
                password,
                authorities
        );
    }
}

