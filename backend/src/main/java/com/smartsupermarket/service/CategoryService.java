package com.smartsupermarket.service;

import com.smartsupermarket.dto.CategoryRequest;
import com.smartsupermarket.dto.CategoryResponse;
import com.smartsupermarket.entity.Category;
import com.smartsupermarket.entity.User;
import com.smartsupermarket.exception.ResourceNotFoundException;
import com.smartsupermarket.repository.CategoryRepository;
import com.smartsupermarket.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final AuditLogService auditLogService;

    public CategoryService(CategoryRepository categoryRepository, ProductRepository productRepository, AuditLogService auditLogService) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories() {
        List<Category> categories = categoryRepository.findAllByOrderByPriorityDesc();
        Map<String, Long> countMap = productRepository.countProductsByCategory().stream()
                .collect(Collectors.toMap(
                        arr -> (String) arr[0],
                        arr -> arr[1] instanceof Number ? ((Number) arr[1]).longValue() : 0L,
                        (a, b) -> a
                ));

        return categories.stream()
                .map(c -> toResponse(c, countMap.getOrDefault(c.getCategoryName(), 0L)))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
        long count = productRepository.findByCategoryIdAndActiveTrue(id).size();
        return toResponse(category, count);
    }

    @Transactional
    public CategoryResponse createCategory(CategoryRequest request, String username, String ipAddress) {
        if (categoryRepository.existsByCategoryName(request.getCategoryName())) {
            throw new IllegalArgumentException("Category with name '" + request.getCategoryName() + "' already exists");
        }

        Category category = new Category(
                request.getCategoryName(),
                request.getPriority(),
                request.getDescription(),
                request.getColorCode(),
                request.getIcon()
        );
        if (request.getActive() != null) {
            category.setActive(request.getActive());
        }

        Category saved = categoryRepository.save(category);

        auditLogService.logAction(null, username, "CATEGORY_CREATED", "CATEGORY", saved.getId().toString(),
                "Created category: " + saved.getCategoryName() + " (Priority: " + saved.getPriority() + ")", ipAddress);

        return toResponse(saved, 0L);
    }

    @Transactional
    public CategoryResponse updateCategory(Long id, CategoryRequest request, String username, String ipAddress) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));

        category.setCategoryName(request.getCategoryName());
        category.setPriority(request.getPriority());
        category.setDescription(request.getDescription());
        category.setColorCode(request.getColorCode());
        category.setIcon(request.getIcon());
        if (request.getActive() != null) {
            category.setActive(request.getActive());
        }

        Category updated = categoryRepository.save(category);

        auditLogService.logAction(null, username, "CATEGORY_UPDATED", "CATEGORY", updated.getId().toString(),
                "Updated category: " + updated.getCategoryName() + " (Priority: " + updated.getPriority() + ")", ipAddress);

        long count = productRepository.findByCategoryIdAndActiveTrue(id).size();
        return toResponse(updated, count);
    }

    @Transactional
    public void deleteCategory(Long id, String username, String ipAddress) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));

        // Soft delete / deactivate
        category.setActive(false);
        categoryRepository.save(category);

        auditLogService.logAction(null, username, "CATEGORY_DEACTIVATED", "CATEGORY", id.toString(),
                "Deactivated category: " + category.getCategoryName(), ipAddress);
    }

    private CategoryResponse toResponse(Category category, Long productCount) {
        return new CategoryResponse(
                category.getId(),
                category.getCategoryName(),
                category.getPriority(),
                category.getDescription(),
                category.getColorCode(),
                category.getIcon(),
                category.getActive(),
                productCount
        );
    }
}
