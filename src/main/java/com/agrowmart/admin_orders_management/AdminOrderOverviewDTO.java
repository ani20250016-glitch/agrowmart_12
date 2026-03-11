package com.agrowmart.admin_orders_management;
import com.agrowmart.admin_orders_management.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

//// AdminOrderOverviewDTO.java  (lighter version for list views)
//public record AdminOrderOverviewDTO(
//    String id,
//    Long customerId,
//    String customerName,          // optional – enrich if needed
//    Long merchantId,
//    String merchantName,          // optional
//    String status,
//    String paymentMode,
//    String paymentStatus,
//    BigDecimal totalPrice,
//    LocalDateTime createdAt,
//    LocalDateTime updatedAt,
//    String deliveryMode,
//    String cancelReason,
//    String cancelledBy
//) {}
public record AdminOrderOverviewDTO(
	    String id,
	    Long customerId,
	    String customerName,
	    Long merchantId,                // Shop owner ID
	    String shopName,                // Changed from merchantName
	    String shopPhoto,               // Added - main shop photo
	    String status,
	    String paymentMode,
	    String paymentStatus,
	    BigDecimal totalPrice,
	    LocalDateTime createdAt,
	    LocalDateTime updatedAt,
	    LocalDateTime deliveredAt,      // ← Added for list view
	    String deliveryMode,
	    String cancelReason,
	    String cancelledBy,
	    List<OrderItemSummaryDTO> itemsSummary,          // Merged simplified order items
	    List<StatusHistorySummaryDTO> recentStatusHistory // Merged recent status changes
	) {}