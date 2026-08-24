package com.eshop.mall.service;

import com.eshop.mall.config.MallProperties;
import com.eshop.mall.domain.Address;
import com.eshop.mall.domain.Order;
import com.eshop.mall.domain.OrderItem;
import com.eshop.mall.domain.OrderStatus;
import com.eshop.mall.domain.Product;
import com.eshop.mall.domain.User;
import com.eshop.mall.dto.CreateOrderRequest;
import com.eshop.mall.dto.OrderItemRequest;
import com.eshop.mall.dto.OrderLineResponse;
import com.eshop.mall.dto.OrderResponse;
import com.eshop.mall.exception.BizException;
import com.eshop.mall.repo.AddressRepository;
import com.eshop.mall.repo.CartItemRepository;
import com.eshop.mall.repo.OrderRepository;
import com.eshop.mall.repo.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final AddressRepository addressRepository;
    private final CartItemRepository cartItemRepository;
    private final MallProperties mallProperties;

    public OrderService(OrderRepository orderRepository,
                        ProductRepository productRepository,
                        AddressRepository addressRepository,
                        CartItemRepository cartItemRepository,
                        MallProperties mallProperties) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.addressRepository = addressRepository;
        this.cartItemRepository = cartItemRepository;
        this.mallProperties = mallProperties;
    }

    @Transactional
    public OrderResponse create(User user, CreateOrderRequest request) {
        AddressInfo address = resolveAddress(user, request);
        Order order = new Order();
        order.setOrderNo(nextOrderNo());
        order.setUser(user);
        order.setStatus(OrderStatus.PAID);
        order.setReceiver(address.receiver());
        order.setPhone(address.phone());
        order.setAddress(address.fullAddress());
        order.setCreatedAt(LocalDateTime.now());

        BigDecimal total = BigDecimal.ZERO;
        List<OrderItem> items = new ArrayList<>();
        for (OrderItemRequest line : request.items()) {
            Product product = productRepository.findById(line.productId())
                    .orElseThrow(() -> new BizException(404, "商品不存在"));
            if (product.getStock() < line.quantity()) {
                throw new BizException(product.getName() + " 库存不足");
            }
            product.setStock(product.getStock() - line.quantity());
            product.setSales(product.getSales() + line.quantity());
            productRepository.save(product);

            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProductId(product.getId());
            item.setProductName(product.getName());
            item.setPictureUri(product.getPictureUri());
            item.setUnitPrice(product.getPrice());
            item.setQuantity(line.quantity());
            items.add(item);
            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(line.quantity())));
            cartItemRepository.findByUserAndProductId(user, product.getId())
                    .ifPresent(cartItemRepository::delete);
        }
        order.setItems(items);
        order.setTotalAmount(total);
        return toResponse(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> list(User user, OrderStatus status) {
        List<Order> orders = status == null
                ? orderRepository.findByUserOrderByCreatedAtDesc(user)
                : orderRepository.findByUserAndStatusOrderByCreatedAtDesc(user, status);
        return orders.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse get(User user, Long id) {
        Order order = orderRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new BizException(404, "订单不存在"));
        return toResponse(order);
    }

    @Transactional
    public OrderResponse cancel(User user, Long id) {
        Order order = orderRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new BizException(404, "订单不存在"));
        if (order.getStatus() == OrderStatus.SHIPPED || order.getStatus() == OrderStatus.COMPLETED) {
            throw new BizException("当前订单状态不可取消");
        }
        if (order.getStatus() != OrderStatus.CANCELLED) {
            order.setStatus(OrderStatus.CANCELLED);
            for (OrderItem item : order.getItems()) {
                productRepository.findById(item.getProductId()).ifPresent(product -> {
                    product.setStock(product.getStock() + item.getQuantity());
                    product.setSales(Math.max(0, product.getSales() - item.getQuantity()));
                    productRepository.save(product);
                });
            }
            orderRepository.save(order);
        }
        return toResponse(order);
    }

    private AddressInfo resolveAddress(User user, CreateOrderRequest request) {
        if (request.addressId() != null) {
            Address address = addressRepository.findByIdAndUser(request.addressId(), user)
                    .orElseThrow(() -> new BizException(404, "收货地址不存在"));
            return new AddressInfo(address.getReceiver(), address.getPhone(), address.fullAddress());
        }
        if (request.receiver() == null || request.phone() == null || request.address() == null
                || request.receiver().isBlank() || request.phone().isBlank() || request.address().isBlank()) {
            Address fallback = addressRepository.findFirstByUserAndDefaultAddressTrue(user)
                    .orElseThrow(() -> new BizException("请填写收货地址"));
            return new AddressInfo(fallback.getReceiver(), fallback.getPhone(), fallback.fullAddress());
        }
        return new AddressInfo(request.receiver(), request.phone(), request.address());
    }

    private String nextOrderNo() {
        return "E" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + ThreadLocalRandom.current().nextInt(1000, 9999);
    }

    private OrderResponse toResponse(Order order) {
        List<OrderLineResponse> items = order.getItems().stream().map(item -> {
            String picture = item.getPictureUri();
            if (picture != null && picture.startsWith("/")) {
                picture = mallProperties.getPublicBaseUrl() + picture;
            }
            return new OrderLineResponse(item.getProductId(), item.getProductName(), picture, item.getUnitPrice(), item.getQuantity());
        }).toList();
        return new OrderResponse(
                order.getId(),
                order.getOrderNo(),
                order.getStatus(),
                order.getStatus().getLabel(),
                order.getTotalAmount(),
                order.getReceiver(),
                order.getPhone(),
                order.getAddress(),
                order.getCreatedAt(),
                items);
    }

    private record AddressInfo(String receiver, String phone, String fullAddress) {
    }
}
