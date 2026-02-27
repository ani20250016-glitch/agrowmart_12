package com.agrowmart.admin_seller_management.controller;

import com.agrowmart.admin_seller_management.dto.ApiResponseDTO;
import com.agrowmart.admin_seller_management.dto.DocumentVerificationRequestDTO;
import com.agrowmart.admin_seller_management.service.AdminSellerService;
import com.agrowmart.admin_seller_management.service.AdminVerificationService;
import com.agrowmart.admin_seller_management.enums.AccountStatus;
import com.agrowmart.admin_seller_management.enums.RejectReason;
import com.agrowmart.admin_seller_management.repository.AdminAuditLogRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/vendors")
@PreAuthorize("hasAuthority('ADMIN')")
public class AdminSellerController {

    private final AdminSellerService sellerService;
    private final AdminVerificationService verificationService;
    private final AdminAuditLogRepository adminAuditLogRepository;

    public AdminSellerController(
            AdminSellerService sellerService,
            AdminVerificationService verificationService,AdminAuditLogRepository adminAuditLogRepository) {
        this.sellerService = sellerService;
        this.verificationService = verificationService;
        this.adminAuditLogRepository=adminAuditLogRepository;
    }

    @GetMapping
    public ResponseEntity<ApiResponseDTO<?>> getAllVendors(
    		@RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "status", required = false) AccountStatus status) {

        return ResponseEntity.ok(
                sellerService.getVendors(page, size, search, status)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDTO<?>> getVendorProfile(
    		@PathVariable("id") Long id){

        return ResponseEntity.ok(
                new ApiResponseDTO<>(
                        true,
                        "Vendor profile fetched",
                        sellerService.getVendorProfile(id)
                )
        );
    }

//    @PutMapping("/{id}/approve")
//    public ResponseEntity<ApiResponseDTO<?>> approve(
//    		@PathVariable("id") Long id,HttpServletRequest request) {
//
////        verificationService.approveVendor(id);
//    	// 21 Jan 
//    	sellerService.approveVendor(id);
//
//        return ResponseEntity.ok(
//                new ApiResponseDTO<>(true, "Vendor approved successfully")
//        );
//    }
    @PutMapping("/{id}/approve")
    public ResponseEntity<ApiResponseDTO<?>> approve(
            @PathVariable("id") Long id,
            HttpServletRequest request) {  // ← added

        String ipAddress = request.getRemoteAddr();
        sellerService.approveVendor(id, ipAddress);  // ← fixed: added ipAddress

        return ResponseEntity.ok(
                new ApiResponseDTO<>(true, "Vendor approved successfully")
        );
    }

//    @PutMapping("/{id}/reject")
//    public ResponseEntity<ApiResponseDTO<?>> reject(
//            @PathVariable Long id,
//            @Valid @RequestBody DocumentVerificationRequestDTO request) {
//
//        verificationService.rejectVendor(id, request);
//        return ResponseEntity.ok(
//                new ApiResponseDTO<>(true, "Vendor rejected successfully")
//        );
//    }
//    @PutMapping("/{id}/reject")
//    public ResponseEntity<ApiResponseDTO<?>> reject(
//            @PathVariable Long id,
//            @Valid @RequestBody DocumentVerificationRequestDTO request) {
//
//        String reason;
//
//        if (request.getRejectReason() == RejectReason.OTHER) {
//            reason = request.getCustomReason();
//        } else {
//            reason = request.getRejectReason().name(); // enum → string
//        }
//
//        sellerService.rejectVendor(id, reason);
//
//        return ResponseEntity.ok(
//                new ApiResponseDTO<>(true, "Vendor rejected successfully")
//        );
//    }
//    @PutMapping("/{id}/reject")
//    public ResponseEntity<ApiResponseDTO<?>> reject(
//    		@PathVariable("id") Long id,
//            @Valid @RequestBody DocumentVerificationRequestDTO requestDto,HttpServletRequest request) {
//
//        String reason;
//        if (((DocumentVerificationRequestDTO) request).getRejectReason() == RejectReason.OTHER) {
//            reason = ((DocumentVerificationRequestDTO) request).getCustomReason();
//        } else {
//            reason = ((DocumentVerificationRequestDTO) request).getRejectReason().name();
//        }
//
//        sellerService.rejectVendor(id, request,ipAddress);
//
//        return ResponseEntity.ok(
//                new ApiResponseDTO<>(true, "Vendor rejected successfully")
//        );
//    }
    @PutMapping("/{id}/reject")
    public ResponseEntity<ApiResponseDTO<?>> reject(
            @PathVariable("id") Long id,
            @Valid @RequestBody DocumentVerificationRequestDTO requestDto,
            HttpServletRequest httpRequest) {

        String ipAddress = getClientIp(httpRequest);

        // Let the SERVICE handle reason + selective rejection
        sellerService.rejectVendor(id, requestDto, ipAddress);

        return ResponseEntity.ok(
                new ApiResponseDTO<>(true, "Vendor rejected successfully")
        );
    }
    
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
            // Multiple IPs possible → take the first real client IP
            return ip.split(",")[0].trim();
        }
        ip = request.getHeader("X-Real-IP");
        if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
            return ip;
        }
        ip = request.getHeader("Proxy-Client-IP");
        if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
            return ip;
        }
        return request.getRemoteAddr();
    }
    
