//package com.agrowmart.repository;
//
//
//
//import com.agrowmart.entity.FarmerProfile;
//import com.agrowmart.entity.User;
//import org.springframework.data.jpa.repository.JpaRepository;
//import java.util.Optional;
//
//public interface FarmerProfileRepository extends JpaRepository<FarmerProfile, Long> {
//    Optional<FarmerProfile> findByUser(User user);
//    Optional<FarmerProfile> findByUserId(Long userId);
//
//
//    
//}
package com.agrowmart.repository;

import com.agrowmart.admin_seller_management.enums.AccountStatus;
import com.agrowmart.entity.FarmerProfile;
import com.agrowmart.entity.User;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FarmerProfileRepository extends JpaRepository<FarmerProfile, Long> {

    // ── Core Lookups ──────────────────────────────────────────────────
    Optional<FarmerProfile> findByUser(User user);

    Optional<FarmerProfile> findByUserEmail(String email);

    Optional<FarmerProfile> findByUserPhone(String phone);

    Optional<FarmerProfile> findByUuid(String uuid);
    
    Optional<FarmerProfile> findByUserId(Long userId);

    // ── Existence Checks ─────────────────────────────────────────────
    boolean existsByUser(User user);

    boolean existsByAadhaarNumber(String aadhaarNumber);

    boolean existsByPanNumber(String panNumber);

    // ── Soft Delete Aware Queries ─────────────────────────────────────
    Optional<FarmerProfile> findByUserAndDeletedFalse(User user);

    List<FarmerProfile> findAllByDeletedFalse();

    List<FarmerProfile> findAllByDeletedTrue();
    
    @Query("SELECT u FROM User u JOIN FETCH u.role WHERE u.id = :id")
    Optional<User> findByIdWithRole(@Param("id") Long id);

    // ── Account Status Queries ────────────────────────────────────────
    @Query("SELECT fp FROM FarmerProfile fp WHERE fp.accountStatus = :status AND fp.deleted = false")
    List<FarmerProfile> findAllByAccountStatus(
            @Param("status")
            com.agrowmart.admin_seller_management.enums.AccountStatus status
    );

    // ── Profile Completion ────────────────────────────────────────────
    @Query("SELECT fp FROM FarmerProfile fp WHERE fp.profileCompleted = 'true' AND fp.deleted = false")
    List<FarmerProfile> findAllCompletedProfiles();

    @Query("SELECT fp FROM FarmerProfile fp WHERE fp.profileCompleted = 'false' AND fp.deleted = false")
    List<FarmerProfile> findAllIncompleteProfiles();

    // ── KYC Consent ───────────────────────────────────────────────────
    List<FarmerProfile> findAllByKycConsentGivenFalseAndDeletedFalse();
    

 // UserRepository.java (add these queries)
    @Query("SELECT u FROM User u WHERE u.role.name = 'FARMER'")
    Page<User> findAllFarmers(Pageable pageable);

    @Query("SELECT u FROM User u WHERE u.role.name = 'FARMER' AND u.accountStatus = :status")
    Page<User> findFarmersByAccountStatus(@Param("status") AccountStatus status, Pageable pageable);

    @Query("SELECT u FROM User u WHERE u.role.name = 'FARMER' AND " +
           "(LOWER(u.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "u.phone LIKE CONCAT('%', :search, '%'))")
    Page<User> findFarmersBySearch(@Param("search") String search, Pageable pageable);


    // FarmerProfileRepository
   
}