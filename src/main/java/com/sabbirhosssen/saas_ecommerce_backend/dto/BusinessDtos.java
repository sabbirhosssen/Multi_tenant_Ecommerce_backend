package com.sabbirhosssen.saas_ecommerce_backend.dto;

import com.sabbirhosssen.saas_ecommerce_backend.model.Business;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public final class BusinessDtos {
    private BusinessDtos() {}

    public record BusinessRequest(
            @NotBlank @Size(max = 255) String name,
            String description,
            @Email @Size(max = 255) String email,
            @Size(max = 20) String phone,
            @Size(max = 255) String address,
            @Size(max = 100) String city,
            @Size(max = 100) String country,
            @Size(max = 255) String logoUrl) {}

    public record BusinessResponse(
            Long id, String name, String description, String email, String phone,
            String address, String city, String country, String logoUrl,
            LocalDateTime createdAt, LocalDateTime updatedAt) {
        public static BusinessResponse from(Business b) {
            return new BusinessResponse(b.getId(), b.getName(), b.getDescription(), b.getEmail(),
                    b.getPhone(), b.getAddress(), b.getCity(), b.getCountry(), b.getLogoUrl(),
                    b.getCreatedAt(), b.getUpdatedAt());
        }
    }
}