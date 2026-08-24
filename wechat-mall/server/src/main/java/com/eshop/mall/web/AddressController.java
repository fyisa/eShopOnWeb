package com.eshop.mall.web;

import com.eshop.mall.dto.AddressResponse;
import com.eshop.mall.dto.ApiResponse;
import com.eshop.mall.repo.AddressRepository;
import com.eshop.mall.service.AuthService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/addresses")
public class AddressController {

    private final AddressRepository addressRepository;
    private final AuthService authService;

    public AddressController(AddressRepository addressRepository, AuthService authService) {
        this.addressRepository = addressRepository;
        this.authService = authService;
    }

    @GetMapping
    public ApiResponse<List<AddressResponse>> list() {
        return ApiResponse.ok(addressRepository.findByUserOrderByDefaultAddressDescIdDesc(authService.currentUser())
                .stream()
                .map(AddressResponse::from)
                .toList());
    }
}
