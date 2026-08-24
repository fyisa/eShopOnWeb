package com.eshop.mall.web;

import com.eshop.mall.dto.ApiResponse;
import com.eshop.mall.dto.CategoryResponse;
import com.eshop.mall.dto.HomeResponse;
import com.eshop.mall.dto.PageResponse;
import com.eshop.mall.dto.ProductResponse;
import com.eshop.mall.service.CatalogService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CatalogController {

    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/home")
    public ApiResponse<HomeResponse> home() {
        return ApiResponse.ok(catalogService.home());
    }

    @GetMapping("/categories")
    public ApiResponse<List<CategoryResponse>> categories() {
        return ApiResponse.ok(catalogService.categories());
    }

    @GetMapping("/products")
    public ApiResponse<PageResponse<ProductResponse>> products(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.ok(catalogService.products(categoryId, keyword, page, size));
    }

    @GetMapping("/products/{id}")
    public ApiResponse<ProductResponse> product(@PathVariable Long id) {
        return ApiResponse.ok(catalogService.product(id));
    }
}
