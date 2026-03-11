//package com.agrowmart.entity;
//
//
//import jakarta.persistence.*;
//import com.fasterxml.jackson.annotation.JsonProperty;
//
//@Entity
//@Table(name = "farmer_profiles")
//public class FarmerProfile {
//
// @Id
// @GeneratedValue(strategy = GenerationType.IDENTITY)
// private Long id;
//
// // One FarmerProfile belongs to exactly one User
// @OneToOne
// @JoinColumn(name = "user_id", nullable = false, unique = true)
// private User user;
//
// @Column(name = "state", length = 100)
// private String state;
// 
// 
//
// 
// 
// 
// @Column(name = "bank_name", length = 100)
// private String bankName;
//
// @Column(name = "account_holder_name", length = 100)
// private String accountHolderName;
//
// @Column(name = "bank_account_number", length = 50)
// private String bankAccountNumber;
//
// @Column(name = "ifsc_code", length = 20)
// private String ifscCode;
//
// @Column(name = "profile_completed", nullable = false, columnDefinition = "VARCHAR(10) DEFAULT 'false'")
// private String profileCompleted = "false";
//
// // Constructors
// public FarmerProfile() {}
// public FarmerProfile(User user) {
//     this.user = user;
// }
//
// // Getters & Setters
// public Long getId() { return id; }
// public void setId(Long id) { this.id = id; }
//
// public User getUser() { return user; }
// public void setUser(User user) { this.user = user; }
//
// public String getState() { return state; }
// public void setState(String state) { this.state = state; }
//
//
// public String getBankName() { return bankName; }
// public void setBankName(String bankName) { this.bankName = bankName; }
//
// public String getAccountHolderName() { return accountHolderName; }
// public void setAccountHolderName(String accountHolderName) { this.accountHolderName = accountHolderName; }
//
// public String getBankAccountNumber() { return bankAccountNumber; }
// public void setBankAccountNumber(String bankAccountNumber) { this.bankAccountNumber = bankAccountNumber; }
//
// public String getIfscCode() { return ifscCode; }
// public void setIfscCode(String ifscCode) { this.ifscCode = ifscCode; }
//
// public String getProfileCompleted() { return profileCompleted; }
// public void setProfileCompleted(String profileCompleted) { this.profileCompleted = profileCompleted; }
//}
package com.agrowmart.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.agrowmart.admin_seller_management.entity.Admin;
import com.agrowmart.admin_seller_management.enums.AccountStatus;
import com.agrowmart.admin_seller_management.enums.DocumentStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Farmer-specific profile details.
 * One-to-one relationship with User entity.
 * Contains KYC, bank details, document statuses, soft-delete,
 * account status, and consent fields — mirrored from User entity.
 */
@Entity
@Table(
    name = "farmer_profiles",
    indexes = {
        @Index(name = "idx_farmer_profile_user_id",      columnList = "user_id"),
        @Index(name = "idx_farmer_profile_account_status", columnList = "account_status"),
        @Index(name = "idx_farmer_profile_deleted",       columnList = "deleted")
    }
)
public class FarmerProfile {

    // ══════════════════════════════════════════════════════════════
    // PRIMARY KEY & UUID
    // ══════════════════════════════════════════════════════════════

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(columnDefinition = "BIGINT UNSIGNED")
    private Long id;

    @Column(columnDefinition = "CHAR(36)", nullable = false, unique = true)
    private String uuid = UUID.randomUUID().toString();

    // ══════════════════════════════════════════════════════════════
    // RELATIONSHIP — One FarmerProfile ↔ One User
    // ══════════════════════════════════════════════════════════════

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;
    
   

    // ══════════════════════════════════════════════════════════════
    // BASIC PROFILE FIELDS
    // ══════════════════════════════════════════════════════════════

    @Column(length = 100, nullable = false)
    private String name;

    @Column(length = 255, unique = true)
    private String email;

    @Column(length = 15, unique = true)
    private String phone;

    @Column(name = "phone_verified", columnDefinition = "TINYINT(1) DEFAULT 0")
    private boolean phoneVerified = false;

    @Column(name = "photo_url", length = 500)
    private String photoUrl;

    @Column(name = "fcm_token", length = 1000)
    private String fcmToken;

    // ══════════════════════════════════════════════════════════════
    // LOCATION / ADDRESS FIELDS
    // ══════════════════════════════════════════════════════════════

    @Column(columnDefinition = "TEXT")
    private String address;

    @Column(length = 100)
    private String city;

    @Column(length = 100)
    private String state;

