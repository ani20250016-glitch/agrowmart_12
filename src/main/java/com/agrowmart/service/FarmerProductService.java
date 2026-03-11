package com.agrowmart.service;

import com.agrowmart.dto.auth.farmerProduct.*;
import com.agrowmart.entity.ApprovalStatus;
import com.agrowmart.entity.FarmerProduct;
import com.agrowmart.entity.User;

import com.agrowmart.exception.AuthExceptions.BusinessValidationException;
import com.agrowmart.exception.ResourceNotFoundException;
import com.agrowmart.repository.FarmerProductRepository;
import com.agrowmart.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class FarmerProductService {

    private final FarmerProductRepository productRepository;
    private final UserRepository userRepository;
    private final CloudinaryService cloudinaryService;

    public FarmerProductService(FarmerProductRepository productRepository,
                                UserRepository userRepository,
                                CloudinaryService cloudinaryService) {
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.cloudinaryService = cloudinaryService;
    }

    private void validateFarmerCanManage(Long farmerId) {
        User farmer = userRepository.findById(farmerId)
                .orElseThrow(() -> new ResourceNotFoundException("Farmer not found"));

        if (!"ONLINE".equalsIgnoreCase(farmer.getOnlineStatus())) {
            throw new BusinessValidationException("You must be ONLINE to manage products.");
        }

        if (!"YES".equalsIgnoreCase(farmer.getProfileCompleted())) {
            throw new BusinessValidationException("Profile must be completed to manage products.");
        }

        if (farmer.getAccountStatus() != com.agrowmart.admin_seller_management.enums.AccountStatus.APPROVED) {
            throw new BusinessValidationException("Account must be approved by admin to manage products.");
        }
    }

    @Transactional
    public FarmerProductResponseDTO create(FarmerProductCreateDTO dto, Long farmerId) {
        validateFarmerCanManage(farmerId);

        FarmerProduct product = new FarmerProduct();
        product.setFarmerId(farmerId);
        product.setProductName(dto.getProductName());
        product.setDescription(dto.getDescription());
        product.setCategoryName(dto.getCategoryName());
        product.setUnit(dto.getUnit());
        product.setStockQuantity(dto.getStockQuantity());
        product.setInStock(dto.getStockQuantity() > 0);
        product.setMinPrice(dto.getMinPrice());
        product.setMaxPrice(dto.getMaxPrice());
        product.setStatus(dto.getStockQuantity() > 0 ? FarmerProduct.ProductStatus.AVAILABLE : FarmerProduct.ProductStatus.OUT_OF_STOCK);

        if (dto.getImage() != null && !dto.getImage().isEmpty()) {
            String url = cloudinaryService.upload(dto.getImage());
            product.setImageUrl(url);
        }

        Long maxSerial = productRepository.findMaxSerialNoByFarmerId(farmerId);
        product.setSerialNo(maxSerial == null ? 1L : maxSerial + 1);

        product = productRepository.save(product);
        return toResponseDto(product);
    }

    @Transactional
    public FarmerProductResponseDTO update(Long id, FarmerProductUpdateDTO dto, Long farmerId) {
        validateFarmerCanManage(farmerId);

        FarmerProduct product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        if (!product.getFarmerId().equals(farmerId)) {
            throw new BusinessValidationException("You can only update your own products");
        }

        if (dto.getProductName() != null) product.setProductName(dto.getProductName());
        if (dto.getDescription() != null) product.setDescription(dto.getDescription());
        if (dto.getCategoryName() != null) product.setCategoryName(dto.getCategoryName());
        if (dto.getUnit() != null) product.setUnit(dto.getUnit());
        if (dto.getStockQuantity() != null) {
            product.setStockQuantity(dto.getStockQuantity());
            product.setInStock(dto.getStockQuantity() > 0);
            product.setStatus(dto.getStockQuantity() > 0 ? FarmerProduct.ProductStatus.AVAILABLE : FarmerProduct.ProductStatus.OUT_OF_STOCK);
        }
        if (dto.getMinPrice() != null) product.setMinPrice(dto.getMinPrice());
        if (dto.getMaxPrice() != null) product.setMaxPrice(dto.getMaxPrice());

        if (dto.getImage() != null && !dto.getImage().isEmpty()) {
            if (product.getImageUrl() != null) {
                cloudinaryService.delete(product.getImageUrl());
            }
            String url = cloudinaryService.upload(dto.getImage());
            product.setImageUrl(url);
        } else if (Boolean.TRUE.equals(dto.getRemoveImage()) && product.getImageUrl() != null) {
            cloudinaryService.delete(product.getImageUrl());
            product.setImageUrl(null);
        }

        product = productRepository.save(product);
        return toResponseDto(product);
    }

    @Transactional
    public void delete(Long id, Long farmerId) {
        validateFarmerCanManage(farmerId);

        FarmerProduct product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        if (!product.getFarmerId().equals(farmerId)) {
            throw new BusinessValidationException("You can only delete your own products");
        }

        if (product.getApprovalStatus() == ApprovalStatus.APPROVED) {
            throw new BusinessValidationException("Approved products cannot be deleted by farmer");
        }

        if (product.getImageUrl() != null) {
            cloudinaryService.delete(product.getImageUrl());
        }

        productRepository.delete(product);
    }

    public FarmerVendorProductPaginatedResponse getMyProducts(Long farmerId, int page, int size, String status) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("serialNo").ascending());

        Page<FarmerProduct> productPage = productRepository.findByFarmerId(farmerId, pageable);

        List<FarmerProductResponseDTO> dtos = productPage.getContent().stream()
                .map(this::toResponseDto)
                .collect(Collectors.toList());

        return new FarmerVendorProductPaginatedResponse(
                dtos,
                productPage.getNumber(),
                productPage.getTotalPages(),
                productPage.getTotalElements(),
                productPage.getSize()
        );
    }

    private FarmerProductResponseDTO toResponseDto(FarmerProduct p) {
        return new FarmerProductResponseDTO(
                p.getId(),
                p.getFarmerId(),
                p.getProductName(),
                p.getDescription(),
                p.getCategoryName(),
                p.getUnit(),
                p.getStockQuantity(),
                p.getMinPrice(),
                p.getMaxPrice(),
                p.getImageUrl(),
                p.getStatus(),
                p.getApprovalStatus(),
                p.getSerialNo(),
                p.getCreatedAt(),
                p.getUpdatedAt()
                // You can add inStock as extra field in DTO if needed
        );
    
    }
}