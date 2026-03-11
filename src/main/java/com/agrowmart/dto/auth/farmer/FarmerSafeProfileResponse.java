package com.agrowmart.dto.auth.farmer;

import com.agrowmart.entity.FarmerProfile;
import com.agrowmart.util.MaskingUtil;

import java.math.BigDecimal;

/**
 * Safe (masked) farmer profile response.
 * Sensitive fields like Aadhaar, PAN, bank account are masked.
 * Used for public-facing or non-admin API responses.
 */
public record FarmerSafeProfileResponse(

    Long id,
    String name,
    String email,
    String phone,

    // ── Location ─────────────────────────────────────────────
    String state,
    String district,
    String village,
    BigDecimal landAreaAcres,

    // ── Masked Sensitive Fields ───────────────────────────────
    String aadhaarNumber,       // masked: XXXX-XXXX-1234
    String panNumber,           // masked: XXXXX1234X
    String bankAccountNumber,   // masked: XXXXXX7890

    // ── Bank Details (non-sensitive) ──────────────────────────
    String bankName,
    String accountHolderName,
    String ifscCode,
    String upiId,

    // ── Profile ───────────────────────────────────────────────
    String photoUrl,
    String farmImageUrl,
    boolean profileCompleted,
    int profileCompletionPercentage,
    String onlineStatus,
    String accountStatus

) {
    /**
     * Convenience constructor — builds directly from FarmerProfile entity.
     */
    public FarmerSafeProfileResponse(FarmerProfile fp, int percentage) {
        this(
            fp.getId(),
            fp.getName(),
            fp.getEmail(),
            fp.getPhone(),

            fp.getState(),
            fp.getDistrict(),
            fp.getVillage(),
            fp.getLandAreaAcres(),

            MaskingUtil.maskAadhaar(fp.getAadhaarNumber()),
            MaskingUtil.maskPan(fp.getPanNumber()),
            MaskingUtil.maskBankAccount(fp.getBankAccountNumber()),

            fp.getBankName(),
            fp.getAccountHolderName(),
            fp.getIfscCode(),
            fp.getUpiId(),

            fp.getPhotoUrl(),
            fp.getFarmImageUrl(),
            fp.isProfileCompleted(),
            percentage,
            fp.getOnlineStatus(),
            fp.getAccountStatus() != null ? fp.getAccountStatus().name() : null
        );
    }
}
