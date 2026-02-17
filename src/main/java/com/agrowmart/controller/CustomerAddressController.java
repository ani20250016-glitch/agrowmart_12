package com.agrowmart.controller;

import com.agrowmart.dto.auth.customer.AddressRequest;
import com.agrowmart.dto.auth.customer.AddressResponse;
import com.agrowmart.entity.customer.Customer;
import com.agrowmart.entity.customer.CustomerAddress;
import com.agrowmart.service.customer.CustomerAddressService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customer/addresses")
public class CustomerAddressController {

    private final CustomerAddressService addressService;

    public CustomerAddressController(CustomerAddressService addressService) {
        this.addressService = addressService;
    }

    // =====================================================
    // ADD ADDRESS
    // =====================================================
    @PostMapping
    public ResponseEntity<AddressResponse> add(
            @Valid @RequestBody AddressRequest req,
            @AuthenticationPrincipal Customer customer) {

        CustomerAddress saved = addressService.addAddress(customer, req);
        return ResponseEntity.ok(mapToResponse(saved));
    }

    // =====================================================
    // GET ALL ADDRESSES
    // =====================================================
    @GetMapping
    public ResponseEntity<List<AddressResponse>> list(
            @AuthenticationPrincipal Customer customer) {

        return ResponseEntity.ok(addressService.getAllAddresses(customer));
    }

    // =====================================================
    // UPDATE ADDRESS
    // =====================================================
    @PutMapping("/{id}")
    public ResponseEntity<AddressResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody AddressRequest req,
            @AuthenticationPrincipal Customer customer) {

        CustomerAddress updated = addressService.updateAddress(customer, id, req);
        return ResponseEntity.ok(mapToResponse(updated));
    }

    // =====================================================
    // DELETE ADDRESS
    // =====================================================
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id,
            @AuthenticationPrincipal Customer customer) {

        addressService.deleteAddress(customer, id);
        return ResponseEntity.ok().build();
    }

    // =====================================================
    // SET DEFAULT ADDRESS
    // =====================================================
    @PostMapping("/{id}/default")
    public ResponseEntity<List<AddressResponse>> setDefault(
            @PathVariable Long id,
            @AuthenticationPrincipal Customer customer) {

        addressService.setDefaultAddress(customer, id);
        return ResponseEntity.ok(addressService.getAllAddresses(customer));
    }
    
    

    // =====================================================
    // MAPPER
    // =====================================================
    private AddressResponse mapToResponse(CustomerAddress addr) {

        return new AddressResponse(
                addr.getId(),

                // 🔥 MERGED FIELDS
                addr.getAddressLine(),
                addr.getAreaDetails(),

                // 🔥 SEPARATE FIELDS
                addr.getLandmark(),
                addr.getPincode(),
                addr.getTownCity(),
                addr.getState(),
                addr.getLatitude(),
                addr.getLongitude(),
                addr.getAddressType() != null ? addr.getAddressType().name() : null,
                addr.isDefaultAddress(),

                // 🔥 OTHER TYPE CONTACT
                addr.getFullName(),
                addr.getPhoneNumber(),
                addr.getEmail()
        );
    }
}