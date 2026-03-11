package com.agrowmart.dto.auth.farmer;

import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

/**
 * Used to complete a farmer's profile after initial registration.
 * Includes KYC documents, bank details, location, and consent.
 * No shop-related fields — farmers don't have shops.
 */
public record FarmerCompleteProfileRequest(

    // ── Basic Info ──────────────────────────────────────────
    @RequestPart(required = false) String name,
    @RequestPart(required = false) String email,
    @RequestPart(required = false) String phone,

    // ── Location ────────────────────────────────────────────
    @RequestPart(required = false) String address,
    @RequestPart(required = false) String city,
    @RequestPart(required = false) String state,
    @RequestPart(required = false) String country,
    @RequestPart(required = false) String postalCode,
    @RequestPart(required = false) String district,
    @RequestPart(required = false) String village,
    @RequestPart(required = false) String landAreaAcres,

    // ── KYC Numbers ─────────────────────────────────────────
    @RequestPart(required = false) String aadhaarNumber,
    @RequestPart(required = false) String panNumber,
    @RequestPart(required = false) String udyamRegistrationNumber,
    @RequestPart(required = false) String gstCertificateNumber,
    @RequestPart(required = false) String tradeLicenseNumber,
    @RequestPart(required = false) String fssaiLicenseNumber,
    @RequestPart(required = false) String healthSafetyCertificateNumber,

    // ── Bank Details ─────────────────────────────────────────
    @RequestPart(required = false) String bankName,
    @RequestPart(required = false) String accountHolderName,
    @RequestPart(required = false) String bankAccountNumber,
    @RequestPart(required = false) String ifscCode,
    @RequestPart(required = false) String upiId,

    // ── KYC Document Uploads ─────────────────────────────────
    @RequestPart(required = false) MultipartFile photo,
    @RequestPart(required = false) MultipartFile aadhaarImage,
    @RequestPart(required = false) MultipartFile panImage,
    @RequestPart(required = false) MultipartFile udyamRegistrationImage,
    @RequestPart(required = false) MultipartFile fssaiLicenseFile,
//    @RequestPart(required = false) MultipartFile farmImageUrl,
    @RequestPart(required = false) MultipartFile farmImageUrl,

    // ── KYC Consent ──────────────────────────────────────────
    @RequestPart(required = false) Boolean kycConsentGiven

) {}
