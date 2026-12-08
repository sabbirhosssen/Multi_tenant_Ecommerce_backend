package com.sabbirhosssen.saas_ecommerce_backend.controller;

import com.sabbirhosssen.saas_ecommerce_backend.dto.AuthDtos.*;
import com.sabbirhosssen.saas_ecommerce_backend.exception.ApiException;
import com.sabbirhosssen.saas_ecommerce_backend.model.User;
import com.sabbirhosssen.saas_ecommerce_backend.repository.UserRepository;
import com.sabbirhosssen.saas_ecommerce_backend.security.AuthPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @GetMapping
    public UserProfileResponse me(@AuthenticationPrincipal AuthPrincipal p) {
        return UserProfileResponse.from(load(p));
    }

    @PutMapping
    public UserProfileResponse update(@AuthenticationPrincipal AuthPrincipal p,
                                      @Valid @RequestBody UpdateProfileRequest req) {
        User user = load(p);
        user.setFullName(req.fullName().trim());
        user.setPhone(req.phone());
        return UserProfileResponse.from(userRepository.save(user));
    }

    @PutMapping("/password")
    public ResponseEntity<Void> changePassword(@AuthenticationPrincipal AuthPrincipal p,
                                               @Valid @RequestBody ChangePasswordRequest req) {
        User user = load(p);
        if (!passwordEncoder.matches(req.currentPassword(), user.getPasswordHash())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Current password is incorrect");
        }
        user.setPasswordHash(passwordEncoder.encode(req.newPassword()));
        userRepository.save(user);
        return ResponseEntity.noContent().build();
    }

    private User load(AuthPrincipal p) {
        return userRepository.findByIdForTenant(p.tenantId(), p.userId())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User no longer exists"));
    }
}
