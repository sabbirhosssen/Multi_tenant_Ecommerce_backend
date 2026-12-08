package com.sabbirhosssen.saas_ecommerce_backend.service;


import com.sabbirhosssen.saas_ecommerce_backend.config.TenantContext;
import com.sabbirhosssen.saas_ecommerce_backend.dto.AuthDtos.*;
import com.sabbirhosssen.saas_ecommerce_backend.exception.ApiException;
import com.sabbirhosssen.saas_ecommerce_backend.model.User;
import com.sabbirhosssen.saas_ecommerce_backend.repository.UserRepository;
import com.sabbirhosssen.saas_ecommerce_backend.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        Long tenantId = requireTenant();
        String email = req.email().trim().toLowerCase();

        if (userRepository.findByEmailForTenant(tenantId, email).isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT, "Email already registered");
        }

        // first user of a store becomes ADMIN, everyone after is CUSTOMER
        String role = userRepository.existsByRoleForTenant(tenantId, "ADMIN") ? "CUSTOMER" : "ADMIN";

        User user = userRepository.save(User.builder()
                .tenantId(tenantId)
                .email(email)
                .passwordHash(passwordEncoder.encode(req.password()))
                .fullName(req.fullName().trim())
                .phone(req.phone())
                .role(role)
                .status("ACTIVE")
                .emailVerified(false)
                .build());

        return toResponse(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        Long tenantId = requireTenant();
        String email = req.email().trim().toLowerCase();

        User user = userRepository.findByEmailForTenant(tenantId, email)
                .filter(u -> passwordEncoder.matches(req.password(), u.getPasswordHash()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));

        if (!"ACTIVE".equals(user.getStatus())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Account is not active");
        }
        return toResponse(user);
    }

    private AuthResponse toResponse(User user) {
        return new AuthResponse(jwtService.generateToken(user), "Bearer",
                jwtService.getExpirationMs(), UserProfileResponse.from(user));
    }

    private Long requireTenant() {
        Long tenantId = TenantContext.getCurrentTenant();
        if (tenantId == null) throw new ApiException(HttpStatus.BAD_REQUEST, "Tenant could not be determined");
        return tenantId;
    }
}