package com.eshop.mall.repo;

import com.eshop.mall.domain.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Page<Product> findByCategoryId(Long categoryId, Pageable pageable);

    @Query("""
            select p from Product p
            where (:categoryId is null or p.category.id = :categoryId)
              and (:keyword is null or :keyword = '' or lower(p.name) like lower(concat('%', :keyword, '%')))
            """)
    Page<Product> search(@Param("categoryId") Long categoryId, @Param("keyword") String keyword, Pageable pageable);
}
