package com.sabbirhosssen.saas_ecommerce_backend.repository;

import com.sabbirhosssen.saas_ecommerce_backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    @Query("SELECT u FROM User u WHERE u.tenantId = :tenantId AND u.email = :email")
    Optional<User> findByEmailForTenant(@Param("tenantId") Long tenantId, @Param("email") String email);

    @Query("SELECT u FROM User u WHERE u.tenantId = :tenantId AND u.id = :id")
    Optional<User> findByIdForTenant(@Param("tenantId") Long tenantId, @Param("id") Long id);

    @Query("SELECT COUNT(u) > 0 FROM User u WHERE u.tenantId = :tenantId AND u.role = :role")
    boolean existsByRoleForTenant(@Param("tenantId") Long tenantId, @Param("role") String role);
}
