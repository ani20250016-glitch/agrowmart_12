package com.agrowmart.service.customer;

import com.agrowmart.dto.auth.customer.AddressRequest;
import com.agrowmart.dto.auth.customer.AddressResponse;
import com.agrowmart.entity.customer.Customer;
import com.agrowmart.entity.customer.CustomerAddress;
import com.agrowmart.entity.customer.CustomerAddress.AddressType;
import com.agrowmart.exception.AuthExceptions.BusinessValidationException;
import com.agrowmart.exception.ResourceNotFoundException;
import com.agrowmart.repository.customer.CustomerAddressRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CustomerAddressService {

    private final CustomerAddressRepository addressRepository;

    public CustomerAddressService(CustomerAddressRepository addressRepository) {
        this.addressRepository = addressRepository;
    }

    // ✅ ADD ADDRESS
    @Transactional
    public CustomerAddress addAddress(Customer customer, AddressRequest req) {

        if (req == null) {
            throw new BusinessValidationException("Address request cannot be null");
        }

        if (Boolean.TRUE.equals(req.isDefault())) {
            addressRepository.findByCustomer(customer)
                    .forEach(a -> {
                        a.setDefaultAddress(false);
                        addressRepository.save(a);
                    });
        }

        CustomerAddress address = new CustomerAddress();

        address.setCustomer(customer);
        address.setAddressLine(req.addressLine());
        address.setAreaDetails(req.areaDetails());
        address.setLandmark(req.landmark());
        address.setPincode(req.pincode());
        address.setTownCity(req.townCity());
        address.setState(req.state());
        address.setLatitude(req.latitude());
        address.setLongitude(req.longitude());

        address.setAddressType(parseAddressType(req.addressType()));
        address.setDefaultAddress(Boolean.TRUE.equals(req.isDefault()));

        // 🔥 OTHER type extra fields
        if (AddressType.OTHER.equals(address.getAddressType())) {
            address.setFullName(req.fullName());
            address.setPhoneNumber(req.phoneNumber());
            address.setEmail(req.email());
        }

        return addressRepository.save(address);
    }

    // ✅ GET ALL
    public List<AddressResponse> getAllAddresses(Customer customer) {
        return addressRepository.findByCustomer(customer)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ✅ UPDATE ADDRESS
    @Transactional
    public CustomerAddress updateAddress(Customer customer, Long addressId, AddressRequest req) {

        CustomerAddress address = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));

        if (!address.getCustomer().getId().equals(customer.getId())) {
            throw new BusinessValidationException("Unauthorized");
        }

        if (Boolean.TRUE.equals(req.isDefault())) {
            addressRepository.findByCustomer(customer)
                    .forEach(a -> {
                        a.setDefaultAddress(false);
                        addressRepository.save(a);
                    });
        }

        Optional.ofNullable(req.addressLine()).ifPresent(address::setAddressLine);
        Optional.ofNullable(req.areaDetails()).ifPresent(address::setAreaDetails);
        Optional.ofNullable(req.landmark()).ifPresent(address::setLandmark);
        Optional.ofNullable(req.pincode()).ifPresent(address::setPincode);
        Optional.ofNullable(req.townCity()).ifPresent(address::setTownCity);
        Optional.ofNullable(req.state()).ifPresent(address::setState);

        if (req.addressType() != null) {

            AddressType type = parseAddressType(req.addressType());
            address.setAddressType(type);

            if (AddressType.OTHER.equals(type)) {
                address.setFullName(req.fullName());
                address.setPhoneNumber(req.phoneNumber());
                address.setEmail(req.email());
            }
        }

        address.setDefaultAddress(Boolean.TRUE.equals(req.isDefault()));

        return addressRepository.save(address);
    }

    // ✅ DELETE ADDRESS
    @Transactional
    public void deleteAddress(Customer customer, Long addressId) {

        CustomerAddress address = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));

        if (!address.getCustomer().getId().equals(customer.getId())) {
            throw new BusinessValidationException("Unauthorized");
        }

        addressRepository.delete(address);
    }

    // ✅ SET DEFAULT
    @Transactional
    public void setDefaultAddress(Customer customer, Long addressId) {

        CustomerAddress newDefault = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));

        addressRepository.findByCustomer(customer)
                .forEach(a -> {
                    a.setDefaultAddress(false);
                    addressRepository.save(a);
                });

        newDefault.setDefaultAddress(true);
        addressRepository.save(newDefault);
    }

    // ───────── Helper Methods ─────────

    private AddressType parseAddressType(String typeStr) {

        if (typeStr == null || typeStr.isBlank()) {
            return AddressType.HOME;
        }

        try {
            return AddressType.valueOf(typeStr.toUpperCase());
        } catch (Exception e) {
            throw new BusinessValidationException(
                    "Invalid address type. Allowed: HOME, WORK, OTHER");
        }
    }

    private AddressResponse mapToResponse(CustomerAddress addr) {

        return new AddressResponse(
                addr.getId(),
                addr.getAddressLine(),
                addr.getAreaDetails(),
                addr.getLandmark(),
                addr.getPincode(),
                addr.getTownCity(),
                addr.getState(),
                addr.getLatitude(),
                addr.getLongitude(),
                addr.getAddressType().name(),
                addr.isDefaultAddress(),

                addr.getFullName(),
                addr.getPhoneNumber(),
                addr.getEmail()
        );
    }
    
    
}