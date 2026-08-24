package com.eshop.mall.repo;

import com.eshop.mall.domain.Order;
import com.eshop.mall.domain.OrderStatus;
import com.eshop.mall.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query("select distinct o from Order o left join fetch o.items where o.user = :user order by o.createdAt desc")
    List<Order> findByUserOrderByCreatedAtDesc(@Param("user") User user);

    @Query("select distinct o from Order o left join fetch o.items where o.user = :user and o.status = :status order by o.createdAt desc")
    List<Order> findByUserAndStatusOrderByCreatedAtDesc(@Param("user") User user, @Param("status") OrderStatus status);

    @Query("select o from Order o left join fetch o.items where o.id = :id and o.user = :user")
    Optional<Order> findByIdAndUser(@Param("id") Long id, @Param("user") User user);
}
