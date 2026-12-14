package com.smartsupermarket.controller;

import com.smartsupermarket.dto.ApiResponse;
import com.smartsupermarket.dto.SettingDto;
import com.smartsupermarket.service.SettingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/settings")
@Tag(name = "System Settings", description = "Admin-only configuration endpoints for algorithm weights and alert thresholds")
@PreAuthorize("hasRole('ADMIN')")
public class SettingController {

    private final SettingService settingService;

    public SettingController(SettingService settingService) {
        this.settingService = settingService;
    }

    @GetMapping
    @Operation(summary = "Get all system configuration key-values")
    public ResponseEntity<ApiResponse<SettingDto>> getAllSettings() {
        return ResponseEntity.ok(ApiResponse.ok(settingService.getAllSettings()));
    }

    @PutMapping
    @Operation(summary = "Update system settings (weights, thresholds, company metadata)")
    public ResponseEntity<ApiResponse<SettingDto>> updateSettings(
            @RequestBody Map<String, String> settings,
            Authentication authentication,
            HttpServletRequest request) {
        SettingDto updated = settingService.updateSettings(settings, authentication.getName(), request.getRemoteAddr());
        return ResponseEntity.ok(ApiResponse.ok("System settings updated successfully", updated));
    }
}
