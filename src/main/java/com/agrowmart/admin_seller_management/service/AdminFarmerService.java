package com.agrowmart.admin_seller_management.service;

import com.agrowmart.admin_seller_management.dto.ApiResponseDTO;

import com.agrowmart.admin_seller_management.enums.AccountStatus;
import com.agrowmart.admin_seller_management.enums.DocumentStatus;
import com.agrowmart.entity.FarmerProfile;
import com.agrowmart.entity.User;
import com.agrowmart.repository.FarmerProfileRepository;
import com.agrowmart.repository.UserRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminFarmerService {

    private final UserRepository userRepository;
    private final FarmerProfileRepository farmerProfileRepository;

    public AdminFarmerService(UserRepository userRepository, FarmerProfileRepository farmerProfileRepository) {
        this.userRepository = userRepository;
        this.farmerProfileRepository = farmerProfileRepository;
    }

    // Get paginated farmers with optional filters
    public ApiResponseDTO<Page<User>> getAllFarmers(int page, int size, String search, AccountStatus status) {
        Pageable pageable = PageRequest.of(page, size);

        Page<User> farmers;
        if (search != null && !search.isBlank()) {
            farmers = userRepository.findFarmersBySearch(search.trim(), pageable);
        } else if (status != null) {
            farmers = userRepository.findFarmersByAccountStatus(status, pageable);
        } else {
            farmers = userRepository.findAllFarmers(pageable);
        }

        return new ApiResponseDTO<>(true, "Farmers fetched successfully", farmers);
    }

    // Get single farmer with profile details
    public FarmerProfile getFarmerProfile(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Farmer not found"));

        return farmerProfileRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Farmer profile not found"));
    }

    // Approve farmer (only if Aadhaar & PAN are APPROVED)
    @Transactional
    public void approveFarmer(Long farmerId) {
        FarmerProfile profile = farmerProfileRepository.findByUserId(farmerId)
                .orElseThrow(() -> new RuntimeException("Farmer profile not found"));

        User user = profile.getUser();

        // Enforce: both Aadhaar and PAN must already be approved
        if (profile.getAadhaarStatus() != DocumentStatus.APPROVED ||
            profile.getPanStatus() != DocumentStatus.APPROVED) {
            throw new RuntimeException("Cannot approve farmer: Aadhaar and/or PAN not yet approved");
        }

        // Approve account
        user.setAccountStatus(AccountStatus.APPROVED);
        userRepository.save(user);
    }

    // Reject farmer (sets documents + account to REJECTED)
    @Transactional
    public void rejectFarmer(Long farmerId, String reason) {
        FarmerProfile profile = farmerProfileRepository.findByUserId(farmerId)
                .orElseThrow(() -> new RuntimeException("Farmer profile not found"));

        User user = profile.getUser();

        // Reject documents
        profile.setAadhaarStatus(DocumentStatus.REJECTED);
        profile.setPanStatus(DocumentStatus.REJECTED);
        profile.setRejectionReason(reason);
        farmerProfileRepository.save(profile);

        // Reject account
        user.setAccountStatus(AccountStatus.REJECTED);
        user.setStatusReason(reason);
        userRepository.save(user);
    }

    // Block farmer
    @Transactional
    public void blockFarmer(Long farmerId) {
        User user = userRepository.findById(farmerId)
                .orElseThrow(() -> new RuntimeException("Farmer not found"));
        user.setAccountStatus(AccountStatus.BLOCKED);
        userRepository.save(user);
    }

    // Unblock farmer
    @Transactional
    public void unblockFarmer(Long farmerId) {
        User user = userRepository.findById(farmerId)
                .orElseThrow(() -> new RuntimeException("Farmer not found"));
        user.setAccountStatus(AccountStatus.APPROVED);
        userRepository.save(user);
    }

    // Soft delete farmer (admin action)
    @Transactional
    public void adminSoftDeleteFarmer(Long farmerId) {
        User user = userRepository.findById(farmerId)
                .orElseThrow(() -> new RuntimeException("Farmer not found"));
        user.markAsDeletedByAdmin(null/* current admin entity */);
        userRepository.save(user);
    }

    // Restore deleted farmer
    @Transactional
    public void adminRestoreFarmer(Long farmerId) {
        User user = userRepository.findById(farmerId)
                .orElseThrow(() -> new RuntimeException("Farmer not found"));
        user.restore();
        userRepository.save(user);
    }
}