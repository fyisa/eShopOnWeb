package com.eshop.mall.dto;

import com.eshop.mall.config.MallProperties;
import com.eshop.mall.domain.Banner;

public record BannerResponse(Long id, String title, String imageUrl, Long productId) {
    public static BannerResponse from(Banner banner, MallProperties properties) {
        String image = banner.getImageUrl();
        if (image != null && image.startsWith("/")) {
            image = properties.getPublicBaseUrl() + image;
        }
        return new BannerResponse(banner.getId(), banner.getTitle(), image, banner.getProductId());
    }
}
