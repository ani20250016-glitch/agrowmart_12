package com.agrowmart.admin_orders_management;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.agrowmart.dto.auth.order.OrderItemResponseDTO;
import com.agrowmart.entity.customer.CustomerAddress;

//public record AdminOrderDetailDTO(
//    String id,
//    CustomerSummaryDTO customer,
//    MerchantSummaryDTO merchant,
//    String status,
//    String paymentMode,
//    String paymentStatus,
//    BigDecimal subtotal,
//    BigDecimal discountAmount,
//    BigDecimal deliveryCharge,
//    BigDecimal totalPrice,
//    String promoCode,
//    LocalDateTime createdAt,
//    LocalDateTime updatedAt,
//    LocalDateTime deliveredAt,
//    String deliveryMode,
//    CustomerAddress deliveryAddress,
//    List<OrderItemResponseDTO> items,
//    String cancelReason,
//    String cancelledBy,
//    LocalDateTime cancelledAt,
//    Long deliveryPartnerId,
//    LocalDateTime pickupTime
//) {}
public record AdminOrderDetailDTO(
	    String id,
	    CustomerSummaryDTO customer,
	    MerchantSummaryDTO merchant,
	    String status,
	    String paymentMode,
	    String paymentStatus,
	    BigDecimal subtotal,
	    BigDecimal discountAmount,
	    BigDecimal deliveryCharge,
	    BigDecimal totalPrice,
	    String promoCode,
	    LocalDateTime createdAt,
	    LocalDateTime updatedAt,
	    LocalDateTime deliveredAt,
	    String deliveryMode,
	    CustomerAddress deliveryAddress,
	    List<OrderItemResponseDTO> items,                // Full items in detail view
	    String cancelReason,
	    String cancelledBy,
	    LocalDateTime cancelledAt,
	    Long deliveryPartnerId,
	    LocalDateTime pickupTime
	) {}