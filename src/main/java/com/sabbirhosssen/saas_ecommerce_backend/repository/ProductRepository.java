package com.sabbirhosssen.saas_ecommerce_backend.repository;

import com.sabbirhosssen.saas_ecommerce_backend.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("SELECT p FROM Product p WHERE p.tenantId = :tenantId AND p.sku = :sku")
    Optional<Product> findBySkuForTenant(@Param("tenantId") Long tenantId, @Param("sku") String sku);

    @Query("SELECT p FROM Product p WHERE p.tenantId = :tenantId AND p.category = :category")
    Page<Product> findByCategoryForTenant(@Param("tenantId") Long tenantId, @Param("category") String category, Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.tenantId = :tenantId AND p.isActive = true")
    Page<Product> findActiveProductsForTenant(@Param("tenantId") Long tenantId, Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.tenantId = :tenantId AND p.id = :id")
    Optional<Product> findByIdForTenant(@Param("tenantId") Long tenantId, @Param("id") Long id);
}
