package com.agrowmart.admin_orders_management;

import java.math.BigDecimal;

public record OrderItemSummaryDTO(
    Long itemId,
    String productName,
    int quantity,
    BigDecimal totalPrice
) {}