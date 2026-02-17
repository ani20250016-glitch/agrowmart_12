package com.agrowmart.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

// com.agrowmart.dto.auth.EmailForgotPasswordRequest.java
public record EmailForgotPasswordRequest(
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    String email
) {}