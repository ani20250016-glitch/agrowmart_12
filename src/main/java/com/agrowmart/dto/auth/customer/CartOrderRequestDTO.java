package com.agrowmart.dto.auth.customer;

import java.time.LocalDate;

import com.agrowmart.enums.DeliveryMode;

// CartOrderRequestDTO.java
public record CartOrderRequestDTO(
    Long deliveryAddressId,
    String paymentMode,
    DeliveryMode deliveryMode,
    LocalDate scheduledDate,      // optional
    String scheduledSlot,         // optional
    String promoCode              // optional
) {}