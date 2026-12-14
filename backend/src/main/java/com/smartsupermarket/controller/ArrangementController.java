package com.smartsupermarket.controller;

import com.smartsupermarket.dto.ApiResponse;
import com.smartsupermarket.dto.ArrangementGenerateRequest;
import com.smartsupermarket.dto.ArrangementResponse;
import com.smartsupermarket.dto.ArrangementUpdateRequest;
import com.smartsupermarket.service.ArrangementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/arrangements")
@Tag(name = "Arrangement Engine", description = "Endpoints for smart shelf arrangement calculation and manual adjustments")
public class ArrangementController {

    private final ArrangementService arrangementService;

    public ArrangementController(ArrangementService arrangementService) {
        this.arrangementService = arrangementService;
    }

    @PostMapping("/generate")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(summary = "Execute Smart Product Arrangement Algorithm with configurable weights")
    public ResponseEntity<ApiResponse<ArrangementResponse>> generateArrangement(
            @Valid @RequestBody ArrangementGenerateRequest request,
            Authentication authentication,
            HttpServletRequest httpRequest) {
        ArrangementResponse response = arrangementService.generateSmartArrangement(request, authentication.getName(), httpRequest.getRemoteAddr());
        return ResponseEntity.ok(ApiResponse.ok("Smart product arrangement generated successfully", response));
    }

    @GetMapping("/active")
    @Operation(summary = "Get the current active shelf arrangement plan")
    public ResponseEntity<ApiResponse<ArrangementResponse>> getActiveArrangement() {
        return ResponseEntity.ok(ApiResponse.ok(arrangementService.getActiveArrangement()));
    }

    @GetMapping
    @Operation(summary = "Get history of all generated arrangements")
    public ResponseEntity<ApiResponse<List<ArrangementResponse>>> getAllArrangements() {
        return ResponseEntity.ok(ApiResponse.ok(arrangementService.getAllArrangements()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get arrangement details by ID")
    public ResponseEntity<ApiResponse<ArrangementResponse>> getArrangementById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(arrangementService.getArrangementById(id)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(summary = "Update arrangement manually (Drag-and-Drop modifications)")
    public ResponseEntity<ApiResponse<ArrangementResponse>> updateArrangement(
            @PathVariable Long id,
            @RequestBody ArrangementUpdateRequest request,
            Authentication authentication,
            HttpServletRequest httpRequest) {
        ArrangementResponse response = arrangementService.updateManualArrangement(id, request, authentication.getName(), httpRequest.getRemoteAddr());
        return ResponseEntity.ok(ApiResponse.ok("Arrangement updated successfully", response));
    }
}
