package com.eshop.mall.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record CreateOrderRequest(
        @NotEmpty(message = "请选择要结算的商品")
        @Valid
        List<OrderItemRequest> items,
        Long addressId,
        String receiver,
        String phone,
        String address
) {
}
