package com.sabbirhosssen.saas_ecommerce_backend.controller;

import com.sabbirhosssen.saas_ecommerce_backend.config.TenantContext;
import com.sabbirhosssen.saas_ecommerce_backend.dto.BusinessDtos.*;
import com.sabbirhosssen.saas_ecommerce_backend.exception.ApiException;
import com.sabbirhosssen.saas_ecommerce_backend.model.Business;
import com.sabbirhosssen.saas_ecommerce_backend.repository.BusinessRepository;
import com.sabbirhosssen.saas_ecommerce_backend.security.AuthPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/business")
@RequiredArgsConstructor
public class BusinessController {

    private final BusinessRepository businessRepository;

    @GetMapping
    public BusinessResponse get() {
        Long tenantId = TenantContext.getCurrentTenant();
        return businessRepository.findByTenant(tenantId)
                .map(BusinessResponse::from)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Business profile not set up yet"));
    }

    @PostMapping
    public ResponseEntity<BusinessResponse> create(@AuthenticationPrincipal AuthPrincipal p,
                                                   @Valid @RequestBody BusinessRequest req) {
        if (businessRepository.findByTenant(p.tenantId()).isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT, "Business already exists for this store");
        }
        Business saved = businessRepository.save(Business.builder()
                .tenantId(p.tenantId())
                .ownerId(p.userId())
                .name(req.name().trim())
                .description(req.description())
                .email(req.email())
                .phone(req.phone())
                .address(req.address())
                .city(req.city())
                .country(req.country())
                .logoUrl(req.logoUrl())
                .build());
        return ResponseEntity.status(HttpStatus.CREATED).body(BusinessResponse.from(saved));
    }

    @PutMapping
    public BusinessResponse update(@AuthenticationPrincipal AuthPrincipal p,
                                   @Valid @RequestBody BusinessRequest req) {
        Business b = businessRepository.findByTenant(p.tenantId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Business not found"));
        b.setName(req.name().trim());
        b.setDescription(req.description());
        b.setEmail(req.email());
        b.setPhone(req.phone());
        b.setAddress(req.address());
        b.setCity(req.city());
        b.setCountry(req.country());
        b.setLogoUrl(req.logoUrl());
        return BusinessResponse.from(businessRepository.save(b));
    }
}