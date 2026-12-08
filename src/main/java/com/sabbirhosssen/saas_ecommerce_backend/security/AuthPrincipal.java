package com.sabbirhosssen.saas_ecommerce_backend.security;

public record AuthPrincipal(Long userId, Long tenantId, String email, String role) {
}
