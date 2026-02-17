package com.agrowmart.dto.auth.customer;

import java.time.LocalDate;

//CustomerProfileResponse.java
public record CustomerProfileResponse(
 Long id,
 String fullName,
 String email,
 String phone,
 String gender,
 String profileImage,
 boolean phoneVerified,
 LocalDate dateOfBirth,          // ← added
 boolean kycCompleted
) {}