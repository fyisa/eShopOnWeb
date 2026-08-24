package com.eshop.mall.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record OrderItemRequest(
        @NotNull(message = "商品不能为空") Long productId,
        @Min(value = 1, message = "数量至少为 1") int quantity
) {
}
