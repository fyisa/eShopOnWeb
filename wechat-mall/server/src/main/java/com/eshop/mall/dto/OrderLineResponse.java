package com.eshop.mall.dto;

import java.math.BigDecimal;

public record OrderLineResponse(
        Long productId,
        String productName,
        String pictureUri,
        BigDecimal unitPrice,
        int quantity
) {
}
