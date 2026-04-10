package com.ecommerce.repository;

import com.ecommerce.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 商品Repository
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * 根据状态查询商品列表（分页）
     */
    Page<Product> findByStatus(Product.ProductStatus status, Pageable pageable);

    /**
     * 根据名称模糊查询商品（分页）
     */
    @Query("SELECT p FROM Product p WHERE p.name LIKE %:keyword% AND p.status = :status")
    Page<Product> searchByNameAndStatus(@Param("keyword") String keyword,
                                        @Param("status") Product.ProductStatus status,
                                        Pageable pageable);

    /**
     * 查询所有上架商品（分页）
     */
    @Query("SELECT p FROM Product p WHERE p.status = 'ON_SHELF'")
    Page<Product> findAllOnShelf(Pageable pageable);

    /**
     * 根据ID列表查询商品
     */
    List<Product> findByIdIn(List<Long> ids);
}
