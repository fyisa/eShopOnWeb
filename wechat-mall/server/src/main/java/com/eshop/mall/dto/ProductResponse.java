package com.eshop.mall.dto;

import com.eshop.mall.config.MallProperties;
import com.eshop.mall.domain.Product;

import java.math.BigDecimal;

public record ProductResponse(
        Long id,
        String name,
        String description,
        BigDecimal price,
        BigDecimal originalPrice,
        String pictureUri,
        int stock,
        int sales,
        String brand,
        String tags,
        Long categoryId,
        String categoryName
) {
    public static ProductResponse from(Product product, MallProperties properties) {
        String picture = product.getPictureUri();
        if (picture != null && picture.startsWith("/")) {
            picture = properties.getPublicBaseUrl() + picture;
        }
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getOriginalPrice(),
                picture,
                product.getStock(),
                product.getSales(),
                product.getBrand(),
                product.getTags(),
                product.getCategory() == null ? null : product.getCategory().getId(),
                product.getCategory() == null ? null : product.getCategory().getName());
    }
}
