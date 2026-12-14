package com.smartsupermarket.controller;

import com.smartsupermarket.dto.ApiResponse;
import com.smartsupermarket.dto.BillRequest;
import com.smartsupermarket.dto.BillResponse;
import com.smartsupermarket.dto.ScanRequest;
import com.smartsupermarket.dto.ScanResponse;
import com.smartsupermarket.service.ScannerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/scanner")
@Tag(name = "Barcode & QR Scanner", description = "Endpoints for scanning products and retrieving placement recommendations")
public class ScannerController {

    private final ScannerService scannerService;

    public ScannerController(ScannerService scannerService) {
        this.scannerService = scannerService;
    }

    @PostMapping("/scan")
    @Operation(summary = "Process a barcode or QR code scan and retrieve product placement guidance")
    public ResponseEntity<ApiResponse<ScanResponse>> processScan(
            @Valid @RequestBody ScanRequest request,
            Authentication authentication,
            HttpServletRequest httpRequest) {
        String username = authentication != null ? authentication.getName() : "Anonymous";
        ScanResponse response = scannerService.processScan(request, username, httpRequest.getRemoteAddr());
        return ResponseEntity.ok(ApiResponse.ok(response.isFound() ? "Product identified" : "Product not found", response));
    }

    @GetMapping("/product/{barcode}")
    @Operation(summary = "Quick product lookup by barcode")
    public ResponseEntity<ApiResponse<ScanResponse>> getProductByBarcode(
            @PathVariable String barcode,
            Authentication authentication,
            HttpServletRequest httpRequest) {
        String username = authentication != null ? authentication.getName() : "Anonymous";
        ScanRequest request = new ScanRequest(barcode, "MANUAL");
        ScanResponse response = scannerService.processScan(request, username, httpRequest.getRemoteAddr());
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @PostMapping("/bill")
    @Operation(summary = "Generate a retail bill for scanned product(s) and record the sale")
    public ResponseEntity<ApiResponse<BillResponse>> generateBill(
            @Valid @RequestBody BillRequest request,
            Authentication authentication,
            HttpServletRequest httpRequest) {
        String username = authentication != null ? authentication.getName() : "Anonymous";
        BillResponse bill = scannerService.generateBill(request, username, httpRequest.getRemoteAddr());
        return ResponseEntity.ok(ApiResponse.ok("Bill generated successfully", bill));
    }
}
