package com.eshop.mall.dto;

import java.util.List;

public record HomeResponse(
        List<BannerResponse> banners,
        List<ProductResponse> hotProducts,
        List<ProductResponse> newProducts
) {
}
