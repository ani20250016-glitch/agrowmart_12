package com.agrowmart.service;

import com.agrowmart.admin_seller_management.enums.AccountStatus;
import com.agrowmart.dto.auth.JwtResponse;
import com.agrowmart.dto.auth.LoginRequest;
import com.agrowmart.dto.auth.farmer.*;
import com.agrowmart.entity.FarmerProfile;
import com.agrowmart.entity.Role;
import com.agrowmart.entity.User;
import com.agrowmart.enums.OtpPurpose;
import com.agrowmart.exception.AuthExceptions.AuthenticationFailedException;
import com.agrowmart.exception.AuthExceptions.BusinessValidationException;
import com.agrowmart.exception.AuthExceptions.DuplicateResourceException;
import com.agrowmart.exception.AuthExceptions.InvalidOtpException;
import com.agrowmart.repository.FarmerProfileRepository;
import com.agrowmart.repository.RoleRepository;
import com.agrowmart.repository.UserRepository;
import com.agrowmart.util.RedisOtpStore;

import org.apache.tomcat.util.http.fileupload.FileUploadException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class FarmerAuthService {

    private static final Logger log = LoggerFactory.getLogger(FarmerAuthService.class);

    private final UserRepository userRepo;
    private final RoleRepository roleRepo;
    private final FarmerProfileRepository farmerProfileRepo;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;
    private final CloudinaryService cloudinaryService;
    private final RedisOtpStore redisOtpStore;
    private final Fast2SmsService fast2SmsService;

    public FarmerAuthService(
            UserRepository userRepo,
            RoleRepository roleRepo,
            FarmerProfileRepository farmerProfileRepo,
            PasswordEncoder encoder,
            JwtService jwtService,
            CloudinaryService cloudinaryService,
            RedisOtpStore redisOtpStore,
            Fast2SmsService fast2SmsService) {
        this.userRepo = userRepo;
        this.roleRepo = roleRepo;
        this.farmerProfileRepo = farmerProfileRepo;
        this.encoder = encoder;
        this.jwtService = jwtService;
        this.cloudinaryService = cloudinaryService;
        this.redisOtpStore = redisOtpStore;
        this.fast2SmsService = fast2SmsService;
    }

    // ══════════════════════════════════════════════════════════════
    // REGISTER
    // ══════════════════════════════════════════════════════════════
    /**
     * Registers a new farmer using multipart data.
     * Supports optional photo upload and extra profile fields at registration time.
     */
    @Transactional
    public User register(FarmerRegisterRequest r) {
        String name = r.name() != null ? r.name().trim() : "";
        String email = r.email() != null ? r.email().trim().toLowerCase() : null;
        String phone = normalizePhone(r.phone());

        if (email != null && userRepo.existsByEmail(email)) {
            throw new DuplicateResourceException("This email is already registered.");
        }
        if (userRepo.existsByPhone(phone)) {
            throw new DuplicateResourceException("This phone number is already registered.");
        }

        Role role = roleRepo.findByName("FARMER")
                .orElseGet(() -> roleRepo.save(new Role("FARMER")));

        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPhone(phone);

        user.setPasswordHash(encoder.encode(r.password()));
        user.setRole(role);
        user.setPhoneVerified(false);
        user.setProfileCompleted("NO");
        user.setOnlineStatus("OFFLINE");
        user.setAccountStatus(AccountStatus.PENDING);
        user = userRepo.save(user);

        // Create empty FarmerProfile immediately
        FarmerProfile profile = new FarmerProfile(user);
        profile.setName(name);
        profile.setEmail(email);
        profile.setPhone(phone);
        farmerProfileRepo.save(profile);

        return user;
    }
    // ══════════════════════════════════════════════════════════════
    // COMPLETE PROFILE
    // Required: aadhaarNumber, panNumber, aadhaarImage,
    //           panImage, profilePhoto, farmImage, kycConsentGiven
    // ══════════════════════════════════════════════════════════════

    @Transactional
    public FarmerProfile completeProfile(FarmerCompleteProfileRequest r, User user)
            throws FileUploadException {

        FarmerProfile profile = farmerProfileRepo.findByUser(user)
                .orElseThrow(() -> new BusinessValidationException("Farmer profile not found"));

        // ── Validate required KYC fields ─────────────────────────────────
        if (r.aadhaarNumber() == null || r.aadhaarNumber().isBlank()) {
            throw new BusinessValidationException("Aadhaar number is required");
        }
        if (r.panNumber() == null || r.panNumber().isBlank()) {
            throw new BusinessValidationException("PAN number is required");
        }
        if (r.aadhaarImage() == null || r.aadhaarImage().isEmpty()) {
            throw new BusinessValidationException("Aadhaar image is required");
        }
        if (r.panImage() == null || r.panImage().isEmpty()) {
            throw new BusinessValidationException("PAN image is required");
        }
        if (r.photo() == null || r.photo().isEmpty()) {
            throw new BusinessValidationException("Profile photo is required");
        }
        if (r.farmImageUrl() == null || r.farmImageUrl().isEmpty()) {
            throw new BusinessValidationException("Farm image is required");
        }
        if (r.kycConsentGiven() == null || !r.kycConsentGiven()) {
            throw new BusinessValidationException(
                "You must confirm that the submitted documents are genuine and belong to you."
            );
        }

        // ── Basic Info ────────────────────────────────────────────────────
        Optional.ofNullable(r.name())
                .filter(s -> !s.isBlank())
                .ifPresent(v -> { profile.setName(v.trim()); user.setName(v.trim()); });

        Optional.ofNullable(r.email())
                .filter(s -> !s.isBlank())
                .ifPresent(v -> { profile.setEmail(v.trim().toLowerCase());
                                  user.setEmail(v.trim().toLowerCase()); });

        // ── Location ──────────────────────────────────────────────────────
        Optional.ofNullable(r.address())
                .filter(s -> !s.isBlank()).ifPresent(v -> profile.setAddress(v.trim()));
        Optional.ofNullable(r.city())
                .filter(s -> !s.isBlank()).ifPresent(v -> profile.setCity(v.trim()));
        Optional.ofNullable(r.state())
                .filter(s -> !s.isBlank()).ifPresent(v -> profile.setState(v.trim()));
        Optional.ofNullable(r.country())
                .filter(s -> !s.isBlank()).ifPresent(v -> profile.setCountry(v.trim()));
        Optional.ofNullable(r.postalCode())
                .filter(s -> !s.isBlank()).ifPresent(v -> profile.setPostalCode(v.trim()));
        Optional.ofNullable(r.district())
                .filter(s -> !s.isBlank()).ifPresent(v -> profile.setDistrict(v.trim()));
        Optional.ofNullable(r.village())
                .filter(s -> !s.isBlank()).ifPresent(v -> profile.setVillage(v.trim()));
        Optional.ofNullable(r.landAreaAcres())
                .filter(s -> !s.isBlank())
                .ifPresent(v -> profile.setLandAreaAcres(new BigDecimal(v.trim())));

        // ── KYC Numbers ───────────────────────────────────────────────────
        profile.setAadhaarNumber(r.aadhaarNumber().trim());
        profile.setPanNumber(r.panNumber().trim().toUpperCase());

        // ── Bank Details ──────────────────────────────────────────────────
        Optional.ofNullable(r.bankName())
                .filter(s -> !s.isBlank()).ifPresent(v -> profile.setBankName(v.trim()));
        Optional.ofNullable(r.accountHolderName())
                .filter(s -> !s.isBlank()).ifPresent(v -> profile.setAccountHolderName(v.trim()));
        Optional.ofNullable(r.bankAccountNumber())
                .filter(s -> !s.isBlank()).ifPresent(v -> profile.setBankAccountNumber(v.trim()));
        Optional.ofNullable(r.ifscCode())
                .filter(s -> !s.isBlank()).ifPresent(v -> profile.setIfscCode(v.trim().toUpperCase()));
        Optional.ofNullable(r.upiId())
                .filter(s -> !s.isBlank()).ifPresent(v -> profile.setUpiId(v.trim().toLowerCase()));

        // ── File Uploads ──────────────────────────────────────────────────
        try {
            profile.setAadhaarImagePath(cloudinaryService.upload(r.aadhaarImage()));
            profile.setPanImagePath(cloudinaryService.upload(r.panImage()));
            profile.setPhotoUrl(cloudinaryService.upload(r.photo()));
            profile.setFarmImageUrl(cloudinaryService.upload(r.farmImageUrl()));
        } catch (Exception e) {
            throw new FileUploadException("File upload failed: " + e.getMessage());
        }

        // ── KYC Consent ───────────────────────────────────────────────────
        profile.setKycConsentGiven(true);
        profile.setKycConsentGivenAt(LocalDateTime.now());

        // ── Mark profile complete ─────────────────────────────────────────
        profile.markProfileCompleted();
        user.setProfileCompleted("YES");
        userRepo.save(user);

        return farmerProfileRepo.save(profile);
    }

    // ══════════════════════════════════════════════════════════════
    // UPDATE PROFILE (partial)
    // ══════════════════════════════════════════════════════════════

    @Transactional
    public FarmerProfile updateProfile(FarmerUpdateProfileRequest r, User user)
            throws FileUploadException {

        FarmerProfile profile = farmerProfileRepo.findByUser(user)
                .orElseThrow(() -> new BusinessValidationException("Farmer profile not found"));

        // ── Basic Info ────────────────────────────────────────────────────
        Optional.ofNullable(r.name())
                .filter(s -> !s.isBlank())
                .ifPresent(v -> { profile.setName(v.trim()); user.setName(v.trim()); });

        Optional.ofNullable(r.email())
                .filter(s -> !s.isBlank())
                .ifPresent(v -> { profile.setEmail(v.trim().toLowerCase());
                                  user.setEmail(v.trim().toLowerCase()); });

        // ── Location ──────────────────────────────────────────────────────
        Optional.ofNullable(r.address())
                .filter(s -> !s.isBlank()).ifPresent(v -> profile.setAddress(v.trim()));
        Optional.ofNullable(r.city())
                .filter(s -> !s.isBlank()).ifPresent(v -> profile.setCity(v.trim()));
        Optional.ofNullable(r.state())
                .filter(s -> !s.isBlank()).ifPresent(v -> profile.setState(v.trim()));
        Optional.ofNullable(r.country())
                .filter(s -> !s.isBlank()).ifPresent(v -> profile.setCountry(v.trim()));
        Optional.ofNullable(r.postalCode())
                .filter(s -> !s.isBlank()).ifPresent(v -> profile.setPostalCode(v.trim()));
        Optional.ofNullable(r.district())
                .filter(s -> !s.isBlank()).ifPresent(v -> profile.setDistrict(v.trim()));
        Optional.ofNullable(r.village())
                .filter(s -> !s.isBlank()).ifPresent(v -> profile.setVillage(v.trim()));
        Optional.ofNullable(r.landAreaAcres())
                .filter(s -> !s.isBlank())
                .ifPresent(v -> profile.setLandAreaAcres(new BigDecimal(v.trim())));

        // ── KYC Numbers ───────────────────────────────────────────────────
        Optional.ofNullable(r.aadhaarNumber())
                .filter(s -> !s.isBlank()).ifPresent(v -> profile.setAadhaarNumber(v.trim()));
        Optional.ofNullable(r.panNumber())
                .filter(s -> !s.isBlank()).ifPresent(v -> profile.setPanNumber(v.trim().toUpperCase()));

        // ── Bank Details ──────────────────────────────────────────────────
        Optional.ofNullable(r.bankName())
                .filter(s -> !s.isBlank()).ifPresent(v -> profile.setBankName(v.trim()));
        Optional.ofNullable(r.accountHolderName())
                .filter(s -> !s.isBlank()).ifPresent(v -> profile.setAccountHolderName(v.trim()));
        Optional.ofNullable(r.bankAccountNumber())
                .filter(s -> !s.isBlank()).ifPresent(v -> profile.setBankAccountNumber(v.trim()));
        Optional.ofNullable(r.ifscCode())
                .filter(s -> !s.isBlank()).ifPresent(v -> profile.setIfscCode(v.trim().toUpperCase()));
        Optional.ofNullable(r.upiId())
                .filter(s -> !s.isBlank()).ifPresent(v -> profile.setUpiId(v.trim().toLowerCase()));

        // ── File Uploads (optional on update) ────────────────────────────
        try {
            if (r.aadhaarImage() != null && !r.aadhaarImage().isEmpty()) {
                profile.setAadhaarImagePath(cloudinaryService.upload(r.aadhaarImage()));
            }
            if (r.panImage() != null && !r.panImage().isEmpty()) {
                profile.setPanImagePath(cloudinaryService.upload(r.panImage()));
            }
            if (r.photo() != null && !r.photo().isEmpty()) {
                profile.setPhotoUrl(cloudinaryService.upload(r.photo()));
            }
            if (r.farmImage() != null && !r.farmImage().isEmpty()) {
                profile.setFarmImageUrl(cloudinaryService.upload(r.farmImage()));
            }
        } catch (Exception e) {
            throw new FileUploadException("File upload failed: " + e.getMessage());
        }

        userRepo.save(user);
        return farmerProfileRepo.save(profile);
    }

    // ══════════════════════════════════════════════════════════════
    // LOGIN
    // ══════════════════════════════════════════════════════════════

    public JwtResponse login(LoginRequest req, String fcmToken) {
        String input = req.login().trim();

        Optional<User> userOpt = userRepo.findByEmail(input);
        if (userOpt.isEmpty()) {
            userOpt = userRepo.findByPhone(normalizePhone(input));
        }

        User user = userOpt.orElseThrow(() ->
                new AuthenticationFailedException("Invalid email/phone or password"));

        if (!encoder.matches(req.password(), user.getPasswordHash())) {
            throw new AuthenticationFailedException("Invalid email/phone or password");
        }

        // Verify this is actually a FARMER account
        if (user.getRole() == null || !"FARMER".equalsIgnoreCase(user.getRole().getName())) {
            throw new AuthenticationFailedException("This account is not a farmer account");
        }

        if (fcmToken != null && !fcmToken.isBlank()) {
            user.setFcmToken(fcmToken.trim());
            userRepo.save(user);
        }

        String token = jwtService.issueToken(user);
        return new JwtResponse(token, null, LocalDateTime.now().plusDays(7));
    }

    // ══════════════════════════════════════════════════════════════
    // SEND OTP
    // ══════════════════════════════════════════════════════════════

    @Transactional
    public void sendOtp(String phone, OtpPurpose purpose) throws Exception {
        String normalized = normalizePhone(phone);
        redisOtpStore.sendOtp(normalized, purpose);
    }

    // ══════════════════════════════════════════════════════════════
    // VERIFY OTP
    // ══════════════════════════════════════════════════════════════

    @Transactional
    public void verifyOtp(String phone, String code, OtpPurpose purpose, String newPassword) {
        String normalized = normalizePhone(phone);
        boolean valid = redisOtpStore.verifyOtp(normalized, code, purpose);

        if (!valid) {
            throw new InvalidOtpException("Invalid or expired OTP");
        }

        if (purpose == OtpPurpose.PHONE_VERIFY) {
            userRepo.findByPhone(normalized).ifPresent(u -> {
                u.setPhoneVerified(true);
                userRepo.save(u);
                // Sync to FarmerProfile
                farmerProfileRepo.findByUser(u).ifPresent(fp -> {
                    fp.setPhoneVerified(true);
                    farmerProfileRepo.save(fp);
                });
            });
        }

        if (purpose == OtpPurpose.FORGOT_PASSWORD) {
            User user = userRepo.findByPhone(normalized)
                    .orElseThrow(() -> new BusinessValidationException(
                            "No account found with this phone number"));

            if (newPassword == null || newPassword.trim().length() < 6) {
                throw new BusinessValidationException(
                        "New password must be at least 6 characters");
            }
            user.setPasswordHash(encoder.encode(newPassword.trim()));
            userRepo.save(user);
        }
    }

    // ══════════════════════════════════════════════════════════════
    // FORGOT PASSWORD (phone)
    // ══════════════════════════════════════════════════════════════

    @Transactional
    public void forgotPassword(String phone) throws Exception {
        String normalized = normalizePhone(phone);
        if (!userRepo.existsByPhone(normalized)) {
            throw new AuthenticationFailedException(
                    "No account found with this phone number");
        }
        redisOtpStore.sendOtp(normalized, OtpPurpose.FORGOT_PASSWORD);
    }

    // ══════════════════════════════════════════════════════════════
    // FORGOT PASSWORD (email)
    // ══════════════════════════════════════════════════════════════

    @Transactional
    public void initiateEmailForgotPassword(String email) throws Exception {
        String normalized = email.trim().toLowerCase();
        redisOtpStore.sendOtp(normalized, OtpPurpose.FORGOT_PASSWORD);
        log.info("Farmer email forgot-password OTP sent to: {}", normalized);
    }

    @Transactional
    public void resetPasswordViaEmailOtp(String email, String code, String newPassword) {
        String normalized = email.trim().toLowerCase();

        boolean valid = redisOtpStore.verifyOtp(normalized, code, OtpPurpose.FORGOT_PASSWORD);
        if (!valid) {
            throw new BusinessValidationException("Invalid or expired OTP");
        }

        User user = userRepo.findByEmail(normalized)
                .orElseThrow(() -> new AuthenticationFailedException(
                        "No account found with this email"));

        if (newPassword == null || newPassword.trim().length() < 6) {
            throw new BusinessValidationException(
                    "New password must be at least 6 characters");
        }

        user.setPasswordHash(encoder.encode(newPassword.trim()));
        userRepo.save(user);
        log.info("Farmer password reset via email OTP for: {}", normalized);
    }

    // ══════════════════════════════════════════════════════════════
    // CHANGE PASSWORD
    // ══════════════════════════════════════════════════════════════

    @Transactional
    public void changePassword(String oldPassword, String newPassword,
                               String confirmPassword, User user) {
        if (!encoder.matches(oldPassword, user.getPasswordHash())) {
            throw new BusinessValidationException("Current password is incorrect");
        }
        if (!newPassword.equals(confirmPassword)) {
            throw new BusinessValidationException(
                    "New password and confirm password do not match");
        }
        if (newPassword.trim().length() < 6) {
            throw new BusinessValidationException(
                    "New password must be at least 6 characters");
        }
        user.setPasswordHash(encoder.encode(newPassword));
        userRepo.save(user);
        log.info("Farmer password changed for: {}", user.getPhone());
    }

    // ══════════════════════════════════════════════════════════════
    // GET PROFILE
    // ══════════════════════════════════════════════════════════════

    public FarmerProfile getProfile(User user) {
        return farmerProfileRepo.findByUser(user)
                .orElseThrow(() -> new BusinessValidationException(
                        "Farmer profile not found"));
    }

    // ══════════════════════════════════════════════════════════════
    // PROFILE COMPLETION PERCENTAGE
    // ══════════════════════════════════════════════════════════════

    public int calculateProfileCompletion(FarmerProfile fp) {
        int total = 10;
        int filled = 0;

        if (fp.getName()             != null && !fp.getName().isBlank())             filled++;
        if (fp.getPhone()            != null && !fp.getPhone().isBlank())            filled++;
        if (fp.getAadhaarNumber()    != null && !fp.getAadhaarNumber().isBlank())    filled++;
        if (fp.getPanNumber()        != null && !fp.getPanNumber().isBlank())        filled++;
        if (fp.getAadhaarImagePath() != null && !fp.getAadhaarImagePath().isBlank()) filled++;
        if (fp.getPanImagePath()     != null && !fp.getPanImagePath().isBlank())     filled++;
        if (fp.getPhotoUrl()         != null && !fp.getPhotoUrl().isBlank())         filled++;
        if (fp.getFarmImageUrl()     != null && !fp.getFarmImageUrl().isBlank())     filled++;
        if (fp.getState()            != null && !fp.getState().isBlank())            filled++;
        if (fp.getBankAccountNumber()!= null && !fp.getBankAccountNumber().isBlank()) filled++;

        return (filled * 100) / total;
    }

    // ══════════════════════════════════════════════════════════════
    // SOFT DELETE & RESTORE
    // ══════════════════════════════════════════════════════════════

    @Transactional
    public void softDeleteFarmer(User farmer) {
        if (farmer.isDeleted()) {
            throw new BusinessValidationException("Account is already deleted");
        }
        FarmerProfile profile = farmerProfileRepo.findByUser(farmer).orElse(null);
        if (profile != null) {
            profile.markAsDeleted(farmer);
            farmerProfileRepo.save(profile);
        }
        farmer.markAsDeleted(farmer);
        userRepo.save(farmer);
        log.info("Farmer soft-deleted: id={}", farmer.getId());
    }

    @Transactional
    public void restoreFarmer(User farmer) {
        if (!farmer.isDeleted()) {
            throw new BusinessValidationException("Account is not deleted");
        }
        FarmerProfile profile = farmerProfileRepo.findByUser(farmer).orElse(null);
        if (profile != null) {
            profile.restore();
            farmerProfileRepo.save(profile);
        }
        farmer.restore();
        userRepo.save(farmer);
        log.info("Farmer restored: id={}", farmer.getId());
    }

    // ══════════════════════════════════════════════════════════════
    // UPDATE FCM TOKEN
    // ══════════════════════════════════════════════════════════════

    @Transactional
    public void updateFcmToken(User user, String fcmToken) {
        user.setFcmToken(fcmToken);
        userRepo.save(user);
        farmerProfileRepo.findByUser(user).ifPresent(fp -> {
            fp.setFcmToken(fcmToken);
            farmerProfileRepo.save(fp);
        });
    }

    // ══════════════════════════════════════════════════════════════
    // SAVE (helper for controller)
    // ══════════════════════════════════════════════════════════════

    @Transactional
    public User save(User user) {
        return userRepo.save(user);
    }

    // ══════════════════════════════════════════════════════════════
    // NORMALIZE PHONE
    // ══════════════════════════════════════════════════════════════

    private String normalizePhone(String phone) {
        if (phone == null || phone.isBlank()) {
            throw new BusinessValidationException("Phone cannot be empty");
        }
        String cleaned = phone.replaceAll("[^0-9]", "");
        if (cleaned.startsWith("91") && cleaned.length() > 10) {
            cleaned = cleaned.substring(cleaned.length() - 10);
        } else if (cleaned.startsWith("0") && cleaned.length() > 10) {
            cleaned = cleaned.substring(1);
        }
        if (!cleaned.matches("^[6-9]\\d{9}$")) {
            throw new BusinessValidationException("Invalid phone number format");
        }
        return "+91" + cleaned;
    }
    
    @Transactional
    public String uploadProfilePhoto(MultipartFile photo, User farmer) throws FileUploadException {
        if (photo == null || photo.isEmpty()) {
            throw new FileUploadException("No photo file provided or file is empty");
        }

        // Optional: Validate file type (e.g., only images)
        String contentType = photo.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new FileUploadException("Only image files are allowed (jpg, png, etc.)");
        }

        try {
            // Upload to Cloudinary
            String photoUrl = cloudinaryService.upload(photo);

            // Update User entity
            farmer.setPhotoUrl(photoUrl);
            userRepo.save(farmer);

            // Update FarmerProfile entity (if exists)
            Optional<FarmerProfile> profileOpt = farmerProfileRepo.findByUser(farmer);
            if (profileOpt.isPresent()) {
                FarmerProfile profile = profileOpt.get();
                profile.setPhotoUrl(photoUrl);
                farmerProfileRepo.save(profile);
            } else {
                // Edge case: profile not created yet — create it
                FarmerProfile newProfile = new FarmerProfile(farmer);
                newProfile.setPhotoUrl(photoUrl);
                farmerProfileRepo.save(newProfile);
            }

            return photoUrl;

        } catch (Exception e) {
            throw new FileUploadException("Failed to upload photo: " + e.getMessage(), e);
        }
    }
}