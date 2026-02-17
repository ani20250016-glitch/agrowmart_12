package com.agrowmart.admin_seller_management.repository;

import com.agrowmart.admin_seller_management.entity.AdminAuditLog;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AdminAuditLogRepository
        extends JpaRepository<AdminAuditLog, Long> {

    List<AdminAuditLog> findByVendorIdOrderByCreatedAtDesc(Long vendorId);
    
    @Query("SELECT a FROM AdminAuditLog a WHERE " +
            "(:searchUser IS NULL OR EXISTS (SELECT u FROM User u WHERE u.id = a.adminId AND u.name LIKE %:searchUser%) " +
            "OR EXISTS (SELECT u FROM User u WHERE u.id = a.vendorId AND u.name LIKE %:searchUser%)) " +
            "AND (:action IS NULL OR a.action = :action) " +
            "AND (:role IS NULL OR EXISTS (SELECT u FROM User u WHERE u.id = a.adminId AND u.role.name = :role)) " +
            "AND (:ipAddress IS NULL OR a.ipAddress = :ipAddress) " +
            "ORDER BY a.createdAt DESC")
    Page<AdminAuditLog> findAllWithFilters(
            @Param("searchUser") String searchUser,
            @Param("action") String action,
            @Param("role") String role,
            @Param("ipAddress") String ipAddress,
            Pageable pageable);
}