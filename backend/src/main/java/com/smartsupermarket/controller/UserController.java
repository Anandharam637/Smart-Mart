package com.smartsupermarket.controller;

import com.smartsupermarket.dto.ApiResponse;
import com.smartsupermarket.dto.RegisterRequest;
import com.smartsupermarket.dto.UserDto;
import com.smartsupermarket.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@Tag(name = "User Management", description = "Admin-only user and role management endpoints")
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    @Operation(summary = "Get all registered supermarket system users")
    public ResponseEntity<ApiResponse<List<UserDto>>> getAllUsers() {
        return ResponseEntity.ok(ApiResponse.ok(userService.getAllUsers()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get user by ID")
    public ResponseEntity<ApiResponse<UserDto>> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(userService.getUserById(id)));
    }

    @PostMapping
    @Operation(summary = "Create a new supermarket user account (Admin only)")
    public ResponseEntity<ApiResponse<UserDto>> createUser(
            @Valid @RequestBody RegisterRequest registerRequest,
            Authentication authentication,
            HttpServletRequest request) {
        UserDto created = userService.createUser(registerRequest, authentication.getName(), request.getRemoteAddr());
        return ResponseEntity.ok(ApiResponse.ok("User created successfully", created));
    }

    @PutMapping("/{id}/role")
    @Operation(summary = "Update user role (ROLE_ADMIN, ROLE_MANAGER, ROLE_STAFF)")
    public ResponseEntity<ApiResponse<UserDto>> updateUserRole(
            @PathVariable Long id,
            @RequestBody Map<String, String> body,
            Authentication authentication,
            HttpServletRequest request) {
        String newRole = body.get("role");
        UserDto updated = userService.updateUserRole(id, newRole, authentication.getName(), request.getRemoteAddr());
        return ResponseEntity.ok(ApiResponse.ok("User role updated successfully", updated));
    }

    @PutMapping("/{id}/toggle-active")
    @Operation(summary = "Toggle user active/deactivated state")
    public ResponseEntity<ApiResponse<UserDto>> toggleUserActive(
            @PathVariable Long id,
            Authentication authentication,
            HttpServletRequest request) {
        UserDto updated = userService.toggleUserActive(id, authentication.getName(), request.getRemoteAddr());
        return ResponseEntity.ok(ApiResponse.ok("User status changed successfully", updated));
    }
}
