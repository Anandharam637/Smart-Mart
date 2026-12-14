package com.smartsupermarket.service;

import com.smartsupermarket.algorithm.ArrangementAlgorithmEngine;
import com.smartsupermarket.algorithm.ArrangementAlgorithmEngine.AssignmentResult;
import com.smartsupermarket.algorithm.ProductScoringFactors;
import com.smartsupermarket.dto.ArrangementGenerateRequest;
import com.smartsupermarket.dto.ArrangementItemDto;
import com.smartsupermarket.dto.ArrangementResponse;
import com.smartsupermarket.dto.ArrangementUpdateRequest;
import com.smartsupermarket.entity.*;
import com.smartsupermarket.exception.InvalidArrangementException;
import com.smartsupermarket.exception.ResourceNotFoundException;
import com.smartsupermarket.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ArrangementService {

    private final ArrangementRepository arrangementRepository;
    private final ArrangementItemRepository arrangementItemRepository;
    private final ProductRepository productRepository;
    private final ShelfSlotRepository shelfSlotRepository;
    private final SalesDataRepository salesDataRepository;
    private final UserRepository userRepository;
    private final ArrangementAlgorithmEngine algorithmEngine;
    private final AuditLogService auditLogService;

    public ArrangementService(
            ArrangementRepository arrangementRepository,
            ArrangementItemRepository arrangementItemRepository,
            ProductRepository productRepository,
            ShelfSlotRepository shelfSlotRepository,
            SalesDataRepository salesDataRepository,
            UserRepository userRepository,
            ArrangementAlgorithmEngine algorithmEngine,
            AuditLogService auditLogService) {
        this.arrangementRepository = arrangementRepository;
        this.arrangementItemRepository = arrangementItemRepository;
        this.productRepository = productRepository;
        this.shelfSlotRepository = shelfSlotRepository;
        this.salesDataRepository = salesDataRepository;
        this.userRepository = userRepository;
        this.algorithmEngine = algorithmEngine;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public ArrangementResponse generateSmartArrangement(ArrangementGenerateRequest request, String username, String ipAddress) {
        if (!request.isWeightsTotal100()) {
            throw new InvalidArrangementException("Arrangement factor weights must sum up to exactly 100%");
        }

        List<Product> products = productRepository.findByActiveTrue();
        if (products.isEmpty()) {
            throw new InvalidArrangementException("No active products available for arrangement calculation");
        }

        List<ShelfSlot> slots = shelfSlotRepository.findByActiveTrueOrderByVisibilityScoreDesc();
        if (slots.isEmpty()) {
            throw new InvalidArrangementException("No active shelf slots found in the supermarket");
        }

        // Fetch recent sales volume map
        LocalDate thirtyDaysAgo = LocalDate.now().minusDays(30);
        Map<Long, Integer> recentSalesMap = new HashMap<>();
        for (Product p : products) {
            Integer vol = salesDataRepository.getRecentSalesVolume(p.getId(), thirtyDaysAgo);
            recentSalesMap.put(p.getId(), vol != null ? vol : 10);
        }

        // 1. Calculate Priority Scores
        List<ProductScoringFactors> scoredProducts = algorithmEngine.calculateProductScores(
                products,
                request.getAlgorithmType(),
                request.getPopularityWeight(),
                request.getProfitWeight(),
                request.getCategoryWeight(),
                request.getDemandWeight(),
                request.getExpiryWeight(),
                recentSalesMap
        );

        // 2. Map Products to Shelf Slots
        List<AssignmentResult> assignmentResults = algorithmEngine.matchProductsToSlots(
                scoredProducts,
                slots,
                request.getAlgorithmType()
        );

        // 3. Persist Arrangement entity
        User creator = userRepository.findByUsername(username).orElse(null);

        // Archive previous ACTIVE arrangements
        List<Arrangement> activeArrangements = arrangementRepository.findAll();
        for (Arrangement a : activeArrangements) {
            if ("ACTIVE".equalsIgnoreCase(a.getStatus())) {
                a.setStatus("ARCHIVED");
                arrangementRepository.save(a);
            }
        }

        Arrangement arrangement = new Arrangement();
        arrangement.setArrangementName(request.getArrangementName());
        arrangement.setCreatedBy(creator);
        arrangement.setStatus("ACTIVE");
        arrangement.setAlgorithmType(request.getAlgorithmType());
        arrangement.setPopularityWeight(request.getPopularityWeight());
        arrangement.setProfitWeight(request.getProfitWeight());
        arrangement.setCategoryWeight(request.getCategoryWeight());
        arrangement.setDemandWeight(request.getDemandWeight());
        arrangement.setExpiryWeight(request.getExpiryWeight());
        arrangement.setNotes(request.getNotes() != null ? request.getNotes() : "Smart arrangement generated automatically.");

        Arrangement savedArrangement = arrangementRepository.save(arrangement);

        // 4. Clear existing product assignments in slots
        for (ShelfSlot slot : slots) {
            slot.setCurrentProduct(null);
        }

        // 5. Create Arrangement Items and update slots
        List<ArrangementItem> items = new ArrayList<>();
        int position = 1;
        for (AssignmentResult result : assignmentResults) {
            ArrangementItem item = new ArrangementItem(
                    savedArrangement,
                    result.getProduct(),
                    result.getSlot().getShelf(),
                    result.getSlot(),
                    result.getPriorityScore(),
                    result.getSlotVisibilityScore(),
                    result.getAssignmentScore(),
                    position++,
                    result.getPlacementReason()
            );
            items.add(item);

            // Update slot's current product
            result.getSlot().setCurrentProduct(result.getProduct());
            shelfSlotRepository.save(result.getSlot());
        }

        arrangementItemRepository.saveAll(items);
        savedArrangement.setItems(items);

        auditLogService.logAction(creator, username, "ARRANGEMENT_GENERATED", "ARRANGEMENT", savedArrangement.getId().toString(),
                "Generated smart shelf arrangement '" + savedArrangement.getArrangementName() + "' with " + items.size() + " product slots", ipAddress);

        return toResponse(savedArrangement, items);
    }

    @Transactional(readOnly = true)
    public ArrangementResponse getActiveArrangement() {
        Arrangement arrangement = arrangementRepository.findFirstByStatusOrderByCreatedAtDesc("ACTIVE")
                .or(() -> arrangementRepository.findAllByOrderByCreatedAtDesc().stream().findFirst())
                .orElseThrow(() -> new ResourceNotFoundException("No active arrangement found. Please generate an arrangement."));

        List<ArrangementItem> items = arrangementItemRepository.findByArrangementIdOrderByPositionIndexAsc(arrangement.getId());
        return toResponse(arrangement, items);
    }

    @Transactional(readOnly = true)
    public ArrangementResponse getArrangementById(Long id) {
        Arrangement arrangement = arrangementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Arrangement not found with id: " + id));

        List<ArrangementItem> items = arrangementItemRepository.findByArrangementIdOrderByPositionIndexAsc(arrangement.getId());
        return toResponse(arrangement, items);
    }

    @Transactional(readOnly = true)
    public List<ArrangementResponse> getAllArrangements() {
        return arrangementRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(a -> {
                    List<ArrangementItem> items = arrangementItemRepository.findByArrangementIdOrderByPositionIndexAsc(a.getId());
                    return toResponse(a, items);
                })
                .collect(Collectors.toList());
    }

    @Transactional
    public ArrangementResponse updateManualArrangement(Long id, ArrangementUpdateRequest request, String username, String ipAddress) {
        Arrangement arrangement = arrangementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Arrangement not found with id: " + id));

        if (request.getArrangementName() != null && !request.getArrangementName().isBlank()) {
            arrangement.setArrangementName(request.getArrangementName());
        }
        if (request.getStatus() != null && !request.getStatus().isBlank()) {
            arrangement.setStatus(request.getStatus());
        }

        if (request.getAssignments() != null && !request.getAssignments().isEmpty()) {
            // Apply drag and drop modifications
            for (ArrangementUpdateRequest.SlotAssignmentUpdate update : request.getAssignments()) {
                Product product = productRepository.findById(update.getProductId()).orElse(null);
                ShelfSlot slot = shelfSlotRepository.findById(update.getSlotId()).orElse(null);

                if (product != null && slot != null) {
                    slot.setCurrentProduct(product);
                    shelfSlotRepository.save(slot);

                    Optional<ArrangementItem> itemOpt = arrangementItemRepository.findByArrangementIdAndProductId(id, product.getId());
                    if (itemOpt.isPresent()) {
                        ArrangementItem item = itemOpt.get();
                        item.setShelf(slot.getShelf());
                        item.setSlot(slot);
                        item.setSlotVisibilityScore(slot.getVisibilityScore());
                        item.setAssignmentScore(Math.round(((item.getPriorityScore() * 0.70) + (slot.getVisibilityScore() * 0.30)) * 10.0) / 10.0);
                        item.setPlacementReason("Manually modified by store manager to Slot " + slot.getSlotCode() + " on shelf " + slot.getShelf().getShelfName());
                        arrangementItemRepository.save(item);
                    }
                }
            }
        }

        Arrangement saved = arrangementRepository.save(arrangement);
        List<ArrangementItem> updatedItems = arrangementItemRepository.findByArrangementIdOrderByPositionIndexAsc(id);

        auditLogService.logAction(null, username, "ARRANGEMENT_UPDATED", "ARRANGEMENT", id.toString(),
                "Manually updated arrangement slots for " + saved.getArrangementName(), ipAddress);

        return toResponse(saved, updatedItems);
    }

    private ArrangementResponse toResponse(Arrangement arrangement, List<ArrangementItem> items) {
        ArrangementResponse response = new ArrangementResponse();
        response.setId(arrangement.getId());
        response.setArrangementName(arrangement.getArrangementName());
        if (arrangement.getCreatedBy() != null) {
            response.setCreatedByName(arrangement.getCreatedBy().getFullName());
        }
        response.setStatus(arrangement.getStatus());
        response.setAlgorithmType(arrangement.getAlgorithmType());
        response.setPopularityWeight(arrangement.getPopularityWeight());
        response.setProfitWeight(arrangement.getProfitWeight());
        response.setCategoryWeight(arrangement.getCategoryWeight());
        response.setDemandWeight(arrangement.getDemandWeight());
        response.setExpiryWeight(arrangement.getExpiryWeight());
        response.setNotes(arrangement.getNotes());
        response.setCreatedAt(arrangement.getCreatedAt());

        response.setTotalProductsArranged(items.size());
        response.setTotalSlotsUsed(items.size());

        double avgScore = items.stream()
                .mapToDouble(ArrangementItem::getPriorityScore)
                .average()
                .orElse(0.0);
        response.setAveragePriorityScore(Math.round(avgScore * 10.0) / 10.0);

        long highPriCount = items.stream()
                .filter(item -> item.getPriorityScore() >= 80.0)
                .count();
        response.setHighPriorityCount((int) highPriCount);

        response.setItems(items.stream().map(this::toItemDto).collect(Collectors.toList()));

        return response;
    }

    private ArrangementItemDto toItemDto(ArrangementItem item) {
        ArrangementItemDto dto = new ArrangementItemDto();
        dto.setId(item.getId());
        dto.setArrangementId(item.getArrangement().getId());

        Product p = item.getProduct();
        dto.setProductId(p.getId());
        dto.setProductName(p.getProductName());
        dto.setProductBarcode(p.getBarcode());
        if (p.getCategory() != null) {
            dto.setCategoryName(p.getCategory().getCategoryName());
            dto.setCategoryColor(p.getCategory().getColorCode());
        }
        dto.setProductPrice(p.getSellingPrice());
        dto.setProductProfit(p.getProfit());
        dto.setProductStock(p.getStockQuantity());
        dto.setProductPopularity(p.getPopularityScore());
        dto.setProductCategoryPriority(p.getCategoryPriority());
        dto.setProductExpiryDate(p.getExpiryDate());
        dto.setProductImageUrl(p.getImageUrl());

        Shelf shelf = item.getShelf();
        if (shelf != null) {
            dto.setShelfId(shelf.getId());
            dto.setShelfCode(shelf.getShelfCode());
            dto.setShelfName(shelf.getShelfName());
            dto.setShelfAisle(shelf.getAisle());
        }

        ShelfSlot slot = item.getSlot();
        if (slot != null) {
            dto.setSlotId(slot.getId());
            dto.setSlotCode(slot.getSlotCode());
            dto.setRowNumber(slot.getRowNumber());
            dto.setColumnNumber(slot.getColumnNumber());
        }

        dto.setPriorityScore(item.getPriorityScore());
        dto.setSlotVisibilityScore(item.getSlotVisibilityScore());
        dto.setAssignmentScore(item.getAssignmentScore());
        dto.setPositionIndex(item.getPositionIndex());
        dto.setPlacementReason(item.getPlacementReason());

        return dto;
    }
}