    @Column(length = 100)
    private String country = "India";

    @Column(name = "postal_code", length = 20)
    private String postalCode;

    @Column(name = "district", length = 100)
    private String district;

    @Column(name = "village", length = 100)
    private String village;

    @Column(name = "land_area_acres", precision = 10, scale = 2)
    private BigDecimal landAreaAcres;

    // ══════════════════════════════════════════════════════════════
    // KYC & DOCUMENT NUMBER FIELDS
    // ══════════════════════════════════════════════════════════════

    @Column(name = "aadhaar_number", length = 12)
    private String aadhaarNumber;

    @Column(name = "pan_number", length = 10)
    private String panNumber;

    /** Format: UDYAM-XX-00-0000000 */
    @Column(name = "udyam_registration_number", length = 20)
    private String udyamRegistrationNumber;

    /** Optional */
    @Column(name = "gst_certificate_number", length = 15)
    private String gstCertificateNumber;

    @Column(name = "trade_license_number", length = 100)
    private String tradeLicenseNumber;

    /** Optional */
    @Column(name = "fssai_license_number", length = 50)
    private String fssaiLicenseNumber;

    /** Optional */
    @Column(name = "health_safety_certificate_number", length = 100)
    private String healthSafetyCertificateNumber;

    // ══════════════════════════════════════════════════════════════
    // KYC DOCUMENT IMAGE PATHS
    // ══════════════════════════════════════════════════════════════

    @Column(name = "aadhaar_image_path", length = 500)
    private String aadhaarImagePath;

    @Column(name = "pan_image_path", length = 500)
    private String panImagePath;

    @Column(name = "udyam_registration_image_path", length = 500)
    private String udyamRegistrationImagePath;

    @Column(name = "fssai_license_path", length = 500)
    private String fssaiLicensePath;

    // ══════════════════════════════════════════════════════════════
    // DOCUMENT VERIFICATION STATUSES
    // ══════════════════════════════════════════════════════════════

