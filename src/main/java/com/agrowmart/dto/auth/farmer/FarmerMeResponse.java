package com.agrowmart.dto.auth.farmer;

import java.math.BigDecimal;

/**
 * Full farmer profile response — returned from /farmer/me or after login.
 * Mirrors MeResponse but with farmer-specific fields (district, village, landAreaAcres).
 * No shop fields — farmers don't have shops.
 */
public record FarmerMeResponse(

    // ── Identity ─────────────────────────────────────────────
    Long id,
    String uuid,
    String name,
    String email,
    String phone,
    boolean phoneVerified,
    String photoUrl,
    String roleName,

    // ── Location ─────────────────────────────────────────────
    String address,
    String city,
    String state,
    String country,
    String postalCode,
    String district,
    String village,
    BigDecimal landAreaAcres,

    // ── KYC Numbers ──────────────────────────────────────────
    String aadhaarNumber,
    String panNumber,
    String udyamRegistrationNumber,
    String gstCertificateNumber,
    String tradeLicenseNumber,
    String fssaiLicenseNumber,
    String healthSafetyCertificateNumber,

    // ── KYC Document Paths ────────────────────────────────────
    String aadhaarImagePath,
    String panImagePath,
    String udyamRegistrationImagePath,
    String fssaiLicensePath,
    String farmImageUrl,

    // ── Document Verification Statuses ───────────────────────
    String aadhaarStatus,
    String panStatus,
    String udhyamStatus,
    String rejectionReason,

    // ── Bank Details ──────────────────────────────────────────
    String bankName,
    String accountHolderName,
    String ifscCode,
    String upiId,

    // ── Account & Online Status ───────────────────────────────
    String accountStatus,
    String statusReason,
    String onlineStatus,

    // ── Profile Completion ────────────────────────────────────
    boolean profileCompleted,
    String profileCompletedStr,
    int profileCompletionPercentage,

    // ── KYC Consent ───────────────────────────────────────────
    boolean kycConsentGiven,
    String kycConsentGivenAt,

    // ── Approval Flags ────────────────────────────────────────
    Boolean isApproved,
    Boolean isActive,

    // ── Timestamps ────────────────────────────────────────────
    String createdAt,
    String updatedAt

) {}
