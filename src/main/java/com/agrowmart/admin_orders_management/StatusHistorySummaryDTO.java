package com.agrowmart.admin_orders_management;

import java.time.LocalDateTime;

// Simplified status history for list view (last few only)
public record StatusHistorySummaryDTO(
    String status,
    LocalDateTime changedAt
) {}