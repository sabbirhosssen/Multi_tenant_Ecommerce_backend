package com.sabbirhosssen.saas_ecommerce_backend.dto;

import com.sabbirhosssen.saas_ecommerce_backend.model.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public final class AuthDtos {
    private AuthDtos() {}

    public record RegisterRequest(
            @NotBlank @Email @Size(max = 255) String email,
            @NotBlank @Size(min = 8, max = 72) String password,
            @NotBlank @Size(max = 255) String fullName,
            @Size(max = 20) String phone) {}

    public record LoginRequest(
            @NotBlank @Email String email,
            @NotBlank String password) {}

    public record UpdateProfileRequest(
            @NotBlank @Size(max = 255) String fullName,
            @Size(max = 20) String phone) {}

    public record ChangePasswordRequest(
            @NotBlank String currentPassword,
            @NotBlank @Size(min = 8, max = 72) String newPassword) {}

    public record UserProfileResponse(
            Long id, String email, String fullName, String phone,
            String role, Boolean emailVerified, LocalDateTime createdAt) {
        public static UserProfileResponse from(User u) {
            return new UserProfileResponse(u.getId(), u.getEmail(), u.getFullName(), u.getPhone(),
                    u.getRole(), u.getEmailVerified(), u.getCreatedAt());
        }
    }

    public record AuthResponse(String token, String tokenType, long expiresInMs, UserProfileResponse user) {}
}