    @Enumerated(EnumType.STRING)
    @Column(name = "aadhaar_status",
            columnDefinition = "ENUM('PENDING','APPROVED','REJECTED') DEFAULT 'PENDING'")
    private DocumentStatus aadhaarStatus = DocumentStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "pan_status",
            columnDefinition = "ENUM('PENDING','APPROVED','REJECTED') DEFAULT 'PENDING'")
    private DocumentStatus panStatus = DocumentStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "udhyam_status",
            columnDefinition = "ENUM('PENDING','APPROVED','REJECTED') DEFAULT 'PENDING'")
    private DocumentStatus udhyamStatus = DocumentStatus.PENDING;

    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;

    // ══════════════════════════════════════════════════════════════
    // BANK DETAILS
    // ══════════════════════════════════════════════════════════════

    @Column(name = "bank_name", length = 100)
    private String bankName;

    @Column(name = "account_holder_name", length = 100)
    private String accountHolderName;

    @Column(name = "bank_account_number", length = 50)
    private String bankAccountNumber;

    @Column(name = "ifsc_code", length = 20)
    private String ifscCode;

    @Column(name = "upi_id", length = 100)
    private String upiId;
    
    @Column(name = "farm_image_url", length = 500)
    private String farmImageUrl;

    // ══════════════════════════════════════════════════════════════
    // ACCOUNT STATUS & REASON
    // ══════════════════════════════════════════════════════════════

    public String getFarmImageUrl() {
		return farmImageUrl;
	}

	public void setFarmImageUrl(String farmImageUrl) {
		this.farmImageUrl = farmImageUrl;
	}
	@Enumerated(EnumType.STRING)
    @Column(name = "account_status", nullable = false,
            columnDefinition = "ENUM('PENDING','APPROVED','REJECTED','BLOCKED') DEFAULT 'PENDING'")
    private AccountStatus accountStatus = AccountStatus.PENDING;

    @Column(name = "status_reason", length = 500)
    private String statusReason;

    @Column(name = "status_updated_at")
    private LocalDateTime statusUpdatedAt;

    // ══════════════════════════════════════════════════════════════
    // ONLINE / OFFLINE STATUS
    // ══════════════════════════════════════════════════════════════

    @Column(name = "online_status",
            columnDefinition = "ENUM('ONLINE','OFFLINE') DEFAULT 'OFFLINE'")
    private String onlineStatus = "OFFLINE";

    // ══════════════════════════════════════════════════════════════
    // PROFILE COMPLETION
    // ══════════════════════════════════════════════════════════════

    @Column(name = "profile_completed", nullable = false,
            columnDefinition = "VARCHAR(10) DEFAULT 'false'")
    private String profileCompleted = "false";

    // ══════════════════════════════════════════════════════════════
    // KYC CONSENT
    // ══════════════════════════════════════════════════════════════

    @Column(name = "kyc_consent_given", nullable = false,
            columnDefinition = "boolean default false")
    private boolean kycConsentGiven = false;

    @Column(name = "kyc_consent_given_at")
    private LocalDateTime kycConsentGivenAt;

    // ══════════════════════════════════════════════════════════════
    // SOFT DELETE
    // ══════════════════════════════════════════════════════════════

    @Column(name = "deleted", nullable = false)
    private boolean deleted = false;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    /** Self-referencing: deleted by another User (e.g. self-delete) */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "deleted_by_id")
    @JsonIgnore
    private User deletedBy;

    /** Deleted by an Admin */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "deleted_by_admin_id")
    @JsonIgnore
    private Admin deletedByAdmin;

    // ══════════════════════════════════════════════════════════════
    // TIMESTAMPS
    // ══════════════════════════════════════════════════════════════

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ══════════════════════════════════════════════════════════════
    // CONSTRUCTORS
    // ══════════════════════════════════════════════════════════════

    public FarmerProfile() {}

    public FarmerProfile(User user) {
        this.user = user;
    }

    public FarmerProfile(User user, String name, String phone) {
        this.user = user;
        this.name = name;
        this.phone = phone;
    }

    // ══════════════════════════════════════════════════════════════
    // HELPER METHODS
    // ══════════════════════════════════════════════════════════════

    public boolean isProfileCompleted() {
        return "true".equalsIgnoreCase(profileCompleted);
    }

    public void markProfileCompleted() {
        this.profileCompleted = "true";
    }

    public void markProfileIncomplete() {
        this.profileCompleted = "false";
    }

    public void markAsDeleted(User deletedBy) {
        this.deleted = true;
        this.deletedAt = LocalDateTime.now();
        this.deletedBy = deletedBy;
    }

    public void markAsDeletedByAdmin(Admin admin) {
        this.deleted = true;
        this.deletedAt = LocalDateTime.now();
        this.deletedByAdmin = admin;
    }

    public void restore() {
        this.deleted = false;
        this.deletedAt = null;
        this.deletedBy = null;
        this.deletedByAdmin = null;
    }

    // ══════════════════════════════════════════════════════════════
    // GETTERS & SETTERS
    // ══════════════════════════════════════════════════════════════

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUuid() { return uuid; }
    public void setUuid(String uuid) { this.uuid = uuid; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public boolean isPhoneVerified() { return phoneVerified; }
    public void setPhoneVerified(boolean phoneVerified) { this.phoneVerified = phoneVerified; }

    @JsonProperty("photoUrl")
    public String getPhotoUrl() { return photoUrl; }

    @JsonProperty("photoUrl")
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }

    public String getFcmToken() { return fcmToken; }
    public void setFcmToken(String fcmToken) { this.fcmToken = fcmToken; }

    // Location
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public String getPostalCode() { return postalCode; }
    public void setPostalCode(String postalCode) { this.postalCode = postalCode; }

    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }

    public String getVillage() { return village; }
    public void setVillage(String village) { this.village = village; }

    public BigDecimal getLandAreaAcres() { return landAreaAcres; }
    public void setLandAreaAcres(BigDecimal landAreaAcres) { this.landAreaAcres = landAreaAcres; }

    // KYC Numbers
    public String getAadhaarNumber() { return aadhaarNumber; }
    public void setAadhaarNumber(String aadhaarNumber) { this.aadhaarNumber = aadhaarNumber; }

    public String getPanNumber() { return panNumber; }
    public void setPanNumber(String panNumber) { this.panNumber = panNumber; }

    public String getUdyamRegistrationNumber() { return udyamRegistrationNumber; }
    public void setUdyamRegistrationNumber(String udyamRegistrationNumber) {
        this.udyamRegistrationNumber = udyamRegistrationNumber;
    }

    public String getGstCertificateNumber() { return gstCertificateNumber; }
    public void setGstCertificateNumber(String gstCertificateNumber) {
        this.gstCertificateNumber = gstCertificateNumber;
    }

    public String getTradeLicenseNumber() { return tradeLicenseNumber; }
    public void setTradeLicenseNumber(String tradeLicenseNumber) {
        this.tradeLicenseNumber = tradeLicenseNumber;
    }

    public String getFssaiLicenseNumber() { return fssaiLicenseNumber; }
    public void setFssaiLicenseNumber(String fssaiLicenseNumber) {
        this.fssaiLicenseNumber = fssaiLicenseNumber;
    }

    public String getHealthSafetyCertificateNumber() { return healthSafetyCertificateNumber; }
    public void setHealthSafetyCertificateNumber(String healthSafetyCertificateNumber) {
        this.healthSafetyCertificateNumber = healthSafetyCertificateNumber;
    }

    // KYC Image Paths
    public String getAadhaarImagePath() { return aadhaarImagePath; }
    public void setAadhaarImagePath(String aadhaarImagePath) { this.aadhaarImagePath = aadhaarImagePath; }

    public String getPanImagePath() { return panImagePath; }
    public void setPanImagePath(String panImagePath) { this.panImagePath = panImagePath; }

    public String getUdyamRegistrationImagePath() { return udyamRegistrationImagePath; }
    public void setUdyamRegistrationImagePath(String udyamRegistrationImagePath) {
        this.udyamRegistrationImagePath = udyamRegistrationImagePath;
    }

    public String getFssaiLicensePath() { return fssaiLicensePath; }
    public void setFssaiLicensePath(String fssaiLicensePath) { this.fssaiLicensePath = fssaiLicensePath; }

    // Document Statuses
    public DocumentStatus getAadhaarStatus() { return aadhaarStatus; }
    public void setAadhaarStatus(DocumentStatus aadhaarStatus) { this.aadhaarStatus = aadhaarStatus; }

    public DocumentStatus getPanStatus() { return panStatus; }
    public void setPanStatus(DocumentStatus panStatus) { this.panStatus = panStatus; }

    public DocumentStatus getUdhyamStatus() { return udhyamStatus; }
    public void setUdhyamStatus(DocumentStatus udhyamStatus) { this.udhyamStatus = udhyamStatus; }

    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }

    // Bank Details
    public String getBankName() { return bankName; }
    public void setBankName(String bankName) { this.bankName = bankName; }

    public String getAccountHolderName() { return accountHolderName; }
    public void setAccountHolderName(String accountHolderName) {
        this.accountHolderName = accountHolderName;
    }

    public String getBankAccountNumber() { return bankAccountNumber; }
    public void setBankAccountNumber(String bankAccountNumber) {
        this.bankAccountNumber = bankAccountNumber;
    }

    public String getIfscCode() { return ifscCode; }
    public void setIfscCode(String ifscCode) { this.ifscCode = ifscCode; }

    public String getUpiId() { return upiId; }
    public void setUpiId(String upiId) { this.upiId = upiId; }

    // Account Status
    public AccountStatus getAccountStatus() { return accountStatus; }
    public void setAccountStatus(AccountStatus accountStatus) { this.accountStatus = accountStatus; }

    public String getStatusReason() { return statusReason; }
    public void setStatusReason(String statusReason) { this.statusReason = statusReason; }

    public LocalDateTime getStatusUpdatedAt() { return statusUpdatedAt; }
    public void setStatusUpdatedAt(LocalDateTime statusUpdatedAt) {
        this.statusUpdatedAt = statusUpdatedAt;
    }

    // Online Status
    public String getOnlineStatus() { return onlineStatus; }
    public void setOnlineStatus(String onlineStatus) { this.onlineStatus = onlineStatus; }

    // Profile Completion
    public String getProfileCompleted() { return profileCompleted; }
    public void setProfileCompleted(String profileCompleted) { this.profileCompleted = profileCompleted; }

    // KYC Consent
    public boolean isKycConsentGiven() { return kycConsentGiven; }
    public void setKycConsentGiven(boolean kycConsentGiven) { this.kycConsentGiven = kycConsentGiven; }

    public LocalDateTime getKycConsentGivenAt() { return kycConsentGivenAt; }
    public void setKycConsentGivenAt(LocalDateTime kycConsentGivenAt) {
        this.kycConsentGivenAt = kycConsentGivenAt;
    }

    // Soft Delete
    public boolean isDeleted() { return deleted; }
    public void setDeleted(boolean deleted) { this.deleted = deleted; }

    public LocalDateTime getDeletedAt() { return deletedAt; }
    public void setDeletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; }

    public User getDeletedBy() { return deletedBy; }
    public void setDeletedBy(User deletedBy) { this.deletedBy = deletedBy; }

    public Admin getDeletedByAdmin() { return deletedByAdmin; }
    public void setDeletedByAdmin(Admin deletedByAdmin) { this.deletedByAdmin = deletedByAdmin; }

    // Timestamps
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}