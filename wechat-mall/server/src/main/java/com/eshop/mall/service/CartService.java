package com.eshop.mall.service;

import com.eshop.mall.config.MallProperties;
import com.eshop.mall.domain.CartItem;
import com.eshop.mall.domain.Product;
import com.eshop.mall.domain.User;
import com.eshop.mall.dto.AddCartRequest;
import com.eshop.mall.dto.CartItemResponse;
import com.eshop.mall.dto.CartResponse;
import com.eshop.mall.dto.UpdateCartRequest;
import com.eshop.mall.exception.BizException;
import com.eshop.mall.repo.CartItemRepository;
import com.eshop.mall.repo.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final MallProperties mallProperties;

    public CartService(CartItemRepository cartItemRepository,
                       ProductRepository productRepository,
                       MallProperties mallProperties) {
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.mallProperties = mallProperties;
    }

    @Transactional(readOnly = true)
    public CartResponse getCart(User user) {
        List<CartItem> items = cartItemRepository.findByUserOrderByIdDesc(user);
        List<CartItemResponse> lines = items.stream().map(this::toResponse).toList();
        BigDecimal total = lines.stream()
                .map(line -> line.price().multiply(BigDecimal.valueOf(line.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        int quantity = lines.stream().mapToInt(CartItemResponse::quantity).sum();
        return new CartResponse(lines, total, quantity);
    }

    @Transactional
    public CartResponse addItem(User user, AddCartRequest request) {
        Product product = productRepository.findById(request.productId())
                .orElseThrow(() -> new BizException(404, "商品不存在"));
        CartItem item = cartItemRepository.findByUserAndProductId(user, product.getId())
                .orElseGet(() -> {
                    CartItem created = new CartItem();
                    created.setUser(user);
                    created.setProduct(product);
                    created.setQuantity(0);
                    return created;
                });
        int quantity = item.getQuantity() + request.quantity();
        if (quantity > product.getStock()) {
            throw new BizException("库存不足");
        }
        item.setQuantity(quantity);
        cartItemRepository.save(item);
        return getCart(user);
    }

    @Transactional
    public CartResponse updateItem(User user, Long itemId, UpdateCartRequest request) {
        CartItem item = cartItemRepository.findById(itemId)
                .filter(found -> found.getUser().getId().equals(user.getId()))
                .orElseThrow(() -> new BizException(404, "购物车商品不存在"));
        if (request.quantity() > item.getProduct().getStock()) {
            throw new BizException("库存不足");
        }
        item.setQuantity(request.quantity());
        cartItemRepository.save(item);
        return getCart(user);
    }

    @Transactional
    public CartResponse removeItem(User user, Long itemId) {
        CartItem item = cartItemRepository.findById(itemId)
                .filter(found -> found.getUser().getId().equals(user.getId()))
                .orElseThrow(() -> new BizException(404, "购物车商品不存在"));
        cartItemRepository.delete(item);
        return getCart(user);
    }

    @Transactional
    public void clear(User user) {
        cartItemRepository.deleteByUser(user);
    }

    private CartItemResponse toResponse(CartItem item) {
        Product product = item.getProduct();
        String picture = product.getPictureUri();
        if (picture != null && picture.startsWith("/")) {
            picture = mallProperties.getPublicBaseUrl() + picture;
        }
        return new CartItemResponse(
                item.getId(),
                product.getId(),
                product.getName(),
                picture,
                product.getPrice(),
                item.getQuantity(),
                product.getStock());
    }
}
