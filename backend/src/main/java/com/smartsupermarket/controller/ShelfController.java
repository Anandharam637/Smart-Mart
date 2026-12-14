package com.smartsupermarket.controller;

import com.smartsupermarket.dto.ApiResponse;
import com.smartsupermarket.dto.ShelfRequest;
import com.smartsupermarket.dto.ShelfResponse;
import com.smartsupermarket.service.ShelfService;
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
@RequestMapping("/api/shelves")
@Tag(name = "Shelf Management", description = "Endpoints for supermarket shelves, sections, and slot management")
public class ShelfController {

    private final ShelfService shelfService;

    public ShelfController(ShelfService shelfService) {
        this.shelfService = shelfService;
    }

    @GetMapping
    @Operation(summary = "Get all supermarket shelves with slot occupancy")
    public ResponseEntity<ApiResponse<List<ShelfResponse>>> getAllShelves() {
        return ResponseEntity.ok(ApiResponse.ok(shelfService.getAllShelves()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get shelf by ID with all slot states")
    public ResponseEntity<ApiResponse<ShelfResponse>> getShelfById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(shelfService.getShelfById(id)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(summary = "Create new shelf with auto-generated slots")
    public ResponseEntity<ApiResponse<ShelfResponse>> createShelf(
            @Valid @RequestBody ShelfRequest request,
            Authentication authentication,
            HttpServletRequest httpRequest) {
        ShelfResponse response = shelfService.createShelf(request, authentication.getName(), httpRequest.getRemoteAddr());
        return ResponseEntity.ok(ApiResponse.ok("Shelf created successfully", response));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(summary = "Update shelf details")
    public ResponseEntity<ApiResponse<ShelfResponse>> updateShelf(
            @PathVariable Long id,
            @Valid @RequestBody ShelfRequest request,
            Authentication authentication,
            HttpServletRequest httpRequest) {
        ShelfResponse response = shelfService.updateShelf(id, request, authentication.getName(), httpRequest.getRemoteAddr());
        return ResponseEntity.ok(ApiResponse.ok("Shelf updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(summary = "Deactivate shelf")
    public ResponseEntity<ApiResponse<Void>> deleteShelf(
            @PathVariable Long id,
            Authentication authentication,
            HttpServletRequest httpRequest) {
        shelfService.deleteShelf(id, authentication.getName(), httpRequest.getRemoteAddr());
        return ResponseEntity.ok(ApiResponse.ok("Shelf deactivated successfully", null));
    }
}
