package com.eshop.mall.service;

import com.eshop.mall.config.MallProperties;
import com.eshop.mall.domain.Product;
import com.eshop.mall.dto.BannerResponse;
import com.eshop.mall.dto.CategoryResponse;
import com.eshop.mall.dto.HomeResponse;
import com.eshop.mall.dto.PageResponse;
import com.eshop.mall.dto.ProductResponse;
import com.eshop.mall.exception.BizException;
import com.eshop.mall.repo.BannerRepository;
import com.eshop.mall.repo.CategoryRepository;
import com.eshop.mall.repo.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CatalogService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final BannerRepository bannerRepository;
    private final MallProperties mallProperties;

    public CatalogService(ProductRepository productRepository,
                          CategoryRepository categoryRepository,
                          BannerRepository bannerRepository,
                          MallProperties mallProperties) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.bannerRepository = bannerRepository;
        this.mallProperties = mallProperties;
    }

    @Transactional(readOnly = true)
    public HomeResponse home() {
        List<BannerResponse> banners = bannerRepository.findAllByOrderBySortOrderAsc().stream()
                .map(banner -> BannerResponse.from(banner, mallProperties))
                .toList();
        List<ProductResponse> hot = productRepository.search(null, null, PageRequest.of(0, 6, Sort.by("sales").descending()))
                .map(product -> ProductResponse.from(product, mallProperties))
                .getContent();
        List<ProductResponse> newest = productRepository.search(null, null, PageRequest.of(0, 8, Sort.by("id").descending()))
                .map(product -> ProductResponse.from(product, mallProperties))
                .getContent();
        return new HomeResponse(banners, hot, newest);
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> categories() {
        return categoryRepository.findAllByOrderBySortOrderAsc().stream()
                .map(CategoryResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> products(Long categoryId, String keyword, int page, int size) {
        Page<Product> result = productRepository.search(
                categoryId,
                keyword,
                PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50), Sort.by("id").ascending()));
        List<ProductResponse> list = result.getContent().stream()
                .map(product -> ProductResponse.from(product, mallProperties))
                .toList();
        return new PageResponse<>(list, result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages());
    }

    @Transactional(readOnly = true)
    public ProductResponse product(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new BizException(404, "商品不存在"));
        return ProductResponse.from(product, mallProperties);
    }
}
