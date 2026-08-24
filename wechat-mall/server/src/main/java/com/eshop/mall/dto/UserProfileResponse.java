package com.eshop.mall.dto;

import com.eshop.mall.domain.User;

public record UserProfileResponse(
        Long id,
        String username,
        String nickname,
        String phone,
        String avatar,
        String role
) {
    public static UserProfileResponse from(User user) {
        return new UserProfileResponse(
                user.getId(),
                user.getUsername(),
                user.getNickname(),
                user.getPhone(),
                user.getAvatar(),
                user.getRole());
    }
}
