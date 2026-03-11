package com.agrowmart.dto.auth.farmer;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Initiates an email-based forgot password flow for a farmer.
 */
public record FarmerEmailForgotPasswordRequest(

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    String email

) {}
