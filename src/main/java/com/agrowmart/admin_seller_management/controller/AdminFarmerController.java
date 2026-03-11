package com.agrowmart.admin_seller_management.controller;

import com.agrowmart.admin_seller_management.dto.ApiResponseDTO;
import com.agrowmart.admin_seller_management.dto.DocumentVerificationRequestDTO;
import com.agrowmart.admin_seller_management.enums.AccountStatus;
import com.agrowmart.admin_seller_management.enums.RejectReason;
import com.agrowmart.admin_seller_management.service.AdminAuditService;
import com.agrowmart.admin_seller_management.service.AdminFarmerService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/farmers")
@PreAuthorize("hasAuthority('ADMIN')")
public class AdminFarmerController {

    private final AdminFarmerService farmerService;
    private final AdminAuditService auditService;

    public AdminFarmerController(AdminFarmerService farmerService, AdminAuditService auditService) {
        this.farmerService = farmerService;
        this.auditService = auditService;
    }

    // ──────────────────────────────────────────────
    // Get All Farmers (paginated + filters)
    // ──────────────────────────────────────────────
    @GetMapping
    public ResponseEntity<ApiResponseDTO<?>> getAllFarmers(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "status", required = false) AccountStatus status) {
        return ResponseEntity.ok(
                farmerService.getAllFarmers(page, size, search, status)
        );
    }

    // ──────────────────────────────────────────────
    // Get Single Farmer Profile (shows Aadhaar/PAN status)
    // ──────────────────────────────────────────────
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDTO<?>> getFarmerProfile(@PathVariable("id") Long id) {
        return ResponseEntity.ok(
                new ApiResponseDTO<>(
                        true,
                        "Farmer profile fetched successfully",
                        farmerService.getFarmerProfile(id)
                )
        );
    }

    // ──────────────────────────────────────────────
    // APPROVE Farmer
    // Sets AadhaarStatus & PanStatus → APPROVED
    // Sets AccountStatus → APPROVED
    // ──────────────────────────────────────────────
    @PutMapping("/{id}/approve")
    public ResponseEntity<ApiResponseDTO<?>> approveFarmer(
            @PathVariable("id") Long id,
            HttpServletRequest request) {

        String ipAddress = getClientIp(request);

        farmerService.approveFarmer(id);

        auditService.log(
                getCurrentAdminId(),  // ← Replace with your real admin ID logic
                id,
                "APPROVE_FARMER",
                "Farmer approved after Aadhaar & PAN verification",
                AccountStatus.PENDING.name(),
                AccountStatus.APPROVED.name(),
                ipAddress
        );

        return ResponseEntity.ok(
                new ApiResponseDTO<>(true, "Farmer approved successfully")
        );
    }

    // ──────────────────────────────────────────────
    // REJECT Farmer (with reason)
    // Sets AadhaarStatus & PanStatus → REJECTED
    // Sets AccountStatus → REJECTED + rejection reason
    // ──────────────────────────────────────────────
    @PutMapping("/{id}/reject")
    public ResponseEntity<ApiResponseDTO<?>> rejectFarmer(
            @PathVariable("id") Long id,
            @Valid @RequestBody DocumentVerificationRequestDTO requestDto,
            HttpServletRequest httpRequest) {

        String ipAddress = getClientIp(httpRequest);

        String reason;
        if (requestDto.getRejectReason() == RejectReason.OTHER) {
            reason = requestDto.getCustomReason() != null 
                    ? requestDto.getCustomReason().trim() 
                    : "Other reason (no custom reason provided)";
        } else {
            reason = requestDto.getRejectReason().name();
        }

        farmerService.rejectFarmer(id, reason);

        auditService.log(
                getCurrentAdminId(),
                id,
                "REJECT_FARMER",
                reason,
                AccountStatus.PENDING.name(),
                AccountStatus.REJECTED.name(),
                ipAddress
        );

        return ResponseEntity.ok(
                new ApiResponseDTO<>(true, "Farmer rejected successfully")
        );
    }

    // ──────────────────────────────────────────────
    // BLOCK Farmer
    // ──────────────────────────────────────────────
    @PutMapping("/{id}/block")
    public ResponseEntity<ApiResponseDTO<?>> blockFarmer(
            @PathVariable("id") Long id,
            HttpServletRequest request) {

        String ipAddress = getClientIp(request);

        farmerService.blockFarmer(id);

        auditService.log(
                getCurrentAdminId(),
                id,
                "BLOCK_FARMER",
                "Farmer account blocked by admin",
                AccountStatus.APPROVED.name(),
                AccountStatus.BLOCKED.name(),
                ipAddress
        );

        return ResponseEntity.ok(
                new ApiResponseDTO<>(true, "Farmer blocked successfully")
        );
    }

    // ──────────────────────────────────────────────
    // UNBLOCK Farmer
    // ──────────────────────────────────────────────
    @PutMapping("/{id}/unblock")
    public ResponseEntity<ApiResponseDTO<?>> unblockFarmer(
            @PathVariable("id") Long id,
            HttpServletRequest request) {

        String ipAddress = getClientIp(request);

        farmerService.unblockFarmer(id);

        auditService.log(
                getCurrentAdminId(),
                id,
                "UNBLOCK_FARMER",
                "Farmer account unblocked by admin",
                AccountStatus.BLOCKED.name(),
                AccountStatus.APPROVED.name(),
                ipAddress
        );

        return ResponseEntity.ok(
                new ApiResponseDTO<>(true, "Farmer unblocked successfully")
        );
    }

    // ──────────────────────────────────────────────
    // Soft Delete Farmer (Admin action)
    // ──────────────────────────────────────────────
    @DeleteMapping("/{id}/delete")
    public ResponseEntity<ApiResponseDTO<?>> adminDeleteFarmer(
            @PathVariable("id") Long id,
            HttpServletRequest request) {

        String ipAddress = getClientIp(request);

        farmerService.adminSoftDeleteFarmer(id);

        auditService.log(
                getCurrentAdminId(),
                id,
                "DELETE_FARMER",
                "Farmer account soft-deleted by admin",
                null,
                "DELETED",
                ipAddress
        );

        return ResponseEntity.ok(
                new ApiResponseDTO<>(true, "Farmer account deactivated by admin")
        );
    }

    // ──────────────────────────────────────────────
    // Restore Deleted Farmer
    // ──────────────────────────────────────────────
    @PostMapping("/{id}/restore")
    public ResponseEntity<ApiResponseDTO<?>> adminRestoreFarmer(
            @PathVariable("id") Long id,
            HttpServletRequest request) {

        String ipAddress = getClientIp(request);

        farmerService.adminRestoreFarmer(id);

        auditService.log(
                getCurrentAdminId(),
                id,
                "RESTORE_FARMER",
                "Farmer account restored by admin",
                "DELETED",
                AccountStatus.PENDING.name(),
                ipAddress
        );

        return ResponseEntity.ok(
                new ApiResponseDTO<>(true, "Farmer account restored successfully")
        );
    }

    // ──────────────────────────────────────────────
    // Helper: Extract client IP (same as your vendor controller)
    // ──────────────────────────────────────────────
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
            return ip.split(",")[0].trim();
        }
        ip = request.getHeader("X-Real-IP");
        if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
            return ip;
        }
        return request.getRemoteAddr();
    }

    // Placeholder: Replace with real admin ID from JWT/SecurityContext
    private Long getCurrentAdminId() {
        // Example: from JWT / SecurityContext
        // return ((AdminDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal()).getId();
        return 1L; // ← MUST REPLACE IN PRODUCTION
    }
}