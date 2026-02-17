package com.agrowmart.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// com.agrowmart.dto.auth.EmailResetPasswordRequest.java
public record EmailResetPasswordRequest(
    @NotBlank String email,
    @NotBlank String code,
    @NotBlank @Size(min = 6, message = "Password must be at least 6 characters")
    String newPassword
) {}