package com.demoproject.expenseservice.service;

import com.demoproject.expenseservice.dto.CategoryRequest;
import com.demoproject.expenseservice.dto.CategoryResponse;
import com.demoproject.expenseservice.entity.Category;
import com.demoproject.expenseservice.exception.ResourceNotFoundException;
import com.demoproject.expenseservice.mapper.CategoryMapper;
import com.demoproject.expenseservice.repository.CategoryRepository;
import com.demoproject.expenseservice.repository.ExpenseRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ExpenseRepository expenseRepository;
    private final CategoryMapper categoryMapper;

    // ------------------------ Get All ------------------------
    @Transactional
    public List<CategoryResponse> getAllCategoriesByUser(Long userId) {
        return categoryRepository.findByUserId(userId)
                .stream()
                .map(categoryMapper::toResponse)
                .toList();
    }

    // ------------------------ Get by ID ------------------------
    @Transactional
    public CategoryResponse getCategoryByIdForUser(Long id, Long userId) {
        Category category = categoryRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Category not found with id: " + id));
        return categoryMapper.toResponse(category);
    }

    // ------------------------ Create ------------------------
    @Transactional
    public CategoryResponse createCategory(CategoryRequest request, Long userId) {
        String normalizedName = request.getName().trim().toLowerCase();

        categoryRepository.findByNameIgnoreCaseAndUserId(normalizedName, userId)
                .ifPresent(c -> {
                    throw new IllegalArgumentException(
                            "Category already exists with name: " + normalizedName);
                });

        Category category = categoryMapper.toEntity(request);
        category.setUserId(userId);

        Category saved = categoryRepository.save(category);
        log.info("Category created successfully: '{}' for userId={}", saved.getName(), userId);
        return categoryMapper.toResponse(saved);
    }

    // ------------------------ Update ------------------------
    @Transactional
    public CategoryResponse updateCategoryForUser(Long id, CategoryRequest request, Long userId) {
        Category existing = categoryRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Category not found with id: " + id));

        String normalizedName = request.getName().trim().toLowerCase();

        // Check if another category with same name exists
        categoryRepository.findByNameIgnoreCaseAndUserId(normalizedName, userId)
                .ifPresent(conflict -> {
                    if (!conflict.getId().equals(id)) {
                        throw new IllegalArgumentException(
                                "Another category already exists with name: " + normalizedName);
                    }
                });

        categoryMapper.updateEntityFromRequest(request, existing);
        existing.setName(normalizedName);

        Category updated = categoryRepository.save(existing);
        log.info("Category updated successfully: id={}, userId={}", id, userId);
        return categoryMapper.toResponse(updated);
    }

    // ------------------------ Delete ------------------------
    @Transactional
    public void deleteCategoryForUser(Long id, Long userId) {
        Category category = categoryRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));

        // Delete all related expenses first
        expenseRepository.deleteByUserIdAndCategory_Id(userId, id);

        // Then delete the category
        categoryRepository.delete(category);

        log.info("Category and all related expenses deleted successfully: id={}, userId={}", id, userId);
    }

}
