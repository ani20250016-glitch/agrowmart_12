package com.agrowmart.controller;


import com.agrowmart.dto.auth.shop.ShopRequest;
import com.agrowmart.dto.auth.shop.ShopResponse;
import com.agrowmart.dto.auth.shop.ShopSearchDTO;
import com.agrowmart.dto.auth.shop.ShopSummaryDTO;
import com.agrowmart.entity.Shop;
import com.agrowmart.entity.User;
import com.agrowmart.service.ShopService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/shops")
public class ShopController {

 private final ShopService shopService;
 
 // ✅ THIS is REQUIRED
 public ShopController(ShopService shopService) {
     this.shopService = shopService;
 }


 @PostMapping(consumes = "multipart/form-data")
 public ResponseEntity<?> createShop(

         @RequestParam String shopName,
         @RequestParam String shopType,
         @RequestParam String shopAddress,
         @RequestParam String workingHoursJson ,
         @RequestParam(required = false) String shopDescription,
         @RequestParam String shopLicense,

         @RequestParam(required = false) MultipartFile shopPhoto,
         @RequestParam(required = false) MultipartFile shopCoverPhoto,
         @RequestParam(required = false) MultipartFile shopLicensePhoto,

         @RequestParam(required = false) String opensAt,
         @RequestParam(required = false) String closesAt,

         @AuthenticationPrincipal User user
 ) throws IOException {
 	
 	

     LocalTime openTime = opensAt != null ? LocalTime.parse(opensAt) : null;
     LocalTime closeTime = closesAt != null ? LocalTime.parse(closesAt) : null;

     ShopRequest req = new ShopRequest(
             shopName,
             shopType,
             shopAddress,
             workingHoursJson,
             shopDescription != null ? shopDescription : "",
             shopLicense,
             openTime,
             closeTime,
             shopPhoto,
             shopCoverPhoto,
             shopLicensePhoto
     );

     return ResponseEntity.ok(Map.of(
             "success", true,
             "message", "Shop created! Waiting for approval",
             "shop", shopService.toResponse(shopService.createShop(req, user))
     ));
 }

 @PutMapping(value = "/my", consumes = "multipart/form-data")
 public ResponseEntity<?> updateMyShop(

         @RequestParam String shopName,
         @RequestParam String shopType,
         @RequestParam String shopAddress,
         @RequestParam String workingHoursJson,
         @RequestParam(required = false) String shopDescription,
         @RequestParam String shopLicense,

         @RequestParam(required = false) MultipartFile shopPhoto,
         @RequestParam(required = false) MultipartFile shopCoverPhoto,
         @RequestParam(required = false) MultipartFile shopLicensePhoto,

         @RequestParam(required = false) String opensAt,
         @RequestParam(required = false) String closesAt,

         @AuthenticationPrincipal User user
 ) throws IOException {

     LocalTime openTime = opensAt != null ? LocalTime.parse(opensAt) : null;
     LocalTime closeTime = closesAt != null ? LocalTime.parse(closesAt) : null;

     ShopRequest req = new ShopRequest(
             shopName,
             shopType,
             shopAddress,
             workingHoursJson,
             shopDescription != null ? shopDescription : "",
             shopLicense,
             openTime,
             closeTime,
             shopPhoto,
             shopCoverPhoto,
             shopLicensePhoto
     );

     return ResponseEntity.ok(Map.of(
             "success", true,
             "message", "Shop updated successfully!",
             "shop", shopService.toResponse(shopService.updateMyShop(req, user))
     ));
 }

 @GetMapping("/my")
 public ResponseEntity<?> getMyShop(@AuthenticationPrincipal User user) {
     return ResponseEntity.ok(Map.of(
             "success", true,
             "shop", shopService.getMyShop(user)
     ));
 }

 @GetMapping
 public ResponseEntity<List<ShopResponse>> getAllShops() {
     return ResponseEntity.ok(shopService.getAllShops());
 }
 
 @DeleteMapping("/my")
 public ResponseEntity<?> deleteMyShop(@AuthenticationPrincipal User user) {

     shopService.deleteMyShop(user);

     return ResponseEntity.ok(Map.of(
             "success", true,
             "message", "Shop deleted successfully"
     ));
 }

 
// @PostMapping("/search")
// public Page<ShopSummaryDTO> search(@RequestBody ShopSearchDTO filter) {
//     return shopService.searchShops(filter);
// }
 
 @GetMapping("/search")
 public ResponseEntity<Page<ShopSummaryDTO>> searchShops(
         @RequestParam(required = false) String keyword,
         @RequestParam(required = false) String city,
         @RequestParam(required = false) String pincode,
         @RequestParam(defaultValue = "0") int page,
         @RequestParam(defaultValue = "20") int size) {

     Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

     Page<Shop> shopsPage = shopService.searchShops(keyword, city, pincode, pageable);

     // Direct mapping - most common & clean pattern
     Page<ShopSummaryDTO> response = shopsPage.map(shopService::toSummary);

     return ResponseEntity.ok(response);
 }
}