package com.agrowmart.admin_orders_management;

import com.agrowmart.admin_orders_management.AdminOrderDetailDTO;
import com.agrowmart.admin_orders_management.AdminOrderOverviewDTO;
import com.agrowmart.admin_orders_management.AdminOrderStatusUpdateDTO;
import com.agrowmart.dto.auth.order.OrderResponseDTO;
import com.agrowmart.exception.AuthExceptions.BusinessValidationException;
import com.agrowmart.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for Admin-level order management
 */
@RestController
@RequestMapping("/api/admin/orders")
@PreAuthorize("hasAuthority('ADMIN')")
public class AdminOrderController {

    private final OrderService orderService;

    public AdminOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * Get list of all orders with optional filters (for admin dashboard / list view)
     */
    @GetMapping
    public ResponseEntity<List<AdminOrderOverviewDTO>> getAllOrders(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long merchantId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        return ResponseEntity.ok(
                orderService.getAllOrdersForAdmin(status, merchantId, from, to, pageable)
        );
    }

    /**
     * Get full detailed view of a single order
     */
    @GetMapping("/{orderId}")
    public ResponseEntity<AdminOrderDetailDTO> getOrderDetail(
            @PathVariable String orderId) {

        return ResponseEntity.ok(
                orderService.getOrderDetailForAdmin(orderId)
        );
    }

    /**
     * Admin manually changes order status
     * Example: from PENDING → ACCEPTED, or OUT_FOR_DELIVERY → DELIVERED, etc.
     */
    @PatchMapping("/{orderId}/status")
    public ResponseEntity<OrderResponseDTO> updateOrderStatus(
            @PathVariable String orderId,
            @Valid @RequestBody AdminOrderStatusUpdateDTO request) {

        // In real production code you should inject @AuthenticationPrincipal User admin
        // and pass it to the service for audit logging
        // For now we pass null (you can improve this later)

        return ResponseEntity.ok(
                orderService.updateOrderStatusByAdmin(orderId, request, null)
        );
    }

    /**
     * Admin cancels an order (with mandatory reason)
     */
    @PostMapping("/{orderId}/cancel")
    public ResponseEntity<OrderResponseDTO> cancelOrderByAdmin(
            @PathVariable String orderId,
            @RequestBody Map<String, String> body) {

        String reason = body.get("reason");
        if (reason == null || reason.trim().isBlank()) {
            throw new BusinessValidationException("Cancellation reason is required");
        }

        return ResponseEntity.ok(
                orderService.cancelOrderByAdmin(orderId, reason, null)
        );
    }

    /**
     * DANGEROUS: Force delete an order (permanently removes it from database)
     * Should be protected with extra checks / 2FA / special permission in production
     */
    @DeleteMapping("/{orderId}/force-delete")
    public ResponseEntity<Void> forceDeleteOrder(
            @PathVariable String orderId) {

        // In real code: pass authenticated admin user for logging
        orderService.forceDeleteOrder(orderId, null);

        return ResponseEntity.noContent().build();
    }
}