package com.smartsupermarket.service;

import com.smartsupermarket.dto.BillRequest;
import com.smartsupermarket.dto.BillResponse;
import com.smartsupermarket.dto.ScanRequest;
import com.smartsupermarket.dto.ScanResponse;
import com.smartsupermarket.entity.*;
import com.smartsupermarket.exception.ResourceNotFoundException;
import com.smartsupermarket.repository.ArrangementItemRepository;
import com.smartsupermarket.repository.ProductRepository;
import com.smartsupermarket.repository.ProductScanRepository;
import com.smartsupermarket.repository.SalesDataRepository;
import com.smartsupermarket.repository.ShelfSlotRepository;
import com.smartsupermarket.repository.SystemSettingRepository;
import com.smartsupermarket.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class ScannerService {

    private final ProductRepository productRepository;
    private final ProductScanRepository productScanRepository;
    private final ShelfSlotRepository shelfSlotRepository;
    private final ArrangementItemRepository arrangementItemRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;
    private final SalesDataRepository salesDataRepository;
    private final SystemSettingRepository systemSettingRepository;

    public ScannerService(
            ProductRepository productRepository,
            ProductScanRepository productScanRepository,
            ShelfSlotRepository shelfSlotRepository,
            ArrangementItemRepository arrangementItemRepository,
            UserRepository userRepository,
            AuditLogService auditLogService,
            SalesDataRepository salesDataRepository,
            SystemSettingRepository systemSettingRepository) {
        this.productRepository = productRepository;
        this.productScanRepository = productScanRepository;
        this.shelfSlotRepository = shelfSlotRepository;
        this.arrangementItemRepository = arrangementItemRepository;
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
        this.salesDataRepository = salesDataRepository;
        this.systemSettingRepository = systemSettingRepository;
    }

    @Transactional
    public ScanResponse processScan(ScanRequest request, String username, String ipAddress) {
        String code = request.getCode().trim();
        Optional<Product> productOpt = productRepository.findByBarcode(code)
                .or(() -> productRepository.findByQrCode(code));

        User user = userRepository.findByUsernameIgnoreCase(username).orElse(null);

        if (productOpt.isEmpty()) {
            // Log unresolved scan
            ProductScan scan = new ProductScan(null, code, user, request.getScanType());
            productScanRepository.save(scan);

            ScanResponse notFound = new ScanResponse();
            notFound.setFound(false);
            notFound.setBarcode(code);
            notFound.setMessage("No product found matching barcode or QR: " + code);
            return notFound;
        }

        Product product = productOpt.get();

        // 1. Log scan in DB
        ProductScan scan = new ProductScan(product, code, user, request.getScanType());
        productScanRepository.save(scan);

        // 2. Audit log
        auditLogService.logAction(user, username, "BARCODE_SCANNED", "PRODUCT", product.getId().toString(),
                "Scanned barcode " + code + " (" + product.getProductName() + ") via " + request.getScanType(), ipAddress);

        // 3. Build response
        ScanResponse response = new ScanResponse();
        response.setFound(true);
        response.setMessage("Product identified successfully");
        response.setProductId(product.getId());
        response.setBarcode(product.getBarcode());
        response.setQrCode(product.getQrCode());
        response.setProductName(product.getProductName());
        response.setBrand(product.getBrand());
        if (product.getCategory() != null) {
            response.setCategoryName(product.getCategory().getCategoryName());
            response.setCategoryColor(product.getCategory().getColorCode());
            response.setCategoryPriority(product.getCategory().getPriority());
        }
        response.setCostPrice(product.getCostPrice());
        response.setSellingPrice(product.getSellingPrice());
        response.setProfit(product.getProfit());
        response.setStockQuantity(product.getStockQuantity());
        response.setPopularityScore(product.getPopularityScore());
        response.setExpiryDate(product.getExpiryDate());
        response.setImageUrl(product.getImageUrl());

        // Approximate priority score
        double pop = product.getPopularityScore() != null ? product.getPopularityScore() : 50.0;
        double catPri = product.getCategoryPriority() != null ? product.getCategoryPriority().doubleValue() : 50.0;
        double profitVal = product.getProfit() != null ? product.getProfit().doubleValue() : 85.0;
        double priorityScore = Math.round(((pop * 0.40) + (Math.min(100.0, (profitVal / 85.0) * 20.0) * 0.30) + (catPri * 0.30)) * 10.0) / 10.0;
        response.setPriorityScore(priorityScore);

        // Current assigned location
        Optional<ShelfSlot> currentSlotOpt = shelfSlotRepository.findByProductId(product.getId());
        if (currentSlotOpt.isPresent()) {
            ShelfSlot slot = currentSlotOpt.get();
            response.setCurrentSlotCode(slot.getSlotCode());
            response.setCurrentSlotVisibility(slot.getVisibilityScore());
            if (slot.getShelf() != null) {
                response.setCurrentShelfCode(slot.getShelf().getShelfCode());
                response.setCurrentShelfName(slot.getShelf().getShelfName());
            }
        }

        // Recommended location (from active arrangement or optimal category aisle)
        if (currentSlotOpt.isPresent()) {
            response.setRecommendedShelfCode(response.getCurrentShelfCode());
            response.setRecommendedSlotCode(response.getCurrentSlotCode());
            response.setRecommendationReason("Currently stationed at optimal slot " + response.getCurrentSlotCode() + " matching priority score " + priorityScore);
        } else {
            // Find best available slot matching product category priority
            ShelfSlot bestAvailable = shelfSlotRepository.findByActiveTrueOrderByVisibilityScoreDesc().stream()
                    .filter(s -> s.getCurrentProduct() == null)
                    .findFirst()
                    .orElse(null);

            if (bestAvailable != null) {
                response.setRecommendedSlotCode(bestAvailable.getSlotCode());
                if (bestAvailable.getShelf() != null) {
                    response.setRecommendedShelfCode(bestAvailable.getShelf().getShelfCode());
                }
                response.setRecommendationReason("Recommended placement at " + bestAvailable.getSlotCode() + " (Visibility: " + bestAvailable.getVisibilityScore() + ") for maximum product visibility.");
            } else {
                response.setRecommendationReason("All high-visibility slots are currently occupied. Suggested for secondary shelf replenishment.");
            }
        }

        return response;
    }

    /**
     * Generates a retail bill for scanned items, records sales data, deducts stock, and logs an audit entry.
     */
    @Transactional
    public BillResponse generateBill(BillRequest request, String username, String ipAddress) {
        User user = userRepository.findByUsernameIgnoreCase(username).orElse(null);

        // Merge duplicate product entries in the same bill request
        Map<Long, Integer> mergedQuantities = new LinkedHashMap<>();
        Map<Long, Product> productCache = new LinkedHashMap<>();

        for (BillRequest.BillItemRequest itemReq : request.getItems()) {
            Product product = resolveBillProduct(itemReq);
            int qty = itemReq.getQuantity() != null ? itemReq.getQuantity() : 1;
            if (qty <= 0) {
                throw new IllegalArgumentException("Quantity must be at least 1 for " + product.getProductName());
            }
            productCache.put(product.getId(), product);
            mergedQuantities.merge(product.getId(), qty, Integer::sum);
        }

        List<BillResponse.BillLineItem> lineItems = new ArrayList<>();
        BigDecimal grandTotal = BigDecimal.ZERO;
        int totalQuantity = 0;
        LocalDate today = LocalDate.now();

        for (Map.Entry<Long, Integer> entry : mergedQuantities.entrySet()) {
            Product product = productCache.get(entry.getKey());
            int qty = entry.getValue();
            int currentStock = product.getStockQuantity() != null ? product.getStockQuantity() : 0;

            if (currentStock < qty) {
                throw new IllegalArgumentException(String.format(
                        "Insufficient stock for '%s' (available: %d, requested: %d)",
                        product.getProductName(), currentStock, qty));
            }

            BigDecimal unitPrice = product.getSellingPrice() != null ? product.getSellingPrice() : BigDecimal.ZERO;
            BigDecimal costPrice = product.getCostPrice() != null ? product.getCostPrice() : BigDecimal.ZERO;
            BigDecimal unitProfit = unitPrice.subtract(costPrice);
            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(qty));
            BigDecimal profitGenerated = unitProfit.multiply(BigDecimal.valueOf(qty));

            product.setStockQuantity(currentStock - qty);
            productRepository.save(product);

            salesDataRepository.save(new SalesData(product, qty, today, lineTotal, profitGenerated));

            BillResponse.BillLineItem line = new BillResponse.BillLineItem();
            line.setProductId(product.getId());
            line.setBarcode(product.getBarcode());
            line.setProductName(product.getProductName());
            line.setCategoryName(product.getCategory() != null ? product.getCategory().getCategoryName() : "General");
            line.setQuantity(qty);
            line.setUnitPrice(unitPrice);
            line.setLineTotal(lineTotal);
            line.setRemainingStock(product.getStockQuantity());
            lineItems.add(line);

            grandTotal = grandTotal.add(lineTotal);
            totalQuantity += qty;
        }

        LocalDateTime now = LocalDateTime.now();
        String billNumber = String.format("BILL-%s-%04d",
                now.format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")),
                ThreadLocalRandom.current().nextInt(1000, 10000));

        String storeName = systemSettingRepository.findBySettingKey("supermarket.name")
                .map(SystemSetting::getSettingValue)
                .orElse("Smart Supermarket & Retail Mart");
        String storeAddress = systemSettingRepository.findBySettingKey("supermarket.address")
                .map(SystemSetting::getSettingValue)
                .orElse("100 Metro Hypermarket Plaza, Retail Boulevard");

        String cashierName = user != null && user.getFullName() != null ? user.getFullName() : username;

        auditLogService.logAction(
                user,
                username,
                "BILL_GENERATED",
                "BILL",
                billNumber,
                String.format("Generated bill %s for %d item(s) (%d units), total ₹%.2f",
                        billNumber, lineItems.size(), totalQuantity, grandTotal.doubleValue()),
                ipAddress
        );

        BillResponse response = new BillResponse();
        response.setBillNumber(billNumber);
        response.setGeneratedAt(now);
        response.setCashierName(cashierName);
        response.setStoreName(storeName);
        response.setStoreAddress(storeAddress);
        response.setItems(lineItems);
        response.setTotalItems(lineItems.size());
        response.setTotalQuantity(totalQuantity);
        response.setTotalAmount(grandTotal);
        return response;
    }

    private Product resolveBillProduct(BillRequest.BillItemRequest itemReq) {
        if (itemReq.getProductId() != null) {
            return productRepository.findById(itemReq.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + itemReq.getProductId()));
        }
        if (itemReq.getBarcode() != null && !itemReq.getBarcode().isBlank()) {
            String code = itemReq.getBarcode().trim();
            return productRepository.findByBarcode(code)
                    .or(() -> productRepository.findByQrCode(code))
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found with barcode: " + code));
        }
        throw new IllegalArgumentException("Product ID or barcode is required for billing");
    }
}
