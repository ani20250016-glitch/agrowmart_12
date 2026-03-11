package com.agrowmart.dto.auth.farmer;

import com.agrowmart.enums.OtpPurpose;
import jakarta.validation.constraints.NotBlank;

/**
 * Request to send an OTP to a farmer's phone number.
 * Purpose can be PHONE_VERIFY or FORGOT_PASSWORD.
 */
public record FarmerOtpRequest(

    @NotBlank String phone,
    @NotBlank OtpPurpose purpose     // PHONE_VERIFY or FORGOT_PASSWORD

) {}
