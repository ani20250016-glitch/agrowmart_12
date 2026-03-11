package com.agrowmart.dto.auth.farmer;

import org.springframework.web.multipart.MultipartFile;

/**
 * Used to update an existing farmer profile.
 * All fields are optional — only provided fields are updated.
 */
public record FarmerUpdateProfileRequest(

    // ── Basic Info ──────────────────────────────────────────
    String name,
    String email,
    String phone,

    // ── Location ────────────────────────────────────────────
    String address,
    String city,
    String state,
    String country,
    String postalCode,
    String district,
    String village,
    String landAreaAcres,

    // ── KYC Numbers ─────────────────────────────────────────
    String aadhaarNumber,
    String panNumber,
    String udyamRegistrationNumber,
    String gstCertificateNumber,
    String tradeLicenseNumber,
    String fssaiLicenseNumber,
    String healthSafetyCertificateNumber,

    // ── Bank Details ─────────────────────────────────────────
    String bankName,
    String accountHolderName,
    String bankAccountNumber,
    String ifscCode,
    String upiId,

    // ── File Uploads ─────────────────────────────────────────
    MultipartFile photo,
    MultipartFile aadhaarImage,
    MultipartFile panImage,
    MultipartFile udyamRegistrationImage,
    MultipartFile fssaiLicenseFile,
    MultipartFile farmImage

) {}
