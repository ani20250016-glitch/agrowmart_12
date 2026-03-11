package com.agrowmart.dto.auth.farmer;

/**
 * Initiates a phone-based forgot password flow for a farmer.
 */
public record FarmerForgotPasswordRequest(
    String phone
) {}
