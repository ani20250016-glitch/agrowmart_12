package com.agrowmart.dto.auth.shop;
import org.springframework.data.jpa.domain.Specification;

import com.agrowmart.entity.Shop;

public class ShopSpecification {

    public static Specification<Shop> isApprovedAndActive() {
        return (root, query, cb) -> 
            cb.and(
                cb.isTrue(root.get("isApproved")),
                cb.isTrue(root.get("isActive"))
            );
    }

    public static Specification<Shop> searchByKeyword(String keyword) {
        return (root, query, cb) -> {
            String pattern = "%" + keyword.toLowerCase() + "%";
            return cb.or(
                cb.like(cb.lower(root.get("shopName")), pattern),
                cb.like(cb.lower(root.get("shopAddress")), pattern),
                cb.like(cb.lower(root.get("shopDescription")), pattern)
            );
        };
    }

    public static Specification<Shop> hasCity(String city) {
        return (root, query, cb) -> 
            cb.like(cb.lower(root.get("shopAddress")), "%" + city.toLowerCase() + "%");
    }

    public static Specification<Shop> hasPincode(String pincode) {
        return (root, query, cb) -> 
            cb.like(cb.lower(root.get("shopAddress")), "%" + pincode + "%");
    }
}