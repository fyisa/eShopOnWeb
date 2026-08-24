package com.eshop.mall.web;

import com.eshop.mall.dto.AddCartRequest;
import com.eshop.mall.dto.ApiResponse;
import com.eshop.mall.dto.CartResponse;
import com.eshop.mall.dto.UpdateCartRequest;
import com.eshop.mall.service.AuthService;
import com.eshop.mall.service.CartService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;
    private final AuthService authService;

    public CartController(CartService cartService, AuthService authService) {
        this.cartService = cartService;
        this.authService = authService;
    }

    @GetMapping
    public ApiResponse<CartResponse> get() {
        return ApiResponse.ok(cartService.getCart(authService.currentUser()));
    }

    @PostMapping
    public ApiResponse<CartResponse> add(@Valid @RequestBody AddCartRequest request) {
        return ApiResponse.ok(cartService.addItem(authService.currentUser(), request));
    }

    @PutMapping("/{id}")
    public ApiResponse<CartResponse> update(@PathVariable Long id, @Valid @RequestBody UpdateCartRequest request) {
        return ApiResponse.ok(cartService.updateItem(authService.currentUser(), id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<CartResponse> remove(@PathVariable Long id) {
        return ApiResponse.ok(cartService.removeItem(authService.currentUser(), id));
    }
}
