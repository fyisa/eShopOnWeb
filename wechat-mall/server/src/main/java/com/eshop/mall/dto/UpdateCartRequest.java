package com.eshop.mall.dto;

import jakarta.validation.constraints.Min;

public record UpdateCartRequest(@Min(value = 1, message = "数量至少为 1") int quantity) {
}
