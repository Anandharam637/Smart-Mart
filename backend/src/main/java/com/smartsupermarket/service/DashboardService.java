package com.smartsupermarket.service;

import com.smartsupermarket.dto.DashboardSummaryResponse;
import com.smartsupermarket.dto.ProductResponse;
import com.smartsupermarket.entity.AuditLog;
import com.smartsupermarket.entity.Category;
import com.smartsupermarket.entity.Product;
import com.smartsupermarket.entity.ProductScan;
import com.smartsupermarket.repository.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ShelfRepository shelfRepository;
    private final ShelfSlotRepository shelfSlotRepository;
    private final ProductScanRepository productScanRepository;
    private final AuditLogRepository auditLogRepository;
    private final ProductService productService;

    public DashboardService(
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            ShelfRepository shelfRepository,
            ShelfSlotRepository shelfSlotRepository,
            ProductScanRepository productScanRepository,
            AuditLogRepository auditLogRepository,
            ProductService productService) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.shelfRepository = shelfRepository;
        this.shelfSlotRepository = shelfSlotRepository;
        this.productScanRepository = productScanRepository;
        this.auditLogRepository = auditLogRepository;
        this.productService = productService;
    }

    @Transactional(readOnly = true)
    public DashboardSummaryResponse getDashboardSummary() {
        DashboardSummaryResponse response = new DashboardSummaryResponse();

        // 1. Core KPIs
        long totalProducts = productRepository.count();
        long totalCategories = categoryRepository.count();
        long totalShelves = shelfRepository.count();
        long totalSlots = shelfSlotRepository.countTotalActiveSlots();
        long occupiedSlots = shelfSlotRepository.countOccupiedSlots();
        long availableSlots = Math.max(0, totalSlots - occupiedSlots);
        double utilization = totalSlots > 0 ? Math.round(((double) occupiedSlots / totalSlots) * 1000.0) / 10.0 : 0.0;

        response.setTotalProducts(totalProducts);
        response.setTotalCategories(totalCategories);
        response.setTotalShelves(totalShelves);
        response.setTotalSlots(totalSlots);
        response.setOccupiedSlots(occupiedSlots);
        response.setAvailableSlots(availableSlots);
        response.setShelfUtilizationPercentage(utilization);

        // 2. Alerts & Priority counts
        List<Product> lowStock = productRepository.findLowStockProducts(15);
        List<Product> expiringSoon = productRepository.findExpiringSoonProducts(LocalDate.now().plusDays(7));
        List<Product> allProducts = productRepository.findByActiveTrue();

        long highPriCount = allProducts.stream()
                .filter(p -> p.getPopularityScore() != null && p.getPopularityScore() >= 85.0)
                .count();

        response.setLowStockCount((long) lowStock.size());
        response.setExpiringSoonCount((long) expiringSoon.size());
        response.setHighPriorityCount(highPriCount);

        response.setLowStockProducts(lowStock.stream().limit(6).map(productService::toResponse).collect(Collectors.toList()));
        response.setExpiringSoonProducts(expiringSoon.stream().limit(6).map(productService::toResponse).collect(Collectors.toList()));

        // 3. Top Products
        List<Product> topPop = productRepository.findTopPopularProducts(PageRequest.of(0, 5));
        List<Product> topProf = productRepository.findTopProfitableProducts(PageRequest.of(0, 5));
        response.setTopPopularProducts(topPop.stream().map(productService::toResponse).collect(Collectors.toList()));
        response.setTopProfitableProducts(topProf.stream().map(productService::toResponse).collect(Collectors.toList()));

        // 4. Category Distribution
        List<Object[]> catCounts = productRepository.countProductsByCategory();
        List<Category> allCategories = categoryRepository.findAll();
        Map<String, String> catColorMap = allCategories.stream()
                .collect(Collectors.toMap(Category::getCategoryName, Category::getColorCode, (a, b) -> a));

        List<Map<String, Object>> catDist = new ArrayList<>();
        for (Object[] row : catCounts) {
            String name = (String) row[0];
            long count = row[1] instanceof Number ? ((Number) row[1]).longValue() : 0L;
            Map<String, Object> item = new HashMap<>();
            item.put("name", name);
            item.put("value", count);
            item.put("color", catColorMap.getOrDefault(name, "#4f46e5"));
            catDist.add(item);
        }
        response.setCategoryDistribution(catDist);

        // 5. Shelf Utilization
        List<Object[]> shelfStats = shelfSlotRepository.getShelfUtilizationStats();
        List<Map<String, Object>> shelfList = new ArrayList<>();
        for (Object[] row : shelfStats) {
            String shelfName = (String) row[0];
            long total = row[1] instanceof Number ? ((Number) row[1]).longValue() : 0L;
            long occ = row[2] instanceof Number ? ((Number) row[2]).longValue() : 0L;
            double pct = total > 0 ? Math.round(((double) occ / total) * 1000.0) / 10.0 : 0.0;

            Map<String, Object> item = new HashMap<>();
            item.put("shelfName", shelfName);
            item.put("totalSlots", total);
            item.put("occupiedSlots", occ);
            item.put("utilization", pct);
            shelfList.add(item);
        }
        response.setShelfUtilization(shelfList);

        // 6. Priority Distribution
        long high = allProducts.stream().filter(p -> p.getPopularityScore() != null && p.getPopularityScore() >= 80.0).count();
        long med = allProducts.stream().filter(p -> p.getPopularityScore() != null && p.getPopularityScore() >= 60.0 && p.getPopularityScore() < 80.0).count();
        long low = allProducts.stream().filter(p -> p.getPopularityScore() == null || p.getPopularityScore() < 60.0).count();

        List<Map<String, Object>> priDist = new ArrayList<>();
        priDist.add(Map.of("name", "High Priority (80-100)", "count", high, "color", "#10b981"));
        priDist.add(Map.of("name", "Medium Priority (60-79)", "count", med, "color", "#f59e0b"));
        priDist.add(Map.of("name", "Standard Priority (<60)", "count", low, "color", "#64748b"));
        response.setPriorityDistribution(priDist);

        // 7. Recent Scans & Audits
        List<ProductScan> recentScans = productScanRepository.findAllByOrderByScannedAtDesc(PageRequest.of(0, 5));
        List<Map<String, Object>> scanItems = new ArrayList<>();
        for (ProductScan scan : recentScans) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", scan.getId());
            map.put("barcode", scan.getBarcode());
            map.put("productName", scan.getProduct() != null ? scan.getProduct().getProductName() : "Unregistered Barcode");
            map.put("scanType", scan.getScanType());
            map.put("scannedBy", scan.getScannedBy() != null ? scan.getScannedBy().getUsername() : "Staff");
            map.put("scannedAt", scan.getScannedAt());
            scanItems.add(map);
        }
        response.setRecentScans(scanItems);

        List<AuditLog> audits = auditLogRepository.findTop10ByOrderByTimestampDesc();
        List<Map<String, Object>> auditItems = new ArrayList<>();
        for (AuditLog log : audits.stream().limit(5).collect(Collectors.toList())) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", log.getId());
            map.put("action", log.getAction());
            map.put("entityType", log.getEntityType());
            map.put("description", log.getDescription());
            map.put("username", log.getUsername());
            map.put("timestamp", log.getTimestamp());
            auditItems.add(map);
        }
        response.setRecentAudits(auditItems);

        return response;
    }
}
