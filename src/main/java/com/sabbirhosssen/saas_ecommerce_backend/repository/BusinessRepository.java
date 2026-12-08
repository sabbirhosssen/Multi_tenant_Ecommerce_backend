package com.sabbirhosssen.saas_ecommerce_backend.repository;

import com.sabbirhosssen.saas_ecommerce_backend.model.Business;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
@Repository
public interface BusinessRepository extends JpaRepository<Business, Long> {
    @Query("SELECT b FROM Business b WHERE b.tenantId = :tenantId")
    Optional<Business> findByTenant(@Param("tenantId") Long tenantId);
}
