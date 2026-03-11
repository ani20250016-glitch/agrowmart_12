package com.agrowmart.dto.auth.farmerProduct;

import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;

public class FarmerProductUpdateDTO {

    private String productName;
    private String description;
    private String categoryName;
    private String unit;
    private Double stockQuantity;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private MultipartFile image;
    private Boolean removeImage = false;

    // Getters & Setters
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public Double getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(Double stockQuantity) { this.stockQuantity = stockQuantity; }

    public BigDecimal getMinPrice() { return minPrice; }
    public void setMinPrice(BigDecimal minPrice) { this.minPrice = minPrice; }

    public BigDecimal getMaxPrice() { return maxPrice; }
    public void setMaxPrice(BigDecimal maxPrice) { this.maxPrice = maxPrice; }

    public MultipartFile getImage() { return image; }
    public void setImage(MultipartFile image) { this.image = image; }

    public Boolean getRemoveImage() { return removeImage; }
    public void setRemoveImage(Boolean removeImage) { this.removeImage = removeImage; }
}