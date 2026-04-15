package com.sabbirhosssen.saas_ecommerce_backend.filter;

import com.sabbirhosssen.saas_ecommerce_backend.config.TenantContext;
import com.sabbirhosssen.saas_ecommerce_backend.repository.TenantRepository;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@Order(1)
@RequiredArgsConstructor
@Slf4j

public class TenantFilter implements Filter {
    private final TenantRepository tenantRepository;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        String host = httpRequest.getHeader("Host");
        String subdomain = extractSubdomain(host);

        log.debug("Processing request from host: {}, extracted subdomain: {}", host, subdomain);

        if (subdomain != null && !subdomain.isEmpty()) {
            tenantRepository.findBySubdomain(subdomain)
                    .ifPresentOrElse(
                            tenant -> {
                                TenantContext.setCurrentTenant(tenant.getId());
                                log.debug("Tenant identified: {} (ID: {})", subdomain, tenant.getId());
                            },
                            () -> log.warn("Tenant not found for subdomain: {}", subdomain)
                    );
        } else {
            log.warn("Could not extract subdomain from host: {}", host);
        }

        try {
            chain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }

    private String extractSubdomain(String host) {
        if (host == null || host.isEmpty()) {
            return null;
        }

        // Remove port if present
        String hostWithoutPort = host.split(":")[0];

        // Handle localhost development (e.g., hairshop.localhost)
        if (hostWithoutPort.contains(".localhost")) {
            String[] parts = hostWithoutPort.split("\\.");
            if (parts.length >= 2) {
                return parts[0];
            }
        }

        // Handle production domain
        if (hostWithoutPort.endsWith(".shopshoily.com")) {
            String[] parts = hostWithoutPort.split("\\.");
            if (parts.length >= 3) {
                return parts[0];
            }
        }

        return null;
    }
}
