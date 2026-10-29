package com.nagrik360.backend.Admin;

import com.nagrik360.backend.constants.USER_ROLE;
import com.nagrik360.backend.Model.User;
import com.nagrik360.backend.repo.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class AdminComponent implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        initializeAdminUser();
    }

    private void initializeAdminUser() {

        List<String> adminEmails = List.of(
                "premmishrasonb@gmail.com"
        );

        for (String email : adminEmails) {

            if (userRepository.findByEmail(email) == null) {

                User adminUser = new User();

                
                adminUser.setPassword(
                        passwordEncoder.encode("Prem@1234")
                );

                adminUser.setFullName("Prem Mishra");
                adminUser.setEmail(email);
                adminUser.setRole(USER_ROLE.ROLE_ADMIN);

                userRepository.save(adminUser);

                System.out.println("Initialized admin: " + email);
            }
        }
    }
}