package com.agrowmart.admin_seller_management.controller;

import com.agrowmart.admin_seller_management.dto.LoginRequest;
import com.agrowmart.admin_seller_management.entity.Admin;
import com.agrowmart.admin_seller_management.repository.AdminRepository;
import com.agrowmart.admin_seller_management.service.EmailService;
import com.agrowmart.exception.AuthExceptions.BusinessValidationException;
import com.agrowmart.exception.AuthExceptions.CloudinaryOperationException;
import com.agrowmart.service.CloudinaryService;
import com.agrowmart.util.JwtUtil;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/auth")
public class AdminAuthController {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final EmailService emailService;
    private final CloudinaryService cloudinaryService;  // ← Added for photo update

    public AdminAuthController(
            AdminRepository adminRepository,
            PasswordEncoder passwordEncoder,
            JwtUtil jwtUtil,
            EmailService emailService,
            CloudinaryService cloudinaryService) {
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.emailService = emailService;
        this.cloudinaryService = cloudinaryService;
    }

    // 1. Login - Returns token + safe profile fields
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
    	// 1. Find admin (use orElseThrow → clean)
        Admin admin = adminRepository.findByEmail(request.email().trim())
                .orElseThrow(() -> new BusinessValidationException("Invalid email or password"));

        // 2. Password check – throw same exception for both cases (security: timing attack protection)
        if (!passwordEncoder.matches(request.password(), admin.getPasswordHash())) {
            throw new BusinessValidationException("Invalid email or password");
        }
        if (!admin.isActive() || admin.isDeleted()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Account inactive or deleted"));
        }

        String token = jwtUtil.generateTokenForAdmin(admin);

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("id", admin.getId());
        response.put("fullName", admin.getFullName());
        response.put("email", admin.getEmail());
        response.put("role", admin.getRole().name());
        response.put("photoUrl", admin.getPhotoUrl());
        return ResponseEntity.ok(response);
    }

    // 2. Forgot Password - Send reset link (security: always same message)
    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, String>> forgotPassword(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        if (email == null || email.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Email is required"));
        }

        Admin admin = adminRepository.findByEmail(email.trim()).orElse(null);

        // Always return same message (security best practice)
        if (admin == null || !admin.isActive() || admin.isDeleted()) {
            return ResponseEntity.ok(Map.of("message", "If the email exists, a reset link has been sent."));
        }

        String resetToken = UUID.randomUUID().toString();

        // TODO: Save resetToken + expiry to DB (add fields to Admin entity)
        // admin.setResetToken(resetToken);
        // admin.setResetTokenExpiry(LocalDateTime.now().plusHours(2));
        // adminRepository.save(admin);

        String resetLink = "https://agrowmart.vercel.app/admin/reset-password?token=" + resetToken + "&email=" + email;

        emailService.sendSimpleEmail(
                email,
                "AgrowMart Admin - Password Reset Request",
                "Hello,\n\nYou requested a password reset.\n" +
                        "Click this link to reset your password:\n" + resetLink +
                        "\n\nThis link is valid for 2 hours.\n\n" +
                        "If you did not request this, please ignore this email."
        );

        return ResponseEntity.ok(Map.of("message", "If the email exists, a reset link has been sent."));
    }

    // 3. GET - View my own profile (only logged-in admin)
    @GetMapping("/profile")
    public ResponseEntity<Map<String, Object>> getMyProfile() {
        Admin admin = getCurrentAdmin();

        Map<String, Object> profile = new HashMap<>();
        profile.put("id", admin.getId());
        profile.put("fullName", admin.getFullName());
        profile.put("email", admin.getEmail());
        profile.put("phone", admin.getPhone() != null ? admin.getPhone() : "");
        profile.put("role", admin.getRole().name());
        profile.put("photoUrl", admin.getPhotoUrl() != null ? admin.getPhotoUrl() : "");
        profile.put("active", admin.isActive());
        profile.put("createdAt", admin.getCreatedAt());

        return ResponseEntity.ok(profile);
    }
    @PutMapping(value = "/profile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Transactional
    public ResponseEntity<Map<String, Object>> updateMyProfile(
            @RequestParam(value = "fullName", required = false) String fullName,
            @RequestParam(value = "phone", required = false) String phone,
            @RequestParam(value = "photo", required = false) MultipartFile photo) {

        Admin admin = getCurrentAdmin();
        Map<String, Object> response = new HashMap<>();
        boolean hasUpdate = false;

        // FullName
        if (fullName != null && !fullName.trim().isEmpty()) {
            String newName = fullName.trim();
            if (!newName.equals(admin.getFullName())) {
                admin.setFullName(newName);
                hasUpdate = true;
            }
        }

        // Phone – now allowed (simple version)
        if (phone != null && !phone.trim().isEmpty()) {
            String newPhone = phone.trim();
            // Basic format check (you can make it stricter)
            if (!newPhone.matches("^[+]?[0-9]{10,15}$")) {
                throw new BusinessValidationException("Invalid phone number format");
            }
            // Optional: check if already used by another admin
            if (!newPhone.equals(admin.getPhone())) {
                if (adminRepository.existsByPhoneAndIdNot(newPhone, admin.getId())) {
                    throw new BusinessValidationException("This phone number is already in use by another admin");
                }
                admin.setPhone(newPhone);
                hasUpdate = true;
            }
        }

        // Photo
        if (photo != null && !photo.isEmpty()) {
            try {
                if (admin.getPhotoUrl() != null && !admin.getPhotoUrl().isBlank()) {
                    cloudinaryService.delete(admin.getPhotoUrl());
                }
                String newUrl = cloudinaryService.upload(photo);
                admin.setPhotoUrl(newUrl);
                hasUpdate = true;
            } catch (Exception e) {
                throw new CloudinaryOperationException("Failed to update profile photo", e);
            }
        }

        if (hasUpdate) {
            admin.setUpdatedAt(LocalDateTime.now());
            adminRepository.save(admin);
            response.put("message", "Profile updated successfully");
        } else {
            response.put("message", "No valid changes provided");
        }

        // Return updated data
        response.put("id", admin.getId());
        response.put("fullName", admin.getFullName());
        response.put("email", admin.getEmail());
        response.put("phone", admin.getPhone() != null ? admin.getPhone() : "");
        response.put("photoUrl", admin.getPhotoUrl() != null ? admin.getPhotoUrl() : "");
        response.put("role", admin.getRole().name());
        response.put("active", admin.isActive());

        return ResponseEntity.ok(response);
    }

    // Helper: Get current authenticated admin
    private Admin getCurrentAdmin() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof Admin) {
            return (Admin) principal;
        }
        throw new IllegalStateException("Authenticated principal is not an Admin entity");
    }
}