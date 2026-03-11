package com.agrowmart.dto.auth.farmer;

/**
 * Farmer registration — no file uploads at register step.
 * Only basic identity info needed to create account.
 */
public record FarmerRegisterRequest(
    // ── Basic Info ──────────────────────────────────────────
    String name,
    String email,
    String phone,
    String password
) {}
