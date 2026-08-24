package com.eshop.mall.dto;

import java.math.BigDecimal;

public record CartItemResponse(
        Long id,
        Long productId,
        String name,
        String pictureUri,
        BigDecimal price,
        int quantity,
        int stock
) {
}
