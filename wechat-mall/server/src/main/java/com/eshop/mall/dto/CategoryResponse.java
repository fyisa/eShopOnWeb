package com.eshop.mall.dto;

import com.eshop.mall.domain.Category;

public record CategoryResponse(Long id, String name, String icon, int sortOrder) {
    public static CategoryResponse from(Category category) {
        return new CategoryResponse(category.getId(), category.getName(), category.getIcon(), category.getSortOrder());
    }
}
