package com.eshop.mall.dto;

public record AuthResponse(String token, UserProfileResponse user) {
}
