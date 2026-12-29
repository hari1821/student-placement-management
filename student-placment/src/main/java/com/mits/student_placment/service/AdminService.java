package com.mits.student_placment.service;

import com.mits.student_placment.dto.AdminLoginRequest;
import com.mits.student_placment.dto.AdminResponse;
import com.mits.student_placment.model.Admin;
import com.mits.student_placment.repository.AdminRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AdminService {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminService(
            AdminRepository adminRepository,
            PasswordEncoder passwordEncoder) {

        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public AdminResponse createAdmin(String name, String email, String password) {

        if (adminRepository.existsByEmail(email)) {
            throw new RuntimeException("Admin email already exists");
        }

        Admin admin = new Admin();

        admin.setFullName(name);
        admin.setEmail(email);
        admin.setPasswordHash(passwordEncoder.encode(password));

        Admin saved = adminRepository.save(admin);

        return new AdminResponse(
                saved.getId(),
                saved.getFullName(),
                saved.getEmail()
        );
    }

    public AdminResponse login(AdminLoginRequest request) {

        Admin admin = adminRepository.findByEmail(request.getEmail());

        if (admin == null ||
                !passwordEncoder.matches(
                        request.getPassword(), admin.getPasswordHash())) {

            throw new RuntimeException("Invalid admin credentials");
        }

        return new AdminResponse(
                admin.getId(),
                admin.getFullName(),
                admin.getEmail()
        );
    }
}