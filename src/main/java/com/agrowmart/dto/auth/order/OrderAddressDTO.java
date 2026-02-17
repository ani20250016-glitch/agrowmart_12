package com.agrowmart.dto.auth.order;

public record OrderAddressDTO(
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
	    boolean isDefault
	) {}