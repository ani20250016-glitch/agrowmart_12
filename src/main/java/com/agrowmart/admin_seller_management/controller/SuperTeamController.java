package com.agrowmart.admin_seller_management.controller;

import com.agrowmart.admin_seller_management.entity.Admin;
import com.agrowmart.admin_seller_management.enums.AdminRole;
import com.agrowmart.admin_seller_management.repository.AdminRepository;
import com.agrowmart.exception.AuthExceptions.BusinessValidationException;
import com.agrowmart.exception.AuthExceptions.CloudinaryOperationException;
import com.agrowmart.exception.AuthExceptions.DuplicateResourceException;
import com.agrowmart.exception.ResourceNotFoundException;
import com.agrowmart.service.CloudinaryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/super/team")
@PreAuthorize("hasAuthority('SUPER_ADMIN')")
public class SuperTeamController {

    private final AdminRepository adminRepository;
    private final CloudinaryService cloudinaryService;
    private final PasswordEncoder passwordEncoder;

    public SuperTeamController(
            AdminRepository adminRepository,
            CloudinaryService cloudinaryService,
            PasswordEncoder passwordEncoder) {
        this.adminRepository = adminRepository;
        this.cloudinaryService = cloudinaryService;
        this.passwordEncoder = passwordEncoder;
    }

    // 1. GET - List all non-deleted team members
    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getTeamMembers() {
        List<Map<String, Object>> members = adminRepository.findByDeletedFalse()
                .stream()
                .map(this::mapAdminToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(members);
    }

    // Helper to keep response shape consistent
    private Map<String, Object> mapAdminToResponse(Admin admin) {
        Map<String, Object> member = new HashMap<>();
        member.put("id", admin.getId());
        member.put("fullName", admin.getFullName());
        member.put("email", admin.getEmail());
        member.put("phone", admin.getPhone());
        member.put("role", admin.getRole().name());
        member.put("photoUrl", admin.getPhotoUrl());
        member.put("active", admin.isActive());
        member.put("createdAt", admin.getCreatedAt());
        return member;
    }

    // 2. POST - Add new team member
    @PostMapping(value = "/add", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Transactional
    public ResponseEntity<Map<String, Object>> addTeamMember(
            @RequestParam("fullName") String fullName,
            @RequestParam("email") String email,
            @RequestParam("phone") String phone,
            @RequestParam("role") String role,
            @RequestParam(value = "password", required = false) String password,
            @RequestParam(value = "photo", required = false) MultipartFile photo) {

        String trimmedEmail = email.trim();
        if (adminRepository.existsByEmail(trimmedEmail)) {
            throw new DuplicateResourceException("This email is already registered.");
        }

        Set<String> allowedRoles = Set.of("ADMIN", "SUB_ADMIN", "EDITOR");
        if (!allowedRoles.contains(role.trim().toUpperCase())) {
            throw new BusinessValidationException("Invalid role. Allowed: ADMIN, SUB_ADMIN, EDITOR");
        }

        Admin newAdmin = new Admin();
        newAdmin.setFullName(fullName.trim());
        newAdmin.setEmail(trimmedEmail);
        newAdmin.setPhone(phone.trim());
        newAdmin.setRole(AdminRole.valueOf(role.trim().toUpperCase()));

        // Password: provided or random
        String rawPassword = (password != null && !password.trim().isEmpty())
                ? password.trim()
                : UUID.randomUUID().toString().substring(0, 12);
        newAdmin.setPasswordHash(passwordEncoder.encode(rawPassword));

        newAdmin.setActive(true);

        // Photo upload
        if (photo != null && !photo.isEmpty()) {
            try {
                newAdmin.setPhotoUrl(cloudinaryService.upload(photo));
            } catch (Exception e) {
                throw new CloudinaryOperationException("Failed to upload photo", e);
            }
        }

        // Set who created this admin
        Admin creator = (Admin) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        newAdmin.setCreatedBy(creator);

        adminRepository.save(newAdmin);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Team member added successfully");
        response.put("id", newAdmin.getId());
        response.put("fullName", newAdmin.getFullName());
        response.put("email", newAdmin.getEmail());
        response.put("role", newAdmin.getRole().name());
        response.put("photoUrl", newAdmin.getPhotoUrl());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 3. PUT - Update any team member (except SUPER_ADMIN)
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Transactional
    public ResponseEntity<Map<String, Object>> updateTeamMember(
            @PathVariable Long id,
            @RequestParam(value = "fullName", required = false) String fullName,
            @RequestParam(value = "phone", required = false) String phone,
            @RequestParam(value = "role", required = false) String role,
            @RequestParam(value = "active", required = false) Boolean active,
            @RequestParam(value = "photo", required = false) MultipartFile photo) {

        Admin admin = adminRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Team member not found with id: " + id));

        if (admin.isSuperAdmin()) {
            throw new BusinessValidationException("Cannot modify SUPER_ADMIN account");
        }

        boolean updated = false;

        if (fullName != null && !fullName.trim().isEmpty()) {
            admin.setFullName(fullName.trim());
            updated = true;
        }

        if (phone != null && !phone.trim().isEmpty()) {
            admin.setPhone(phone.trim());
            updated = true;
        }

        if (role != null && !role.trim().isEmpty()) {
            String r = role.trim().toUpperCase();
            Set<String> allowed = Set.of("ADMIN", "SUB_ADMIN", "EDITOR");
            if (!allowed.contains(r)) {
                throw new BusinessValidationException("Invalid role. Allowed: ADMIN, SUB_ADMIN, EDITOR");
            }
            admin.setRole(AdminRole.valueOf(r));
            updated = true;
        }

        if (active != null) {
            admin.setActive(active);
            updated = true;
        }

        if (photo != null && !photo.isEmpty()) {
            try {
                if (admin.getPhotoUrl() != null && !admin.getPhotoUrl().isBlank()) {
                    cloudinaryService.delete(admin.getPhotoUrl());
                }
                admin.setPhotoUrl(cloudinaryService.upload(photo));
                updated = true;
            } catch (Exception e) {
                throw new CloudinaryOperationException("Failed to process photo", e);
            }
        }

        if (updated) {
            adminRepository.save(admin);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("message", updated ? "Team member updated successfully" : "No changes applied");
        response.putAll(mapAdminToResponse(admin));

        return ResponseEntity.ok(response);
    }

    // 4. DELETE - Soft delete
    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Map<String, Object>> deleteTeamMember(@PathVariable Long id) {
        Admin admin = adminRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Team member not found with id: " + id));

        if (admin.isSuperAdmin()) {
            throw new BusinessValidationException("Cannot delete SUPER_ADMIN account");
        }

        Admin current = (Admin) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (current.getId().equals(id)) {
            throw new BusinessValidationException("Cannot delete your own account");
        }

        admin.markAsDeleted(current);
        adminRepository.save(admin);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Team member deactivated successfully");
        response.put("id", id);

        return ResponseEntity.ok(response);
    }
}