package com.sabbirhosssen.saas_ecommerce_backend.controller;

import com.sabbirhosssen.saas_ecommerce_backend.config.TenantContext;
import com.sabbirhosssen.saas_ecommerce_backend.exception.ApiException;
import com.sabbirhosssen.saas_ecommerce_backend.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tenants")
@RequiredArgsConstructor
public class TenantController {

    private final TenantRepository tenantRepository;

    public record TenantResponse(Long id, String name, String subdomain, String logo,
                                 String primaryColor, String secondaryColor, boolean isActive) {}

    @GetMapping("/current")
    public TenantResponse current() {
        return tenantRepository.findById(TenantContext.getCurrentTenant())
                .map(t -> new TenantResponse(t.getId(), t.getTenantName(), t.getSubdomain(), t.getLogoUrl(),
                        t.getPrimaryColor(), t.getSecondaryColor(), "ACTIVE".equals(t.getSubscriptionStatus())))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Tenant not found"));
    }
}