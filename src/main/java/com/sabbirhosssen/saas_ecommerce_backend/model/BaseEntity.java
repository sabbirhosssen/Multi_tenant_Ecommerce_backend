package com.sabbirhosssen.saas_ecommerce_backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.TenantId;

@MappedSuperclass
@Getter
@Setter
public abstract class BaseEntity {

    @TenantId
    @Column(name = "tenant_id")
    private Long tenantId;
}
