package com.qrevent.controller;

import com.qrevent.dto.LoginRequest;
import com.qrevent.dto.RegisterRequest;
import com.qrevent.dto.ResponseDTOs.ApiResponse;
import com.qrevent.dto.ResponseDTOs.AuthResponse;
import com.qrevent.dto.ResponseDTOs.UserResponse;
import com.qrevent.service.AuthService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    // Manual constructor (replaces Lombok @RequiredArgsConstructor)
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(
            @Valid @RequestBody RegisterRequest request) {

        AuthResponse response = authService.register(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Registration successful", response));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request) {

        AuthResponse response = authService.login(request);

        return ResponseEntity.ok(
                ApiResponse.success("Login successful", response)
        );
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<ApiResponse<AuthResponse>> refreshToken(
            @RequestBody Map<String, String> body) {

        String refreshToken = body.get("refreshToken");

        if (refreshToken == null || refreshToken.isBlank()) {

            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Refresh token is required"));
        }

        AuthResponse response = authService.refreshToken(refreshToken);

        return ResponseEntity.ok(
                ApiResponse.success("Token refreshed successfully", response)
        );
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> getCurrentUser(
            @AuthenticationPrincipal UserDetails userDetails) {

        UserResponse user =
                authService.getCurrentUser(userDetails.getUsername());

        return ResponseEntity.ok(
                ApiResponse.success("User retrieved", user)
        );
    }

    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody Map<String, String> body) {

        String oldPassword = body.get("oldPassword");
        String newPassword = body.get("newPassword");

        if (oldPassword == null || newPassword == null) {

            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(
                            "oldPassword and newPassword are required"));
        }

        if (newPassword.length() < 8) {

            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(
                            "New password must be at least 8 characters"));
        }

        authService.changePassword(
                userDetails.getUsername(),
                oldPassword,
                newPassword
        );

        return ResponseEntity.ok(
                ApiResponse.success("Password changed successfully", null)
        );
    }
}