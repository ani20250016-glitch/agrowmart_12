

package com.agrowmart.controller;

import com.agrowmart.dto.auth.order.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.MediaType;
import com.agrowmart.entity.User;
import com.agrowmart.entity.customer.Customer;
import com.agrowmart.entity.order.Order;
import com.agrowmart.exception.AuthExceptions.BusinessValidationException;
import com.agrowmart.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;


import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // ──────────────────────────────────────────────
    // Customer APIs
    // ──────────────────────────────────────────────

    /**
     * Customer places a new order
     */
    @PostMapping("/create")
    @PreAuthorize("hasAuthority('CUSTOMER')")
    public ResponseEntity<OrderResponseDTO> createOrder(
            @AuthenticationPrincipal Customer customer,
            @Valid @RequestBody OrderRequestDTO request) {
        return ResponseEntity.status(201).body(orderService.createOrder(customer, request));
    }

    /**
     * Customer views their own orders
     */
    @GetMapping("/my")
    @PreAuthorize("hasAuthority('CUSTOMER')")
    public ResponseEntity<List<OrderResponseDTO>> getMyOrders(
            @AuthenticationPrincipal Customer customer) {
        return ResponseEntity.ok(orderService.getCustomerOrders(customer));
    }

    /**
     * Customer cancels their own order
     */
    @PostMapping("/cancel/{orderId}")
    @PreAuthorize("hasAuthority('CUSTOMER')")
    public ResponseEntity<OrderResponseDTO> cancelOrder(
    		   @PathVariable("orderId") String orderId,
            @AuthenticationPrincipal Customer customer,
            @Valid @RequestBody OrderCancelRequestDTO request) {
        return ResponseEntity.ok(orderService.cancelOrderByCustomer(orderId, customer, request.reason()));
    }

    // ──────────────────────────────────────────────
    // Vendor (Merchant) APIs
    // ──────────────────────────────────────────────

    /**
     * Vendor sees pending orders (new orders waiting for acceptance)
     */
    @GetMapping("/vendor/pending")
    @PreAuthorize("hasAnyAuthority('VEGETABLE', 'DAIRY', 'SEAFOODMEAT', 'WOMEN', 'FARMER', 'AGRI')")
    public ResponseEntity<List<OrderResponseDTO>> getPendingOrders(
            @AuthenticationPrincipal User vendor) {
        return ResponseEntity.ok(orderService.getVendorPendingOrders(vendor));
    }

    /**
     * Vendor sees all their orders (any status)
     */
    @GetMapping("/vendor/all")
    @PreAuthorize("hasAnyAuthority('VEGETABLE', 'DAIRY', 'SEAFOODMEAT', 'WOMEN', 'FARMER', 'AGRI')")
    public ResponseEntity<List<OrderResponseDTO>> getAllVendorOrders(
            @AuthenticationPrincipal User vendor) {
        return ResponseEntity.ok(orderService.getAllVendorOrders(vendor));
    }

    
    
    @GetMapping("/vendor/scheduled")
    @PreAuthorize("hasAnyAuthority('VEGETABLE','DAIRY','SEAFOODMEAT','WOMEN','FARMER','AGRI')")
    public ResponseEntity<Object> getVendorScheduledOrders(
            @AuthenticationPrincipal User vendor) {
        return ResponseEntity.ok(orderService.getVendorScheduledOrders(vendor));
    }
    
    /**
     * Vendor accepts an order
     */
    @PostMapping("/accept/{orderId}")
    @PreAuthorize("hasAnyAuthority('VEGETABLE', 'DAIRY', 'SEAFOODMEAT', 'WOMEN', 'FARMER', 'AGRI')")
    public ResponseEntity<OrderResponseDTO> acceptOrder(
            @PathVariable("orderId") String orderId,
            @AuthenticationPrincipal User vendor) {
        return ResponseEntity.ok(orderService.acceptOrder(orderId, vendor));
    }

    /**
     * Vendor rejects an order
     */
    @PostMapping("/reject/{orderId}")
    @PreAuthorize("hasAnyAuthority('VEGETABLE', 'DAIRY', 'SEAFOODMEAT', 'WOMEN', 'FARMER', 'AGRI')")
    public ResponseEntity<OrderResponseDTO> rejectOrder(
    		   @PathVariable("orderId") String orderId,
            @AuthenticationPrincipal User vendor) {
        return ResponseEntity.ok(orderService.rejectOrder(orderId, vendor));
    }

    /**
     * Vendor marks order as ready (important decision point)
     * - For self-delivery → goes to OUT_FOR_DELIVERY
     * - For delivery partner → generates pickup QR & notifies delivery boys
     */
    @PostMapping("/{orderId}/ready")
    @PreAuthorize("hasAnyAuthority('VEGETABLE', 'DAIRY', 'SEAFOODMEAT', 'WOMEN', 'FARMER', 'AGRI')")
    public ResponseEntity<OrderResponseDTO> markOrderReady(
    		   @PathVariable("orderId") String orderId,
            @AuthenticationPrincipal User vendor) {
        return ResponseEntity.ok(orderService.markOrderReady(orderId, vendor));
    }

    /**
     * Vendor generates / regenerates pickup QR code token
     * (Only needed for DELIVERY_PARTNER mode)
     */
    @PostMapping("/{orderId}/generate-pickup-qr")
    @PreAuthorize("hasAnyAuthority('VEGETABLE', 'DAIRY', 'SEAFOODMEAT', 'WOMEN', 'FARMER', 'AGRI')")
    public ResponseEntity<OrderResponseDTO> generatePickupQR(
    		   @PathVariable("orderId") String orderId,
            @AuthenticationPrincipal User vendor) {
        return ResponseEntity.ok(orderService.generateVendorPickupQR(orderId, vendor));
    }

    /**
     * Vendor cancels their accepted/pending order
     */
    @PostMapping("/vendor/cancel/{orderId}")
    @PreAuthorize("hasAnyAuthority('VEGETABLE', 'DAIRY', 'SEAFOODMEAT', 'WOMEN', 'FARMER', 'AGRI')")
    public ResponseEntity<OrderResponseDTO> vendorCancelOrder(
    		   @PathVariable("orderId") String orderId,
            @AuthenticationPrincipal User vendor,
            @Valid @RequestBody OrderCancelRequestDTO request) {
        return ResponseEntity.ok(orderService.cancelOrderByVendor(orderId, vendor, request.reason()));
    }

    /**
     * Vendor confirms cash collected (COD orders only)
     */
    @PostMapping("/cod-collected/{orderId}")
    @PreAuthorize("hasAnyAuthority('VEGETABLE', 'DAIRY', 'SEAFOODMEAT', 'WOMEN', 'FARMER', 'AGRI')")
    public ResponseEntity<OrderResponseDTO> confirmCodCollected(
    		   @PathVariable("orderId") String orderId,
            @AuthenticationPrincipal User vendor) {
        return ResponseEntity.ok(orderService.confirmCodCollected(orderId, vendor));
    }

    
    

    // ──────────────────────────────────────────────
    // Delivery Partner APIs
    // ──────────────────────────────────────────────

    /**
     * Delivery Partner scans QR code
     * - VENDOR_PICKUP: pickup from vendor shop
     * - USER_DELIVERY: delivery confirmation to customer
     */
   
    @PostMapping("/{orderId}/scan")
    @PreAuthorize("hasAnyAuthority('DELIVERY', 'VEGETABLE', 'DAIRY', 'SEAFOODMEAT', 'WOMEN', 'FARMER', 'AGRI')")
    public ResponseEntity<OrderResponseDTO> scanQrCode(
    		  @PathVariable("orderId") String orderId,
            @Valid @RequestBody ScanRequestDTO scanRequest,
            @AuthenticationPrincipal User scanner) {
        return ResponseEntity.ok(orderService.scanToken(orderId, scanRequest, scanner));
    }
    

    // Quick status check
    @GetMapping("/{orderId}/status")
    @PreAuthorize("hasAnyAuthority('CUSTOMER','VEGETABLE','DAIRY','SEAFOODMEAT','WOMEN','FARMER','AGRI','DELIVERY')")
    public ResponseEntity<OrderStatusResponseDTO> getOrderStatus(@PathVariable String orderId) {
        return ResponseEntity.ok(orderService.getOrderStatus(orderId));
    }
    
    
    
    @PostMapping("/create-from-cart")
    @PreAuthorize("hasAuthority('CUSTOMER')")
    public ResponseEntity<Object> createOrderFromCart(
            @AuthenticationPrincipal Customer customer,
            @Valid @RequestBody OrderRequestDTO request) {

        // Safety check: prevent people from sending items by mistake
        if (request.items() != null && !request.items().isEmpty()) {
            throw new BusinessValidationException(
                "When using /create-from-cart, do NOT send 'items'. " +
                "Items are automatically taken from your cart."
            );
        }

        return ResponseEntity.status(201).body(
            orderService.createOrderFromCart(customer, request)
        );
    }
    

    
  //--------
 // Vendor clicks "Show Pickup QR" button (only DELIVERY_PARTNER mode)
    @PostMapping("/{orderId}/vendor/refresh-pickup-qr")
    @PreAuthorize("hasAnyAuthority('VEGETABLE','DAIRY','SEAFOODMEAT','WOMEN','FARMER','AGRI')")
    public ResponseEntity<OrderResponseDTO> refreshVendorPickupQR(
    		   @PathVariable("orderId") String orderId,
            @AuthenticationPrincipal User vendor) {
        Order updatedOrder = orderService.refreshVendorPickupQR(orderId, vendor);
        return ResponseEntity.ok(orderService.mapToResponse(updatedOrder));
    }

    // Customer clicks "Show Delivery QR" button
    @PostMapping("/{orderId}/customer/refresh-delivery-qr")
    @PreAuthorize("hasAuthority('CUSTOMER')")
    public ResponseEntity<OrderResponseDTO> refreshCustomerDeliveryQR(
    		   @PathVariable("orderId") String orderId,
            @AuthenticationPrincipal Customer customer) {
        Order updatedOrder = orderService.refreshCustomerDeliveryQR(orderId, customer);
        return ResponseEntity.ok(orderService.mapToResponse(updatedOrder));
    }
    
    
  //----otp
    @PostMapping(value = "/{orderId}/confirm-delivery-otp", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyAuthority('VEGETABLE','DAIRY','SEAFOODMEAT','WOMEN','FARMER','AGRI')")
    public ResponseEntity<OrderResponseDTO> confirmDeliveryWithOtpAndPhoto(
            @PathVariable("orderId") String orderId,
            @RequestPart("otp") String otp,
            @RequestPart(value = "proofPhoto", required = true) MultipartFile proofPhoto,
            @AuthenticationPrincipal User vendor) throws IOException {

        if (otp == null || otp.trim().length() != 6 || !otp.matches("\\d{6}")) {
            throw new BusinessValidationException("Valid 6-digit OTP required");
        }

        if (proofPhoto == null || proofPhoto.isEmpty()) {
            throw new BusinessValidationException("Proof photo is required");
        }

        Order updated = orderService.confirmDeliveryWithOtp(orderId, otp.trim(), proofPhoto, vendor);
        return ResponseEntity.ok(orderService.mapToResponse(updated));
    }
}
