package com.agrowmart.dto.auth.customer;

public record AddressResponse(

        Long id,
        String addressLine,
        String areaDetails,
        String landmark,
        String pincode,
        String townCity,
        String state,
        Double latitude,
        Double longitude,
        String addressType,
        Boolean isDefault,

        String fullName,
        String phoneNumber,
        String email
) {}