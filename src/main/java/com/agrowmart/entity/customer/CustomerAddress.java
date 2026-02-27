package com.agrowmart.entity.customer;

import jakarta.persistence.*;

@Entity
@Table(name = "customer_address",
    indexes = {
        @Index(name = "idx_address_customer_id", columnList = "customer_id"),
        @Index(name = "idx_address_pincode", columnList = "pincode"),
        @Index(name = "idx_address_default", columnList = "defaultAddress")
    }
)
public class CustomerAddress {

    public enum AddressType {
        HOME, WORK, OTHER
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "customer_id")
    private Customer customer;

    // 🔥 Merged Fields
    private String addressLine;   // Flat | House | Building

    private String areaDetails;   // Area | Sector | Locality

    private String landmark;
    private String pincode;
    private String townCity;
    private String state;

    private Double latitude;
    private Double longitude;

    @Enumerated(EnumType.STRING)
    private AddressType addressType;

    private boolean defaultAddress;

    // 🔥 ONLY for OTHER
    private String fullName;
    private String phoneNumber;
    private String email;
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public Customer getCustomer() {
		return customer;
	}
	public void setCustomer(Customer customer) {
		this.customer = customer;
	}
	public String getAddressLine() {
		return addressLine;
	}
	public void setAddressLine(String addressLine) {
		this.addressLine = addressLine;
	}
	public String getAreaDetails() {
		return areaDetails;
	}
	public void setAreaDetails(String areaDetails) {
		this.areaDetails = areaDetails;
	}
	public String getLandmark() {
		return landmark;
	}
	public void setLandmark(String landmark) {
		this.landmark = landmark;
	}
	public String getPincode() {
		return pincode;
	}
	public void setPincode(String pincode) {
		this.pincode = pincode;
	}
	public String getTownCity() {
		return townCity;
	}
	public void setTownCity(String townCity) {
		this.townCity = townCity;
	}
	public String getState() {
		return state;
	}
	public void setState(String state) {
		this.state = state;
	}
	public Double getLatitude() {
		return latitude;
	}
	public void setLatitude(Double latitude) {
		this.latitude = latitude;
	}
	public Double getLongitude() {
		return longitude;
	}
	public void setLongitude(Double longitude) {
		this.longitude = longitude;
	}
	public AddressType getAddressType() {
		return addressType;
	}
	public void setAddressType(AddressType addressType) {
		this.addressType = addressType;
	}
	public boolean isDefaultAddress() {
		return defaultAddress;
	}
	public void setDefaultAddress(boolean defaultAddress) {
		this.defaultAddress = defaultAddress;
	}
	public String getFullName() {
		return fullName;
	}
	public void setFullName(String fullName) {
		this.fullName = fullName;
	}
	public String getPhoneNumber() {
		return phoneNumber;
	}
	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}

    // Getters & Setters
    
    
    // (Generate using Lombok or IDE)
}