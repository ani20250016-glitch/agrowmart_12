package com.agrowmart.dto.auth.customer;

import java.time.LocalDate;

//
//public record CustomerRegisterRequest(
//     String name,
//     String email,
//     String phone,
//     String password
//) {}

public record CustomerRegisterRequest(
	    String fullName,
	    String email,
	    String phone,
	    String password,
	    LocalDate dateOfBirth,          // ← added (can be null if optional)
	    Boolean agreeTerms              // ← added (should be true to register)
	) {}