package com.agrowmart.service;

import com.agrowmart.dto.auth.category.CategoryCreateDTO;
import com.agrowmart.dto.auth.category.CategoryResponseDTO;
import com.agrowmart.entity.Category;
import com.agrowmart.entity.User;
import com.agrowmart.exception.AuthExceptions.BusinessValidationException;
import com.agrowmart.exception.ForbiddenException;
import com.agrowmart.exception.ResourceNotFoundException;
import com.agrowmart.repository.CategoryRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepo;

    public CategoryService(CategoryRepository categoryRepo) {
        this.categoryRepo = categoryRepo;
    }

    // Helper to determine the required root slug based on role
    private String determineRequiredRootSlug(String role) {
        return switch (role) {
            case "VEGETABLE"   -> "vegetable-root";
            case "SEAFOODMEAT" -> "seafoodmeat-root";
            case "DAIRY"       -> "dairy-root";
            default            -> null; // For WOMEN, FARMER, etc.
        };
    }



    
    
 // CREATE Category
    // ──────────────────────────────────────────────
    public CategoryResponseDTO create(CategoryCreateDTO dto, User currentUser) {
        if (currentUser == null) {
            throw new ForbiddenException("You must be logged in to create a category");
        }

        String role = currentUser.getRole().getName();
        String requiredRootSlug = determineRequiredRootSlug(role);

        Long parentIdToUse = dto.parentId();

        // Auto-assign root parent for restricted vendors if not provided
        if (requiredRootSlug != null && parentIdToUse == null) {
            Category root = categoryRepo.findBySlug(requiredRootSlug)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "System root category '" + requiredRootSlug + "' not found. Contact admin."
                    ));
            parentIdToUse = root.getId();
        }

        // Parent is mandatory now
        if (parentIdToUse == null) {
            throw new BusinessValidationException("Parent category is required. Root categories cannot be created.");
        }

        Category parent = categoryRepo.findById(parentIdToUse)
                .orElseThrow(() -> new ResourceNotFoundException("Parent category not found"));

        // Restricted vendors: enforce hierarchy
        if (requiredRootSlug != null && !isUnderRoot(parent, requiredRootSlug)) {
            throw new ForbiddenException(
                    "You can only create categories under your allowed section ('" + requiredRootSlug + "')."
            );
        }

        // Create & save
        Category category = new Category();
        category.setName(dto.name());
        category.setSlug(dto.slug());
        category.setParent(parent);

        category = categoryRepo.save(category);
        return toDto(category);
    }
    
    public List<CategoryResponseDTO> listAll() {
        return categoryRepo.findAll().stream()
            .map(this::toDto)
            .toList();
    }

 // ──────────────────────────────────────────────
    // GET Single Category
    // ──────────────────────────────────────────────
    public CategoryResponseDTO getById(Long id) {
        Category cat = categoryRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        return toDto(cat);
    }
    


 // UPDATE Category
    // ──────────────────────────────────────────────
    public CategoryResponseDTO update(Long id, CategoryCreateDTO dto, User user) {
        if (user == null) {
            throw new ForbiddenException("You must be logged in to update categories");
        }

        Category cat = categoryRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        String allowedRoot = determineRequiredRootSlug(user.getRole().getName());

        // Restricted vendors can only update in their section
        if (allowedRoot != null && !isUnderRoot(cat, allowedRoot)) {
            throw new ForbiddenException("You can only update categories in your section");
        }

        // Update name & slug if provided
        if (dto.name() != null && !dto.name().trim().isEmpty()) {
            cat.setName(dto.name().trim());
        }
        if (dto.slug() != null && !dto.slug().trim().isEmpty()) {
            cat.setSlug(dto.slug().trim());
        }

        // Parent change (optional)
        if (dto.parentId() != null) {
            Category newParent = categoryRepo.findById(dto.parentId())
                    .orElseThrow(() -> new ResourceNotFoundException("New parent category not found"));

            if (allowedRoot != null && !isUnderRoot(newParent, allowedRoot)) {
                throw new ForbiddenException("Cannot move category outside your designated section.");
            }

            cat.setParent(newParent);
        } else if (dto.parentId() == null && cat.getParent() != null) {
            // Trying to detach → make root
            if (allowedRoot != null) {
                throw new ForbiddenException("Restricted vendors cannot detach subcategories to make them root-level.");
            }
            cat.setParent(null);
        }

        cat = categoryRepo.save(cat);
        return toDto(cat);
    }
    
    

 // ──────────────────────────────────────────────
    // DELETE Category
    // ──────────────────────────────────────────────
    public void delete(Long id, User user) {
        if (user == null) {
            throw new ForbiddenException("You must be logged in to delete categories");
        }

        Category cat = categoryRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        String allowedRoot = determineRequiredRootSlug(user.getRole().getName());

        if (allowedRoot != null && !isUnderRoot(cat, allowedRoot)) {
            throw new ForbiddenException("You can only delete categories in your section");
        }

        categoryRepo.delete(cat);
    }
    
    
    
    // Helper: Check if category is under a root
    private boolean isUnderRoot(Category category, String rootSlug) {
        Category current = category;
        while (current != null) {
            if (rootSlug.equals(current.getSlug())) {
                return true;
            }
            current = current.getParent();
        }
        return false;
    }

    private CategoryResponseDTO toDto(Category c) {
        Long parentId = c.getParent() != null ? c.getParent().getId() : null;
        return new CategoryResponseDTO(c.getId(), c.getName(), c.getSlug(), parentId);
    }
    
    

 // ──────────────────────────────────────────────
    // GET Allowed Categories for Current Vendor
    // ──────────────────────────────────────────────
    public List<CategoryResponseDTO> getAllowedCategoriesForVendor(User currentUser) {
        if (currentUser == null) {
            throw new ForbiddenException("You must be logged in to view allowed categories");
        }

        String role = currentUser.getRole().getName();
        String requiredRootSlug = determineRequiredRootSlug(role);

        // Unrestricted roles see everything
        if (requiredRootSlug == null) {
            return listAll();
        }

        // Restricted vendors → only under their root
        Category root = categoryRepo.findBySlug(requiredRootSlug)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Your section root category not found. Contact support."
                ));

        List<Category> allowed = new ArrayList<>();
        collectSubcategories(root, allowed);

        return allowed.stream().map(this::toDto).toList();
    }
    

    private void collectSubcategories(Category category, List<Category> result) {
        result.add(category); // Include the root itself
        for (Category child : category.getChildren()) {
            collectSubcategories(child, result);
        }
    }
}

