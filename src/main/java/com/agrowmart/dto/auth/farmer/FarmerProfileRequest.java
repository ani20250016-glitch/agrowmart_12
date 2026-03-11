//package com.agrowmart.dto.auth.farmer;
//
//
//
//public record FarmerProfileRequest(
//    String name,
//    String phone,
//    String email,
//    String state,
//    String bankName,
//    String accountHolderName,
//    String bankAccountNumber,
//    String ifscCode
//) {}
package com.agrowmart.dto.auth.farmer;

import java.math.BigDecimal;

/**
 * Lightweight request DTO for basic farmer profile create/update operations.
 * Use FarmerCompleteProfileRequest for full profile completion with file uploads.
 */
public record FarmerProfileRequest(

    // ── Basic Info ──────────────────────────────────────────
    String name,
    String phone,
    String email,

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

    // ── Bank Details ──────────────────────────────────────────
    String bankName,
    String accountHolderName,
    String bankAccountNumber,
    String ifscCode,
    String upiId,

    // ── KYC Consent ───────────────────────────────────────────
    Boolean kycConsentGiven

) {}
