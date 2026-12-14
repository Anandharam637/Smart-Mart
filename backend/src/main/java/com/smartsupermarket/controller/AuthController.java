package com.smartsupermarket.controller;

import com.smartsupermarket.dto.*;
import com.smartsupermarket.entity.User;
import com.smartsupermarket.service.AuthService;
import com.smartsupermarket.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Endpoints for user login, registration, and session info")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    public AuthController(AuthService authService, UserService userService) {
        this.authService = authService;
        this.userService = userService;
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate user and return JWT Bearer token")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody AuthRequest request, HttpServletRequest httpRequest) {
        AuthResponse response = authService.login(request, httpRequest.getRemoteAddr());
        return ResponseEntity.ok(ApiResponse.ok("Login successful", response));
    }

    @PostMapping("/register")
    @Operation(summary = "Register new supermarket staff/manager account")
    public ResponseEntity<ApiResponse<UserDto>> register(@Valid @RequestBody RegisterRequest request, HttpServletRequest httpRequest) {
        UserDto userDto = authService.register(request, httpRequest.getRemoteAddr());
        return ResponseEntity.ok(ApiResponse.ok("Registration successful", userDto));
    }

    @GetMapping("/me")
    @Operation(summary = "Get current authenticated user profile")
    public ResponseEntity<ApiResponse<UserDto>> getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).body(ApiResponse.error("Not authenticated"));
        }
        User user = userService.findByUsername(authentication.getName());
        String roleStr = user.getRole() != null ? user.getRole().getRoleName().replace("ROLE_", "") : "STAFF";
        UserDto dto = new UserDto(user.getId(), user.getUsername(), user.getEmail(), user.getFullName(), roleStr, user.getActive(), user.getCreatedAt());
        return ResponseEntity.ok(ApiResponse.ok(dto));
    }
}
