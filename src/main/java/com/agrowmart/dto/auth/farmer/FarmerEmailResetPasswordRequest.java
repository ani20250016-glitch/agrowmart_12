package com.agrowmart.dto.auth.farmer;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Completes the email-based password reset flow for a farmer.
 * Requires the OTP code sent to the farmer's email.
 */
public record FarmerEmailResetPasswordRequest(

    @NotBlank String email,
    @NotBlank String code,

    @NotBlank
    @Size(min = 6, message = "Password must be at least 6 characters")
    String newPassword

) {}
