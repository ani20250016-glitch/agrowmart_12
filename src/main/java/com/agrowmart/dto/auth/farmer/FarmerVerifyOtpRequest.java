package com.agrowmart.dto.auth.farmer;

import com.agrowmart.enums.OtpPurpose;
import jakarta.validation.constraints.NotBlank;

/**
 * Request to verify an OTP submitted by a farmer.
 * newPassword is only required when purpose is FORGOT_PASSWORD.
 */
public record FarmerVerifyOtpRequest(

    @NotBlank String phone,
    @NotBlank String code,
    OtpPurpose purpose,
    String newPassword      // Only required for FORGOT_PASSWORD

) {}
