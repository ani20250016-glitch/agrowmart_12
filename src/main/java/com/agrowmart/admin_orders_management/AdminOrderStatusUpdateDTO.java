package com.agrowmart.admin_orders_management;
public record AdminOrderStatusUpdateDTO(
    String newStatus,
    String reason              // optional – especially for cancellations
) {}