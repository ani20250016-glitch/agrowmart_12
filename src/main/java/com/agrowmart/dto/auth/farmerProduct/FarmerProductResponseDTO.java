package com.agrowmart.dto.auth.farmerProduct;


import com.agrowmart.entity.ApprovalStatus;
import com.agrowmart.entity.FarmerProduct.ProductStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class FarmerProductResponseDTO {

    private Long id;
    private Long farmerId;
    private String productName;
    private String description;
    private String categoryName;
    private String unit;
    private Double stockQuantity;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private String imageUrl;
    private ProductStatus status;
    private ApprovalStatus approvalStatus;
    private Long serialNo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // This is the constructor you need - exact match for toResponseDto
    public FarmerProductResponseDTO(
            Long id,
            Long farmerId,
            String productName,
            String description,
            String categoryName,
            String unit,
            Double stockQuantity,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            String imageUrl,
            ProductStatus status,
            ApprovalStatus approvalStatus,
            Long serialNo,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {
        this.id = id;
        this.farmerId = farmerId;
        this.productName = productName;
        this.description = description;
        this.categoryName = categoryName;
        this.unit = unit;
        this.stockQuantity = stockQuantity;
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
        this.imageUrl = imageUrl;
        this.status = status;
        this.approvalStatus = approvalStatus;
        this.serialNo = serialNo;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getFarmerId() {
		return farmerId;
	}

	public void setFarmerId(Long farmerId) {
		this.farmerId = farmerId;
	}

	public String getProductName() {
		return productName;
	}

	public void setProductName(String productName) {
		this.productName = productName;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getCategoryName() {
		return categoryName;
	}

	public void setCategoryName(String categoryName) {
		this.categoryName = categoryName;
	}

	public String getUnit() {
		return unit;
	}

	public void setUnit(String unit) {
		this.unit = unit;
	}

	public Double getStockQuantity() {
		return stockQuantity;
	}

	public void setStockQuantity(Double stockQuantity) {
		this.stockQuantity = stockQuantity;
	}

	public BigDecimal getMinPrice() {
		return minPrice;
	}

	public void setMinPrice(BigDecimal minPrice) {
		this.minPrice = minPrice;
	}

	public BigDecimal getMaxPrice() {
		return maxPrice;
	}

	public void setMaxPrice(BigDecimal maxPrice) {
		this.maxPrice = maxPrice;
	}

	public String getImageUrl() {
		return imageUrl;
	}

	public void setImageUrl(String imageUrl) {
		this.imageUrl = imageUrl;
	}

	public ProductStatus getStatus() {
		return status;
	}

	public void setStatus(ProductStatus status) {
		this.status = status;
	}

	public ApprovalStatus getApprovalStatus() {
		return approvalStatus;
	}

	public void setApprovalStatus(ApprovalStatus approvalStatus) {
		this.approvalStatus = approvalStatus;
	}

	public Long getSerialNo() {
		return serialNo;
	}

	public void setSerialNo(Long serialNo) {
		this.serialNo = serialNo;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(LocalDateTime updatedAt) {
		this.updatedAt = updatedAt;
	}

   
}