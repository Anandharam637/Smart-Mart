package com.smartsupermarket.service;

import com.smartsupermarket.dto.ShelfRequest;
import com.smartsupermarket.dto.ShelfResponse;
import com.smartsupermarket.dto.ShelfSlotDto;
import com.smartsupermarket.entity.Shelf;
import com.smartsupermarket.entity.ShelfSlot;
import com.smartsupermarket.exception.ResourceNotFoundException;
import com.smartsupermarket.repository.ShelfRepository;
import com.smartsupermarket.repository.ShelfSlotRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ShelfService {

    private final ShelfRepository shelfRepository;
    private final ShelfSlotRepository shelfSlotRepository;
    private final AuditLogService auditLogService;

    public ShelfService(ShelfRepository shelfRepository, ShelfSlotRepository shelfSlotRepository, AuditLogService auditLogService) {
        this.shelfRepository = shelfRepository;
        this.shelfSlotRepository = shelfSlotRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional(readOnly = true)
    public List<ShelfResponse> getAllShelves() {
        return shelfRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ShelfResponse getShelfById(Long id) {
        Shelf shelf = shelfRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shelf not found with id: " + id));
        return toResponse(shelf);
    }

    @Transactional
    public ShelfResponse createShelf(ShelfRequest request, String username, String ipAddress) {
        if (shelfRepository.existsByShelfCode(request.getShelfCode())) {
            throw new IllegalArgumentException("Shelf with code '" + request.getShelfCode() + "' already exists");
        }

        Shelf shelf = new Shelf(
                request.getShelfCode(),
                request.getShelfName(),
                request.getAisle(),
                request.getSection(),
                request.getNumberOfRows(),
                request.getNumberOfColumns()
        );
        shelf.setWidth(request.getWidth() != null ? request.getWidth() : 120.0);
        shelf.setHeight(request.getHeight() != null ? request.getHeight() : 180.0);
        shelf.setActive(request.getActive() != null ? request.getActive() : true);

        Shelf savedShelf = shelfRepository.save(shelf);

        // Auto-generate shelf slots with intelligent visibility scores
        List<ShelfSlot> generatedSlots = generateSlotsForShelf(savedShelf);
        shelfSlotRepository.saveAll(generatedSlots);
        savedShelf.setSlots(generatedSlots);

        auditLogService.logAction(null, username, "SHELF_CREATED", "SHELF", savedShelf.getId().toString(),
                "Created shelf: " + savedShelf.getShelfCode() + " with " + generatedSlots.size() + " slots", ipAddress);

        return toResponse(savedShelf);
    }

    @Transactional
    public ShelfResponse updateShelf(Long id, ShelfRequest request, String username, String ipAddress) {
        Shelf shelf = shelfRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shelf not found with id: " + id));

        shelf.setShelfName(request.getShelfName());
        shelf.setAisle(request.getAisle());
        shelf.setSection(request.getSection());
        shelf.setWidth(request.getWidth());
        shelf.setHeight(request.getHeight());
        if (request.getActive() != null) {
            shelf.setActive(request.getActive());
        }

        Shelf updated = shelfRepository.save(shelf);

        auditLogService.logAction(null, username, "SHELF_UPDATED", "SHELF", updated.getId().toString(),
                "Updated shelf details: " + updated.getShelfCode(), ipAddress);

        return toResponse(updated);
    }

    @Transactional
    public void deleteShelf(Long id, String username, String ipAddress) {
        Shelf shelf = shelfRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shelf not found with id: " + id));

        shelf.setActive(false);
        shelfRepository.save(shelf);

        auditLogService.logAction(null, username, "SHELF_DEACTIVATED", "SHELF", id.toString(),
                "Deactivated shelf: " + shelf.getShelfCode(), ipAddress);
    }

    private List<ShelfSlot> generateSlotsForShelf(Shelf shelf) {
        List<ShelfSlot> slots = new ArrayList<>();
        int rows = shelf.getNumberOfRows();
        int cols = shelf.getNumberOfColumns();

        for (int r = 1; r <= rows; r++) {
            for (int c = 1; c <= cols; c++) {
                String slotCode = String.format("%s-R%d-C%d", shelf.getShelfCode(), r, c);
                double visibility = calculateSlotVisibility(r, c, rows, cols);
                ShelfSlot slot = new ShelfSlot(shelf, slotCode, r, c, visibility, 25);
                slots.add(slot);
            }
        }
        return slots;
    }

    private double calculateSlotVisibility(int row, int col, int totalRows, int totalCols) {
        double baseVisibility;
        if (totalRows >= 3) {
            if (row == 2) {
                baseVisibility = 92.0; // Eye-Level prime tier
            } else if (row == 1) {
                baseVisibility = 72.0; // Top tier
            } else {
                baseVisibility = 45.0; // Bottom tier
            }
        } else if (totalRows == 2) {
            baseVisibility = (row == 1) ? 90.0 : 60.0;
        } else {
            baseVisibility = 80.0;
        }

        // Center column bonus
        double center = (totalCols + 1) / 2.0;
        double distFromCenter = Math.abs(col - center);
        double columnAdjustment = Math.max(0, 6.0 - (distFromCenter * 2.0));

        double total = Math.min(100.0, Math.max(10.0, baseVisibility + columnAdjustment));
        return Math.round(total * 10.0) / 10.0;
    }

    public ShelfResponse toResponse(Shelf shelf) {
        ShelfResponse response = new ShelfResponse();
        response.setId(shelf.getId());
        response.setShelfCode(shelf.getShelfCode());
        response.setShelfName(shelf.getShelfName());
        response.setAisle(shelf.getAisle());
        response.setSection(shelf.getSection());
        response.setNumberOfRows(shelf.getNumberOfRows());
        response.setNumberOfColumns(shelf.getNumberOfColumns());
        response.setTotalSlots(shelf.getTotalSlots());
        response.setWidth(shelf.getWidth());
        response.setHeight(shelf.getHeight());
        response.setActive(shelf.getActive());

        List<ShelfSlot> slots = shelfSlotRepository.findByShelfIdAndActiveTrueOrderByRowNumberAscColumnNumberAsc(shelf.getId());
        long occupied = slots.stream().filter(s -> s.getCurrentProduct() != null).count();
        double utilization = (slots.size() > 0) ? Math.round(((double) occupied / slots.size()) * 1000.0) / 10.0 : 0.0;

        response.setOccupiedSlotsCount(occupied);
        response.setUtilizationPercentage(utilization);
        response.setSlots(slots.stream().map(this::toSlotDto).collect(Collectors.toList()));

        return response;
    }

    public ShelfSlotDto toSlotDto(ShelfSlot slot) {
        ShelfSlotDto dto = new ShelfSlotDto();
        dto.setId(slot.getId());
        if (slot.getShelf() != null) {
            dto.setShelfId(slot.getShelf().getId());
            dto.setShelfCode(slot.getShelf().getShelfCode());
        }
        dto.setSlotCode(slot.getSlotCode());
        dto.setRowNumber(slot.getRowNumber());
        dto.setColumnNumber(slot.getColumnNumber());
        dto.setVisibilityScore(slot.getVisibilityScore());
        dto.setCapacity(slot.getCapacity());
        dto.setActive(slot.getActive());

        if (slot.getCurrentProduct() != null) {
            dto.setCurrentProductId(slot.getCurrentProduct().getId());
            dto.setCurrentProductName(slot.getCurrentProduct().getProductName());
            dto.setCurrentProductBarcode(slot.getCurrentProduct().getBarcode());
            if (slot.getCurrentProduct().getCategory() != null) {
                dto.setCurrentProductCategory(slot.getCurrentProduct().getCategory().getCategoryName());
            }
            dto.setCurrentProductImage(slot.getCurrentProduct().getImageUrl());
            dto.setCurrentProductPriority(slot.getCurrentProduct().getPopularityScore());
            dto.setCurrentProductPrice(slot.getCurrentProduct().getSellingPrice());
            dto.setCurrentProductStock(slot.getCurrentProduct().getStockQuantity());
        }

        return dto;
    }
}
