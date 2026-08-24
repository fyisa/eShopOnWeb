package com.eshop.mall.dto;

import com.eshop.mall.domain.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        Long id,
        String orderNo,
        OrderStatus status,
        String statusLabel,
        BigDecimal totalAmount,
        String receiver,
        String phone,
        String address,
        LocalDateTime createdAt,
        List<OrderLineResponse> items
) {
}
