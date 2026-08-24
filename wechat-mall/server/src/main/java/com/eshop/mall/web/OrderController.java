package com.eshop.mall.web;

import com.eshop.mall.domain.OrderStatus;
import com.eshop.mall.dto.ApiResponse;
import com.eshop.mall.dto.CreateOrderRequest;
import com.eshop.mall.dto.OrderResponse;
import com.eshop.mall.service.AuthService;
import com.eshop.mall.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final AuthService authService;

    public OrderController(OrderService orderService, AuthService authService) {
        this.orderService = orderService;
        this.authService = authService;
    }

    @PostMapping
    public ApiResponse<OrderResponse> create(@Valid @RequestBody CreateOrderRequest request) {
        return ApiResponse.ok(orderService.create(authService.currentUser(), request));
    }

    @GetMapping
    public ApiResponse<List<OrderResponse>> list(@RequestParam(required = false) OrderStatus status) {
        return ApiResponse.ok(orderService.list(authService.currentUser(), status));
    }

    @GetMapping("/{id}")
    public ApiResponse<OrderResponse> get(@PathVariable Long id) {
        return ApiResponse.ok(orderService.get(authService.currentUser(), id));
    }

    @PostMapping("/{id}/cancel")
    public ApiResponse<OrderResponse> cancel(@PathVariable Long id) {
        return ApiResponse.ok(orderService.cancel(authService.currentUser(), id));
    }
}
