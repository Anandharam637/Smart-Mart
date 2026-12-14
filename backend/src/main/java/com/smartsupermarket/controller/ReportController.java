package com.smartsupermarket.controller;

import com.smartsupermarket.dto.ApiResponse;
import com.smartsupermarket.dto.ReportFilterRequest;
import com.smartsupermarket.service.AuditLogService;
import com.smartsupermarket.service.ReportExportService;
import com.smartsupermarket.service.ReportService;
import com.smartsupermarket.service.SettingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@Tag(name = "Reports & Exports", description = "Endpoints for report querying and CSV, Excel, PDF file generation")
@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
public class ReportController {

    private final ReportService reportService;
    private final ReportExportService exportService;
    private final SettingService settingService;
    private final AuditLogService auditLogService;

    public ReportController(
            ReportService reportService,
            ReportExportService exportService,
            SettingService settingService,
            AuditLogService auditLogService) {
        this.reportService = reportService;
        this.exportService = exportService;
        this.settingService = settingService;
        this.auditLogService = auditLogService;
    }

    @GetMapping("/data")
    @Operation(summary = "Get report dataset in JSON format")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getReportData(@ModelAttribute ReportFilterRequest filter) {
        Map<String, Object> data = reportService.generateReportData(filter);
        return ResponseEntity.ok(ApiResponse.ok(data));
    }

    @GetMapping("/export/csv")
    @Operation(summary = "Export report in CSV format")
    public ResponseEntity<ByteArrayResource> exportCsv(
            @ModelAttribute ReportFilterRequest filter,
            Authentication authentication,
            HttpServletRequest request) {

        Map<String, Object> report = reportService.generateReportData(filter);
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> data = (List<Map<String, Object>>) report.get("data");

        byte[] bytes = exportService.generateCsvReport(data);
        String filename = generateFilename(filter.getReportType(), "csv");

        auditLogService.logAction(null, authentication != null ? authentication.getName() : "User",
                "REPORT_EXPORTED", "REPORT", filter.getReportType(), "Exported " + filter.getReportType() + " report to CSV", request.getRemoteAddr());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .contentLength(bytes.length)
                .body(new ByteArrayResource(bytes));
    }

    @GetMapping("/export/excel")
    @Operation(summary = "Export report in Excel (.xlsx) format using Apache POI")
    public ResponseEntity<ByteArrayResource> exportExcel(
            @ModelAttribute ReportFilterRequest filter,
            Authentication authentication,
            HttpServletRequest request) throws IOException {

        Map<String, Object> report = reportService.generateReportData(filter);
        String title = (String) report.get("title");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> data = (List<Map<String, Object>>) report.get("data");

        byte[] bytes = exportService.generateExcelReport(title, data);
        String filename = generateFilename(filter.getReportType(), "xlsx");

        auditLogService.logAction(null, authentication != null ? authentication.getName() : "User",
                "REPORT_EXPORTED", "REPORT", filter.getReportType(), "Exported " + filter.getReportType() + " report to Excel", request.getRemoteAddr());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .contentLength(bytes.length)
                .body(new ByteArrayResource(bytes));
    }

    @GetMapping("/export/pdf")
    @Operation(summary = "Export report in PDF format using OpenPDF")
    public ResponseEntity<ByteArrayResource> exportPdf(
            @ModelAttribute ReportFilterRequest filter,
            Authentication authentication,
            HttpServletRequest request) throws Exception {

        Map<String, Object> report = reportService.generateReportData(filter);
        String title = (String) report.get("title");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> data = (List<Map<String, Object>>) report.get("data");

        String name = settingService.getSetting("supermarket.name", "Smart Supermarket");
        String address = settingService.getSetting("supermarket.address", "Metro Hypermarket Plaza");

        byte[] bytes = exportService.generatePdfReport(title, data, name, address);
        String filename = generateFilename(filter.getReportType(), "pdf");

        auditLogService.logAction(null, authentication != null ? authentication.getName() : "User",
                "REPORT_EXPORTED", "REPORT", filter.getReportType(), "Exported " + filter.getReportType() + " report to PDF", request.getRemoteAddr());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .contentLength(bytes.length)
                .body(new ByteArrayResource(bytes));
    }

    // Specific product export aliases matching prompt
    @GetMapping("/products/export/csv")
    public ResponseEntity<ByteArrayResource> exportProductsCsv(Authentication authentication, HttpServletRequest request) {
        ReportFilterRequest filter = new ReportFilterRequest();
        filter.setReportType("INVENTORY");
        return exportCsv(filter, authentication, request);
    }

    @GetMapping("/products/export/excel")
    public ResponseEntity<ByteArrayResource> exportProductsExcel(Authentication authentication, HttpServletRequest request) throws IOException {
        ReportFilterRequest filter = new ReportFilterRequest();
        filter.setReportType("INVENTORY");
        return exportExcel(filter, authentication, request);
    }

    @GetMapping("/products/export/pdf")
    public ResponseEntity<ByteArrayResource> exportProductsPdf(Authentication authentication, HttpServletRequest request) throws Exception {
        ReportFilterRequest filter = new ReportFilterRequest();
        filter.setReportType("INVENTORY");
        return exportPdf(filter, authentication, request);
    }

    @GetMapping("/arrangement/export/excel")
    public ResponseEntity<ByteArrayResource> exportArrangementExcel(Authentication authentication, HttpServletRequest request) throws IOException {
        ReportFilterRequest filter = new ReportFilterRequest();
        filter.setReportType("ARRANGEMENT");
        return exportExcel(filter, authentication, request);
    }

    @GetMapping("/arrangement/export/pdf")
    public ResponseEntity<ByteArrayResource> exportArrangementPdf(Authentication authentication, HttpServletRequest request) throws Exception {
        ReportFilterRequest filter = new ReportFilterRequest();
        filter.setReportType("ARRANGEMENT");
        return exportPdf(filter, authentication, request);
    }

    private String generateFilename(String reportType, String ext) {
        String base = reportType != null ? reportType.toLowerCase().replace("_", "-") : "report";
        String dateStr = new SimpleDateFormat("yyyyMMdd-HHmmss").format(new Date());
        return "supermarket-" + base + "-" + dateStr + "." + ext;
    }
}
