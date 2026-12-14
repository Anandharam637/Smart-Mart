package com.smartsupermarket.service;

import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

@Service
public class ReportExportService {

    // ==========================================
    // 1. CSV EXPORT
    // ==========================================
    public byte[] generateCsvReport(List<Map<String, Object>> data) {
        if (data == null || data.isEmpty()) {
            return "No data available for export\n".getBytes();
        }

        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);

        // Header Row
        Set<String> headers = data.get(0).keySet();
        pw.println(String.join(",", headers.stream().map(this::escapeCsv).toList()));

        // Data Rows
        for (Map<String, Object> row : data) {
            List<String> values = new ArrayList<>();
            for (String header : headers) {
                Object val = row.get(header);
                values.add(escapeCsv(val != null ? val.toString() : ""));
            }
            pw.println(String.join(",", values));
        }

        pw.flush();
        return sw.toString().getBytes();
    }

    private String escapeCsv(String val) {
        if (val == null) return "";
        if (val.contains(",") || val.contains("\"") || val.contains("\n") || val.contains("\r")) {
            return "\"" + val.replace("\"", "\"\"") + "\"";
        }
        return val;
    }

    // ==========================================
    // 2. EXCEL (.XLSX) EXPORT (Apache POI)
    // ==========================================
    public byte[] generateExcelReport(String title, List<Map<String, Object>> data) throws IOException {
        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            XSSFSheet sheet = workbook.createSheet("Supermarket Report");

            // Fonts & Styles
            XSSFFont titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 16);
            titleFont.setColor(IndexedColors.DARK_BLUE.getIndex());

            XSSFCellStyle titleStyle = workbook.createCellStyle();
            titleStyle.setFont(titleFont);

            XSSFFont headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 11);
            headerFont.setColor(IndexedColors.WHITE.getIndex());

            XSSFCellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.ROYAL_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);

            XSSFCellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);

            // Title Row
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("SMART SUPERMARKET SYSTEM — " + title.toUpperCase());
            titleCell.setCellStyle(titleStyle);

            // Meta info row
            Row metaRow = sheet.createRow(1);
            Cell metaCell = metaRow.createCell(0);
            metaCell.setCellValue("Generated on: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()) + " | Total Records: " + (data != null ? data.size() : 0));

            int rowIdx = 3;

            if (data != null && !data.isEmpty()) {
                Set<String> headers = data.get(0).keySet();

                // Header row
                Row headerRow = sheet.createRow(rowIdx++);
                int colIdx = 0;
                for (String header : headers) {
                    Cell cell = headerRow.createCell(colIdx++);
                    cell.setCellValue(header);
                    cell.setCellStyle(headerStyle);
                }

                // Data rows
                for (Map<String, Object> record : data) {
                    Row dataRow = sheet.createRow(rowIdx++);
                    colIdx = 0;
                    for (String header : headers) {
                        Cell cell = dataRow.createCell(colIdx++);
                        Object val = record.get(header);
                        if (val instanceof Number) {
                            cell.setCellValue(((Number) val).doubleValue());
                        } else {
                            cell.setCellValue(val != null ? val.toString() : "");
                        }
                        cell.setCellStyle(dataStyle);
                    }
                }

                // Auto-size columns
                for (int i = 0; i < headers.size(); i++) {
                    sheet.autoSizeColumn(i);
                    sheet.setColumnWidth(i, Math.max(sheet.getColumnWidth(i), 3500));
                }
            }

            workbook.write(out);
            return out.toByteArray();
        }
    }

    // ==========================================
    // 3. PDF EXPORT (OpenPDF)
    // ==========================================
    public byte[] generatePdfReport(String title, List<Map<String, Object>> data, String supermarketName, String address) throws DocumentException {
        Document document = new Document(PageSize.A4.rotate(), 20, 20, 30, 30);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        PdfWriter.getInstance(document, out);
        document.open();

        // Fonts
        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, new Color(30, 58, 138));
        Font subtitleFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.DARK_GRAY);
        Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);
        Font cellFont = FontFactory.getFont(FontFactory.HELVETICA, 8, Color.BLACK);

        // Header Section
        Paragraph header = new Paragraph(supermarketName != null ? supermarketName : "SMART SUPERMARKET PRODUCT SYSTEM", titleFont);
        header.setAlignment(Element.ALIGN_CENTER);
        document.add(header);

        Paragraph reportTitle = new Paragraph("OFFICIAL REPORT: " + title.toUpperCase(), FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13, new Color(79, 70, 229)));
        reportTitle.setAlignment(Element.ALIGN_CENTER);
        document.add(reportTitle);

        Paragraph meta = new Paragraph(String.format("Generated: %s | Location: %s",
                new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()),
                address != null ? address : "Metro Hypermarket Plaza"), subtitleFont);
        meta.setAlignment(Element.ALIGN_CENTER);
        meta.setSpacingAfter(15);
        document.add(meta);

        if (data == null || data.isEmpty()) {
            document.add(new Paragraph("No records found for this report query.", subtitleFont));
            document.close();
            return out.toByteArray();
        }

        Set<String> headers = data.get(0).keySet();
        PdfPTable table = new PdfPTable(headers.size());
        table.setWidthPercentage(100);
        table.setSpacingBefore(10f);

        // Table Header
        for (String colName : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(colName, headerFont));
            cell.setBackgroundColor(new Color(59, 130, 246));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setPadding(6);
            table.addCell(cell);
        }

        // Table Data
        boolean alternate = false;
        Color altColor = new Color(243, 244, 246);
        for (Map<String, Object> record : data) {
            for (String colName : headers) {
                Object val = record.get(colName);
                PdfPCell cell = new PdfPCell(new Phrase(val != null ? val.toString() : "", cellFont));
                if (alternate) {
                    cell.setBackgroundColor(altColor);
                }
                cell.setPadding(5);
                table.addCell(cell);
            }
            alternate = !alternate;
        }

        document.add(table);

        // Summary footer
        Paragraph footer = new Paragraph("\n* End of Report — Total records processed: " + data.size() + " *",
                FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 8, Color.GRAY));
        footer.setAlignment(Element.ALIGN_RIGHT);
        document.add(footer);

        document.close();
        return out.toByteArray();
    }
}
