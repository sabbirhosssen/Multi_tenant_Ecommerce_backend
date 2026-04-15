package com.sabbirhosssen.saas_ecommerce_backend.config;

import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.springframework.stereotype.Component;

@Component
public class tenantIdentifierResolver implements CurrentTenantIdentifierResolver<String> {
    @Override
    public String resolveCurrentTenantIdentifier() {
        Long tenantId = TenantContext.getCurrentTenant();
        return tenantId != null ? tenantId.toString() : "0";
    }

    @Override
    public boolean validateExistingCurrentSessions() {
        return true;
    }
}