//    @PutMapping("/{id}/block")
//    public ResponseEntity<ApiResponseDTO<?>> block(
//    		@PathVariable("id") Long id) {
//
//        sellerService.blockVendor(id);
//        return ResponseEntity.ok(
//                new ApiResponseDTO<>(true, "Vendor blocked")
//        );
//    }
    @PutMapping("/{id}/block")
    public ResponseEntity<ApiResponseDTO<?>> block(
            @PathVariable("id") Long id,
            HttpServletRequest request) {  // ← added

        String ipAddress = request.getRemoteAddr();
        sellerService.blockVendor(id, ipAddress);  // ← fixed: added ipAddress

        return ResponseEntity.ok(
                new ApiResponseDTO<>(true, "Vendor blocked")
        );
    }

//    @PutMapping("/{id}/unblock")
//    public ResponseEntity<ApiResponseDTO<?>> unblock(
//    		@PathVariable("id") Long id){
//
//        sellerService.unblockVendor(id);
//        return ResponseEntity.ok(
//                new ApiResponseDTO<>(true, "Vendor unblocked")
//        );
//    }
    @PutMapping("/{id}/unblock")
    public ResponseEntity<ApiResponseDTO<?>> unblock(
            @PathVariable("id") Long id,
            HttpServletRequest request) {  // ← added

        String ipAddress = request.getRemoteAddr();
        sellerService.unblockVendor(id, ipAddress);  // ← fixed: added ipAddress

        return ResponseEntity.ok(
                new ApiResponseDTO<>(true, "Vendor unblocked")
        );
    }
    
//    @DeleteMapping("/{id}/delete")
//    public ResponseEntity<ApiResponseDTO<?>> adminDeleteVendor(
//    		@PathVariable("id") Long id) {
//
//        sellerService.adminSoftDeleteVendor(id);
//
//        return ResponseEntity.ok(
//                new ApiResponseDTO<>(true, "Vendor profile deactivated by admin")
//        );
//    }

//    @PostMapping("/{id}/restore")
//    public ResponseEntity<ApiResponseDTO<?>> adminRestoreVendor(
//    		@PathVariable("id") Long id){
//
//        sellerService.adminRestoreVendor(id);
//
//        return ResponseEntity.ok(
//                new ApiResponseDTO<>(true, "Vendor profile restored successfully")
//        );
//    }
    @DeleteMapping("/{id}/delete")
    public ResponseEntity<ApiResponseDTO<?>> adminDeleteVendor(
            @PathVariable("id") Long id,
            HttpServletRequest request) {  // ← added

        String ipAddress = request.getRemoteAddr();
        sellerService.adminSoftDeleteVendor(id, ipAddress);  // ← fixed: added ipAddress

        return ResponseEntity.ok(
                new ApiResponseDTO<>(true, "Vendor profile deactivated by admin")
        );
    }
    /**
     * 🔁 Restore List Page
     */
    @GetMapping("/deleted")
    public ResponseEntity<ApiResponseDTO<?>> getDeletedVendors(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(
                sellerService.getDeletedVendors(page, size)
        );
    }
    
    @GetMapping("/{id}/audit-logs")
    public ResponseEntity<ApiResponseDTO<?>> getVendorAuditLogs(
    		@PathVariable("id") Long id){

        return ResponseEntity.ok(
                new ApiResponseDTO<>(
                        true,
                        "Audit logs fetched",
                        adminAuditLogRepository.findByVendorIdOrderByCreatedAtDesc(id)
                )
        );
    }
    
    @GetMapping("/audit-logs")
    public ResponseEntity<ApiResponseDTO<?>> getAllAuditLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String searchUser,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String ipAddress) {
        return ResponseEntity.ok(
                sellerService.getAllAuditLogs(page, size, searchUser, action, role, ipAddress)
        );
    }

// // 🔥 NEW: Endpoint to see specific seller's products
//    @GetMapping("/{id}/products")
//    public ResponseEntity<ApiResponseDTO<?>> getVendorProducts(@PathVariable Long id) {
//        return ResponseEntity.ok(new ApiResponseDTO<>(true, "Vendor products fetched", sellerService.getProductsByVendorId(id)));
//    }
    /**
     * Get all products (Regular, Women, and Agri) for a specific seller
     */
    @GetMapping("/{id}/products")
    public ResponseEntity<ApiResponseDTO<?>> getVendorProducts(
            @PathVariable("id") Long id   // 🔥 THIS IS THE FIX
    ) {
        return ResponseEntity.ok(
                new ApiResponseDTO<>(
                        true,
                        "Vendor products fetched successfully",
                        sellerService.getProductsByVendorId(id)
                )
        );
    }

}