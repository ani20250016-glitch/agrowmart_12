package com.agrowmart.controller;

import com.agrowmart.admin_seller_management.enums.AccountStatus;
import com.agrowmart.dto.auth.*;
import com.agrowmart.dto.auth.farmer.*;
import com.agrowmart.entity.FarmerProfile;
import com.agrowmart.entity.User;
import com.agrowmart.entity.order.Order.OrderStatus;
import com.agrowmart.enums.OtpPurpose;
import com.agrowmart.exception.AuthExceptions.AuthenticationFailedException;
import com.agrowmart.exception.AuthExceptions.BusinessValidationException;
import com.agrowmart.repository.OrderRepository;
import com.agrowmart.service.FarmerAuthService;
import jakarta.validation.Valid;
import org.apache.tomcat.util.http.fileupload.FileUploadException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * Farmer-only Auth & Profile Controller
 * All endpoints are protected and restricted to role = FARMER
 */
@RestController
@RequestMapping("/api/auth/farmer")
public class FarmerAuthController {

    private static final Logger log = LoggerFactory.getLogger(FarmerAuthController.class);
    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final FarmerAuthService farmerAuthService;
    private final OrderRepository orderRepository; // for logout pending order check

    public FarmerAuthController(FarmerAuthService farmerAuthService, OrderRepository orderRepository) {
        this.farmerAuthService = farmerAuthService;
        this.orderRepository = orderRepository;
    }
    @PostMapping(value = "/register", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> registerMultipart(
            @RequestPart(value = "name", required = true) String name,
            @RequestPart(value = "email", required = false) String email,
            @RequestPart(value = "phone", required = true) String phone,
            @RequestPart(value = "password", required = true) String password
            // IMPORTANT: No photo, no state/village/kyc here — we use only the 4 fields
    ) {
        // Optional: log if someone sends extra parts (debugging)
        // You can ignore them safely

        // Build the exact same DTO you already have
        FarmerRegisterRequest request = new FarmerRegisterRequest(
                name.trim(),
                email != null ? email.trim().toLowerCase() : null,
                phone.trim(),
                password.trim()
        );

        // Call your existing service method — no changes needed
        User user = farmerAuthService.register(request);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Registration successful. Please verify your phone number.",
                "userId", user.getId(),
                "uuid", user.getUuid()
        ));
    }

    // ══════════════════════════════════════════════════════════════
    // 2. LOGIN
    // ══════════════════════════════════════════════════════════════
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @Valid @RequestBody LoginRequest request,
            @RequestHeader(value = "X-FCM-Token", required = false) String fcmToken) {
        JwtResponse jwt = farmerAuthService.login(request, fcmToken);
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Login successful",
                "token", jwt.token(),
                "refreshToken", jwt.refreshToken() != null ? jwt.refreshToken() : "",
                "expiresAt", jwt.expiresAt().format(DT_FMT)
        ));
    }

    // ══════════════════════════════════════════════════════════════
    // 3. SEND OTP (Phone)
    // ══════════════════════════════════════════════════════════════
    @PostMapping("/send-otp")
    public ResponseEntity<?> sendOtp(@Valid @RequestBody FarmerOtpRequest request) throws Exception {
        farmerAuthService.sendOtp(request.phone(), request.purpose());
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "OTP sent successfully to " + request.phone()
        ));
    }

    // ══════════════════════════════════════════════════════════════
    // 4. VERIFY OTP (Phone verify or Forgot password)
    // ══════════════════════════════════════════════════════════════
    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@Valid @RequestBody FarmerVerifyOtpRequest request) {
        farmerAuthService.verifyOtp(
                request.phone(),
                request.code(),
                request.purpose(),
                request.newPassword()
        );
        String message = request.purpose() == OtpPurpose.PHONE_VERIFY
                ? "Phone number verified successfully"
                : "Password reset successful";
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", message
        ));
    }

    // ══════════════════════════════════════════════════════════════
    // 5. FORGOT PASSWORD (Phone)
    // ══════════════════════════════════════════════════════════════
    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@Valid @RequestBody FarmerForgotPasswordRequest request) throws Exception {
        farmerAuthService.forgotPassword(request.phone());
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "OTP sent to your registered phone number"
        ));
    }

    // ══════════════════════════════════════════════════════════════
    // 6. FORGOT PASSWORD via EMAIL + RESET
    // ══════════════════════════════════════════════════════════════
    @PostMapping("/forgot-password-email")
    public ResponseEntity<?> forgotPasswordByEmail(@RequestBody Map<String, String> body) throws Exception {
        String email = body.get("email");
        if (email == null || !email.contains("@")) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Valid email required"));
        }
        farmerAuthService.initiateEmailForgotPassword(email.trim());
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "OTP sent to your email address"
        ));
    }

    @PostMapping("/verify-otp-email-reset")
    public ResponseEntity<?> resetPasswordWithEmailOtp(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        String code = body.get("code");
        String newPassword = body.get("newPassword");
        if (email == null || code == null || newPassword == null) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "email, code, newPassword required"));
        }
        try {
            farmerAuthService.resetPasswordViaEmailOtp(email, code, newPassword);
            return ResponseEntity.ok(Map.of("success", true, "message", "Password reset successful"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // ══════════════════════════════════════════════════════════════
    // 7. GET MY PROFILE (/me) — Already fixed & robust
    // ══════════════════════════════════════════════════════════════
    @GetMapping("/me")
    public ResponseEntity<?> getMyProfile(@AuthenticationPrincipal User farmer) {
        if (farmer == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("success", false, "message", "Not authenticated"));
        }

        String roleName = (farmer.getRole() != null) ? farmer.getRole().getName() : "UNKNOWN";

        if (!"FARMER".equalsIgnoreCase(roleName)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("success", false, "message", "Access denied - Farmer only"));
        }

        FarmerProfile profile = null;
        String warning = null;

        try {
            profile = farmerAuthService.getProfile(farmer);
        } catch (Exception e) {
            log.warn("Failed to load farmer profile for user id: {}, phone: {}. Error: {}",
                    farmer.getId(), farmer.getPhone(), e.getMessage());
            warning = "Your farmer profile record is missing. Please complete your profile.";
        }

        Map<String, Object> farmerSpecific = new HashMap<>();
        if (profile != null) {
            farmerSpecific.put("village", profile.getVillage());
            farmerSpecific.put("district", profile.getDistrict());
            farmerSpecific.put("landAreaAcres", profile.getLandAreaAcres());
            farmerSpecific.put("farmImageUrl", profile.getFarmImageUrl());
            farmerSpecific.put("state", profile.getState());
            farmerSpecific.put("address", profile.getAddress());
        }

        int completionPercentage = (profile != null)
                ? farmerAuthService.calculateProfileCompletion(profile)
                : 20;

        Map<String, Object> data = new HashMap<>();
        data.put("id", farmer.getId());
        data.put("uuid", farmer.getUuid());
        data.put("name", farmer.getName() != null ? farmer.getName() : "");
        data.put("phone", farmer.getPhone() != null ? farmer.getPhone() : "");
        data.put("email", farmer.getEmail() != null ? farmer.getEmail() : "");
        data.put("photoUrl", farmer.getPhotoUrl() != null ? farmer.getPhotoUrl() : "");
        data.put("role", roleName);
        data.put("onlineStatus", farmer.getOnlineStatus() != null ? farmer.getOnlineStatus() : "OFFLINE");
        data.put("accountStatus", farmer.getAccountStatus() != null ? farmer.getAccountStatus().name() : "PENDING");
        data.put("profileCompleted", "YES".equalsIgnoreCase(farmer.getProfileCompleted()));
        data.put("farmerSpecific", farmerSpecific);
        data.put("profileCompletionPercentage", completionPercentage);

        if (warning != null) {
            data.put("warning", warning);
        }

        return ResponseEntity.ok(Map.of("success", true, "data", data));
    }

    // ══════════════════════════════════════════════════════════════
    // 8. COMPLETE PROFILE (Multipart - full KYC + farm details)
    // ══════════════════════════════════════════════════════════════
    @PostMapping(value = "/complete-profile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> completeProfile(
            @ModelAttribute @Valid FarmerCompleteProfileRequest request,
            @AuthenticationPrincipal User farmer) throws FileUploadException {
        if (farmer == null || !"FARMER".equalsIgnoreCase(farmer.getRole().getName())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("success", false, "message", "Access denied - Farmer only"));
        }

        FarmerProfile updatedProfile = farmerAuthService.completeProfile(request, farmer);
        int percentage = farmerAuthService.calculateProfileCompletion(updatedProfile);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Profile completed successfully",
                "data", Map.of(
                        "profile", updatedProfile,
                        "completionPercentage", percentage
                )
        ));
    }

    // ══════════════════════════════════════════════════════════════
    // 9. UPDATE PROFILE (Partial + files)
    // ══════════════════════════════════════════════════════════════
    @PutMapping(value = "/update-profile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> updateProfile(
            @ModelAttribute @Valid FarmerUpdateProfileRequest request,
            @AuthenticationPrincipal User farmer) throws FileUploadException {
        if (farmer == null || !"FARMER".equalsIgnoreCase(farmer.getRole().getName())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("success", false, "message", "Access denied - Farmer only"));
        }

        FarmerProfile updatedProfile = farmerAuthService.updateProfile(request, farmer);
        int percentage = farmerAuthService.calculateProfileCompletion(updatedProfile);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Profile updated successfully",
                "data", Map.of(
                        "profile", updatedProfile,
                        "completionPercentage", percentage
                )
        ));
    }

    // ══════════════════════════════════════════════════════════════
    // 10. CHANGE PASSWORD (with old password verification)
    // ══════════════════════════════════════════════════════════════
    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(
            @Valid @RequestBody FarmerChangePasswordRequest request,
            @AuthenticationPrincipal User farmer) {
        if (farmer == null || !"FARMER".equalsIgnoreCase(farmer.getRole().getName())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("success", false, "message", "Access denied - Farmer only"));
        }

        farmerAuthService.changePassword(
                request.oldPassword(),
                request.newPassword(),
                request.confirmNewPassword(),
                farmer
        );

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Password changed successfully"
        ));
    }

    // ══════════════════════════════════════════════════════════════
    // 11. UPLOAD PROFILE PHOTO
    // ══════════════════════════════════════════════════════════════
    @PostMapping(value = "/upload-photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadPhoto(
            @RequestParam("photo") MultipartFile photo,
            @AuthenticationPrincipal User farmer) throws FileUploadException {
        if (farmer == null || !"FARMER".equalsIgnoreCase(farmer.getRole().getName())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("success", false, "message", "Access denied - Farmer only"));
        }

        String photoUrl = farmerAuthService.uploadProfilePhoto(photo, farmer);
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Photo uploaded successfully",
                "photoUrl", photoUrl
        ));
    }

    // ══════════════════════════════════════════════════════════════
    // 12. SOFT DELETE ACCOUNT (self-delete)
    // ══════════════════════════════════════════════════════════════
    @DeleteMapping("/delete-account")
    public ResponseEntity<?> deleteAccount(@AuthenticationPrincipal User farmer) {
        if (farmer == null || !"FARMER".equalsIgnoreCase(farmer.getRole().getName())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("success", false, "message", "Access denied - Farmer only"));
        }

        farmerAuthService.softDeleteFarmer(farmer);
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Account deleted successfully (soft delete). Will be permanently removed after 7 days."
        ));
    }

    // ══════════════════════════════════════════════════════════════
    // 13. RESTORE ACCOUNT (self-restore)
    // ══════════════════════════════════════════════════════════════
    @PostMapping("/restore-account")
    public ResponseEntity<?> restoreAccount(@AuthenticationPrincipal User farmer) {
        if (farmer == null || !"FARMER".equalsIgnoreCase(farmer.getRole().getName())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("success", false, "message", "Access denied - Farmer only"));
        }

        farmerAuthService.restoreFarmer(farmer);
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Account restored successfully"
        ));
    }

    // ══════════════════════════════════════════════════════════════
    // 14. UPDATE FCM TOKEN
    // ══════════════════════════════════════════════════════════════
    @PostMapping("/update-fcm-token")
    public ResponseEntity<?> updateFcmToken(
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal User farmer) {
        if (farmer == null || !"FARMER".equalsIgnoreCase(farmer.getRole().getName())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("success", false, "message", "Access denied - Farmer only"));
        }

        String fcmToken = body.get("fcmToken");
        if (fcmToken == null || fcmToken.trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", "fcmToken is required"));
        }

        farmerAuthService.updateFcmToken(farmer, fcmToken.trim());
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "FCM token updated successfully"
        ));
    }

    // ══════════════════════════════════════════════════════════════
    // 15. LOGOUT (with pending order check - farmer version)
    // ══════════════════════════════════════════════════════════════
    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logout(@AuthenticationPrincipal User farmer) {
        if (farmer == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("success", false, "message", "Not authenticated"));
        }

        if (!"FARMER".equalsIgnoreCase(farmer.getRole().getName())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("success", false, "message", "Only farmers can use this logout"));
        }

        // Optional: Check if farmer has pending orders (you can remove if not needed)
        if (orderRepository.existsByMerchant_IdAndStatus(farmer.getId(), OrderStatus.PENDING)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of(
                            "success", false,
                            "message", "Cannot logout",
                            "reason", "You have pending orders to accept/reject first."
                    ));
        }

        // Clear security context (JWT stateless → client should delete token)
        SecurityContextHolder.clearContext();

        // Mark offline
        farmer.setOnlineStatus("OFFLINE");
        farmerAuthService.save(farmer);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Logout successful"
        ));
    }
    
 // ══════════════════════════════════════════════════════════════
    // UPDATE ONLINE STATUS (NEW - Added exactly as you requested)
    // Only APPROVED farmers with completed profile can go ONLINE
    // ══════════════════════════════════════════════════════════════
    @PutMapping("/status")
    public ResponseEntity<?> updateOnlineStatus(
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal User user) {

        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "Unauthorized"));
        }

        if (!"FARMER".equalsIgnoreCase(user.getRole().getName())) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "Only farmers can update status"));
        }

        String newStatus = body.get("status");
        if (newStatus == null) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "status field is required"));
        }

        String requested = newStatus.trim().toUpperCase();
        if (!"ONLINE".equals(requested) && !"OFFLINE".equals(requested)) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Status must be ONLINE or OFFLINE"));
        }

        // ─── Very important validations for going ONLINE ─────────────────────────────────────
        if ("ONLINE".equals(requested)) {

            // 1. Profile must be completed
            if (!"YES".equalsIgnoreCase(user.getProfileCompleted())) {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false, "message", "Please complete your profile first"));
            }

            // 2. Admin must have approved the account
            if (user.getAccountStatus() != AccountStatus.APPROVED) {
                String msg = switch (user.getAccountStatus()) {
                    case PENDING -> "Your account is still under review. Please wait for admin approval.";
                    case REJECTED -> "Your account was rejected. Reason: " + (user.getStatusReason() != null ? user.getStatusReason() : "No reason provided");
                    case BLOCKED -> "Your account is blocked. Contact support.";
                    default -> "Your account is not approved yet.";
                };
                return ResponseEntity.status(403).body(Map.of("success", false, "message", msg));
            }

            // Note: No shop check — farmers don't have shops
        }

        // If we reached here → allowed to change status
        user.setOnlineStatus(requested);
        farmerAuthService.save(user);  // Assuming you have save() method in service

        return ResponseEntity.ok(Map.of(
                "success", true,
                "status", user.getOnlineStatus(),
                "message", "Status updated successfully"
        ));
    }
}