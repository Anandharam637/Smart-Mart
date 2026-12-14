package com.smartsupermarket.service;

import com.smartsupermarket.dto.ReportFilterRequest;
import com.smartsupermarket.entity.*;
import com.smartsupermarket.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

@Service
public class ReportService {

    private final ProductRepository productRepository;
    private final ShelfRepository shelfRepository;
    private final ShelfSlotRepository shelfSlotRepository;
    private final ArrangementRepository arrangementRepository;
    private final ArrangementItemRepository arrangementItemRepository;
    private final SalesDataRepository salesDataRepository;
    private final AuditLogRepository auditLogRepository;

    public ReportService(
            ProductRepository productRepository,
            ShelfRepository shelfRepository,
            ShelfSlotRepository shelfSlotRepository,
            ArrangementRepository arrangementRepository,
            ArrangementItemRepository arrangementItemRepository,
            SalesDataRepository salesDataRepository,
            AuditLogRepository auditLogRepository) {
        this.productRepository = productRepository;
        this.shelfRepository = shelfRepository;
        this.shelfSlotRepository = shelfSlotRepository;
        this.arrangementRepository = arrangementRepository;
        this.arrangementItemRepository = arrangementItemRepository;
        this.salesDataRepository = salesDataRepository;
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> generateReportData(ReportFilterRequest filter) {
        String type = filter.getReportType() != null ? filter.getReportType().toUpperCase() : "INVENTORY";
        Map<String, Object> result = new HashMap<>();
        result.put("reportType", type);
        result.put("generatedAt", new Date());

        switch (type) {
            case "SHELF_UTILIZATION":
                result.put("title", "Shelf & Slot Utilization Report");
                result.put("data", getShelfUtilizationReportData(filter));
                break;
            case "ARRANGEMENT":
                result.put("title", "Smart Shelf Arrangement Plan Report");
                result.put("data", getArrangementReportData(filter));
                break;
            case "SALES":
                result.put("title", "Sales & Profitability Performance Report");
                result.put("data", getSalesReportData(filter));
                break;
            case "EXPIRY":
                result.put("title", "Expiry & Shelf-Life Urgency Report");
                result.put("data", getExpiryReportData(filter));
                break;
            case "AUDIT":
                result.put("title", "System Activity & Audit Trail Report");
                result.put("data", getAuditReportData(filter));
                break;
            case "INVENTORY":
            default:
                result.put("title", "Product Inventory & Stock Status Report");
                result.put("data", getInventoryReportData(filter));
                break;
        }

        return result;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getInventoryReportData(ReportFilterRequest filter) {
        List<Product> products;
        if (filter.getCategoryId() != null) {
            products = productRepository.findByCategoryIdAndActiveTrue(filter.getCategoryId());
        } else {
            products = productRepository.findByActiveTrue();
        }

        // Apply stock filter
        if ("LOW_STOCK".equalsIgnoreCase(filter.getStockStatus())) {
            products.removeIf(p -> p.getStockQuantity() > 15);
        } else if ("OUT_OF_STOCK".equalsIgnoreCase(filter.getStockStatus())) {
            products.removeIf(p -> p.getStockQuantity() > 0);
        }

        List<Map<String, Object>> rows = new ArrayList<>();
        for (Product p : products) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("Barcode", p.getBarcode());
            map.put("Product Name", p.getProductName());
            map.put("Category", p.getCategory() != null ? p.getCategory().getCategoryName() : "N/A");
            map.put("Brand", p.getBrand() != null ? p.getBrand() : "-");
            map.put("Cost Price (INR)", p.getCostPrice());
            map.put("Selling Price (INR)", p.getSellingPrice());
            map.put("Profit Margin (INR)", p.getProfit());
            map.put("Stock Qty", p.getStockQuantity());
            map.put("Popularity (0-100)", p.getPopularityScore());
            map.put("Expiry Date", p.getExpiryDate() != null ? p.getExpiryDate().toString() : "N/A");
            map.put("Status", p.getStockQuantity() <= 15 ? "LOW STOCK" : "NORMAL");
            rows.add(map);
        }
        return rows;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getShelfUtilizationReportData(ReportFilterRequest filter) {
        List<Shelf> shelves = shelfRepository.findAll();
        List<Map<String, Object>> rows = new ArrayList<>();

        for (Shelf shelf : shelves) {
            List<ShelfSlot> slots = shelfSlotRepository.findByShelfIdAndActiveTrueOrderByRowNumberAscColumnNumberAsc(shelf.getId());
            long occupied = slots.stream().filter(s -> s.getCurrentProduct() != null).count();
            double pct = slots.size() > 0 ? Math.round(((double) occupied / slots.size()) * 1000.0) / 10.0 : 0.0;

            Map<String, Object> map = new LinkedHashMap<>();
            map.put("Shelf Code", shelf.getShelfCode());
            map.put("Shelf Name", shelf.getShelfName());
            map.put("Aisle", shelf.getAisle());
            map.put("Section", shelf.getSection());
            map.put("Total Slots", shelf.getTotalSlots());
            map.put("Occupied Slots", occupied);
            map.put("Available Slots", Math.max(0, shelf.getTotalSlots() - occupied));
            map.put("Utilization %", pct + "%");
            map.put("Dimensions (W x H)", shelf.getWidth() + "cm x " + shelf.getHeight() + "cm");
            rows.add(map);
        }
        return rows;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getArrangementReportData(ReportFilterRequest filter) {
        Arrangement arrangement = arrangementRepository.findFirstByStatusOrderByCreatedAtDesc("ACTIVE")
                .or(() -> arrangementRepository.findAllByOrderByCreatedAtDesc().stream().findFirst())
                .orElse(null);

        if (arrangement == null) {
            return Collections.emptyList();
        }

        List<ArrangementItem> items = arrangementItemRepository.findByArrangementIdOrderByPositionIndexAsc(arrangement.getId());
        List<Map<String, Object>> rows = new ArrayList<>();

        for (ArrangementItem item : items) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("Position", item.getPositionIndex());
            map.put("Product Name", item.getProduct().getProductName());
            map.put("Barcode", item.getProduct().getBarcode());
            map.put("Category", item.getProduct().getCategory() != null ? item.getProduct().getCategory().getCategoryName() : "N/A");
            map.put("Shelf Code", item.getShelf() != null ? item.getShelf().getShelfCode() : "N/A");
            map.put("Shelf Name", item.getShelf() != null ? item.getShelf().getShelfName() : "N/A");
            map.put("Slot Code", item.getSlot() != null ? item.getSlot().getSlotCode() : "N/A");
            map.put("Priority Score", item.getPriorityScore());
            map.put("Slot Visibility", item.getSlotVisibilityScore());
            map.put("Match Score", item.getAssignmentScore());
            map.put("Placement Reason", item.getPlacementReason());
            rows.add(map);
        }
        return rows;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getSalesReportData(ReportFilterRequest filter) {
        LocalDate start = filter.getStartDate() != null ? filter.getStartDate() : LocalDate.now().minusDays(30);
        LocalDate end = filter.getEndDate() != null ? filter.getEndDate() : LocalDate.now();

        List<SalesData> sales = salesDataRepository.findByDateRange(start, end);
        List<Map<String, Object>> rows = new ArrayList<>();

        for (SalesData s : sales) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("Date", s.getSalesDate().toString());
            map.put("Product Name", s.getProduct().getProductName());
            map.put("Barcode", s.getProduct().getBarcode());
            map.put("Category", s.getProduct().getCategory() != null ? s.getProduct().getCategory().getCategoryName() : "N/A");
            map.put("Units Sold", s.getQuantitySold());
            map.put("Revenue (INR)", s.getRevenue());
            map.put("Profit Generated (INR)", s.getProfitGenerated());
            rows.add(map);
        }
        return rows;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getExpiryReportData(ReportFilterRequest filter) {
        LocalDate threshold = LocalDate.now().plusDays(30);
        List<Product> expiringProducts = productRepository.findExpiringSoonProducts(threshold);
        List<Map<String, Object>> rows = new ArrayList<>();

        for (Product p : expiringProducts) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("Barcode", p.getBarcode());
            map.put("Product Name", p.getProductName());
            map.put("Category", p.getCategory() != null ? p.getCategory().getCategoryName() : "N/A");
            map.put("Expiry Date", p.getExpiryDate().toString());
            long days = java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), p.getExpiryDate());
            map.put("Days Remaining", Math.max(0, days));
            map.put("Stock in Store", p.getStockQuantity());
            map.put("Urgency Status", days <= 7 ? "CRITICAL (Action Required)" : "WARNING");
            rows.add(map);
        }
        return rows;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getAuditReportData(ReportFilterRequest filter) {
        List<AuditLog> logs = auditLogRepository.findTop10ByOrderByTimestampDesc();
        List<Map<String, Object>> rows = new ArrayList<>();

        for (AuditLog log : logs) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("Timestamp", log.getTimestamp().toString());
            map.put("User", log.getUsername() != null ? log.getUsername() : "System");
            map.put("Action", log.getAction());
            map.put("Entity Type", log.getEntityType());
            map.put("Entity ID", log.getEntityId() != null ? log.getEntityId() : "-");
            map.put("Description", log.getDescription());
            map.put("IP Address", log.getIpAddress());
            rows.add(map);
        }
        return rows;
    }
}
