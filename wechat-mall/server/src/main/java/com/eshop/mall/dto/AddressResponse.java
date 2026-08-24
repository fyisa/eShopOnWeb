package com.eshop.mall.dto;

import com.eshop.mall.domain.Address;

public record AddressResponse(
        Long id,
        String receiver,
        String phone,
        String province,
        String city,
        String district,
        String detail,
        boolean defaultAddress,
        String fullAddress
) {
    public static AddressResponse from(Address address) {
        return new AddressResponse(
                address.getId(),
                address.getReceiver(),
                address.getPhone(),
                address.getProvince(),
                address.getCity(),
                address.getDistrict(),
                address.getDetail(),
                address.isDefaultAddress(),
                address.fullAddress());
    }
}
