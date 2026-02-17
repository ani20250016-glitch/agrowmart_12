package com.agrowmart.dto.auth.customer;
import jakarta.validation.constraints.Email;
// EmailResetPasswordRequestDto.java
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EmailResetPasswordRequestDto(
    @NotBlank @Email String email,
    @NotBlank @Size(min = 6, max = 6, message = "OTP must be 6 digits") String code,
    @NotBlank @Size(min = 6, message = "New password must be at least 6 characters") String newPassword
) {}