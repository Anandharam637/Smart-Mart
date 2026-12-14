package com.smartsupermarket.service;

import com.smartsupermarket.dto.ProductRequest;
import com.smartsupermarket.dto.ProductResponse;
import com.smartsupermarket.entity.Category;
import com.smartsupermarket.entity.Product;
import com.smartsupermarket.entity.ShelfSlot;
import com.smartsupermarket.exception.DuplicateBarcodeException;
import com.smartsupermarket.exception.ResourceNotFoundException;
import com.smartsupermarket.repository.CategoryRepository;
import com.smartsupermarket.repository.ProductRepository;
import com.smartsupermarket.repository.ShelfSlotRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ShelfSlotRepository shelfSlotRepository;
    private final AuditLogService auditLogService;

    public ProductService(
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            ShelfSlotRepository shelfSlotRepository,
            AuditLogService auditLogService) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.shelfSlotRepository = shelfSlotRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> getProductsWithFilters(
            String keyword,
            Long categoryId,
            Boolean lowStock,
            Boolean expiringSoon,
            Integer stockThreshold,
            Integer expiryDays,
            Pageable pageable) {

        int threshold = stockThreshold != null ? stockThreshold : 15;
        LocalDate expiryDateThreshold = LocalDate.now().plusDays(expiryDays != null ? expiryDays : 7);

        Page<Product> productPage = productRepository.findWithFilters(
                keyword != null && !keyword.isBlank() ? keyword.trim().toLowerCase() : "",
                categoryId,
                lowStock,
                threshold,
                expiringSoon,
                expiryDateThreshold,
                pageable
        );

        return productPage.map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getAllActiveProducts() {
        return productRepository.findByActiveTrue().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        return toResponse(product);
    }

    @Transactional(readOnly = true)
    public ProductResponse getProductByBarcode(String barcode) {
        Product product = productRepository.findByBarcode(barcode)
                .or(() -> productRepository.findByQrCode(barcode))
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with barcode / QR: " + barcode));
        return toResponse(product);
    }

    @Transactional
    public ProductResponse createProduct(ProductRequest request, String username, String ipAddress) {
        if (productRepository.existsByBarcode(request.getBarcode())) {
            throw new DuplicateBarcodeException("Product with barcode '" + request.getBarcode() + "' already exists");
        }

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.getCategoryId()));

        Product product = new Product();
        product.setBarcode(request.getBarcode());
        product.setQrCode(request.getQrCode() != null ? request.getQrCode() : "QR-" + request.getBarcode());
        product.setProductName(request.getProductName());
        product.setDescription(request.getDescription());
        product.setCategory(category);
        product.setBrand(request.getBrand());
        product.setCostPrice(request.getCostPrice());
        product.setSellingPrice(request.getSellingPrice());
        product.setStockQuantity(request.getStockQuantity());
        product.setPopularityScore(request.getPopularityScore() != null ? request.getPopularityScore() : 50.0);
        product.setCategoryPriority(request.getCategoryPriority() != null ? request.getCategoryPriority() : category.getPriority());
        product.setExpiryDate(request.getExpiryDate());
        product.setImageUrl(request.getImageUrl());
        product.setActive(request.getActive() != null ? request.getActive() : true);

        Product saved = productRepository.save(product);

        auditLogService.logAction(null, username, "PRODUCT_CREATED", "PRODUCT", saved.getId().toString(),
                "Created product: " + saved.getProductName() + " (Barcode: " + saved.getBarcode() + ")", ipAddress);

        return toResponse(saved);
    }

    @Transactional
    public ProductResponse updateProduct(Long id, ProductRequest request, String username, String ipAddress) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        if (!product.getBarcode().equals(request.getBarcode()) && productRepository.existsByBarcode(request.getBarcode())) {
            throw new DuplicateBarcodeException("Another product already uses barcode '" + request.getBarcode() + "'");
        }

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.getCategoryId()));

        product.setBarcode(request.getBarcode());
        product.setQrCode(request.getQrCode());
        product.setProductName(request.getProductName());
        product.setDescription(request.getDescription());
        product.setCategory(category);
        product.setBrand(request.getBrand());
        product.setCostPrice(request.getCostPrice());
        product.setSellingPrice(request.getSellingPrice());
        product.setStockQuantity(request.getStockQuantity());
        product.setPopularityScore(request.getPopularityScore());
        product.setCategoryPriority(request.getCategoryPriority() != null ? request.getCategoryPriority() : category.getPriority());
        product.setExpiryDate(request.getExpiryDate());
        product.setImageUrl(request.getImageUrl());
        if (request.getActive() != null) {
            product.setActive(request.getActive());
        }

        Product updated = productRepository.save(product);

        auditLogService.logAction(null, username, "PRODUCT_UPDATED", "PRODUCT", updated.getId().toString(),
                "Updated product: " + updated.getProductName() + " (Stock: " + updated.getStockQuantity() + ")", ipAddress);

        return toResponse(updated);
    }

    @Transactional
    public void deleteProduct(Long id, String username, String ipAddress) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        // Soft delete / deactivate
        product.setActive(false);
        productRepository.save(product);

        // Remove from shelf slots if assigned
        List<ShelfSlot> slots = shelfSlotRepository.findByCurrentProductId(id);
        for (ShelfSlot slot : slots) {
            slot.setCurrentProduct(null);
            shelfSlotRepository.save(slot);
        }

        auditLogService.logAction(null, username, "PRODUCT_DEACTIVATED", "PRODUCT", id.toString(),
                "Deactivated product: " + product.getProductName(), ipAddress);
    }

    public ProductResponse toResponse(Product product) {
        ProductResponse response = new ProductResponse();
        response.setId(product.getId());
        response.setBarcode(product.getBarcode());
        response.setQrCode(product.getQrCode());
        response.setProductName(product.getProductName());
        response.setDescription(product.getDescription());
        if (product.getCategory() != null) {
            response.setCategoryId(product.getCategory().getId());
            response.setCategoryName(product.getCategory().getCategoryName());
            response.setCategoryColor(product.getCategory().getColorCode());
        }
        response.setBrand(product.getBrand());
        response.setCostPrice(product.getCostPrice());
        response.setSellingPrice(product.getSellingPrice());
        response.setProfit(product.getProfit());
        response.setStockQuantity(product.getStockQuantity());
        response.setPopularityScore(product.getPopularityScore());
        response.setCategoryPriority(product.getCategoryPriority());
        response.setExpiryDate(product.getExpiryDate());
        response.setImageUrl(product.getImageUrl());
        response.setActive(product.getActive());
        response.setCreatedAt(product.getCreatedAt());

        // Approximate priority score: (Pop * 0.4) + (Profit% * 0.3) + (CatPri * 0.3)
        double pop = product.getPopularityScore() != null ? product.getPopularityScore() : 50.0;
        double catPri = product.getCategoryPriority() != null ? product.getCategoryPriority().doubleValue() : 50.0;
        double profitVal = product.getProfit() != null ? product.getProfit().doubleValue() : 85.0;
        double approxScore = Math.round(((pop * 0.40) + (Math.min(100.0, (profitVal / 85.0) * 20.0) * 0.30) + (catPri * 0.30)) * 10.0) / 10.0;
        response.setCalculatedPriorityScore(approxScore);

        // Fetch current shelf location if assigned
        Optional<ShelfSlot> slotOpt = shelfSlotRepository.findByProductId(product.getId());
        if (slotOpt.isPresent()) {
            ShelfSlot slot = slotOpt.get();
            response.setCurrentSlotCode(slot.getSlotCode());
            if (slot.getShelf() != null) {
                response.setCurrentShelfCode(slot.getShelf().getShelfCode());
            }
        }

        return response;
    }
}
