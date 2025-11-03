package com.demoproject.expenseservice.controller;

import com.demoproject.expenseservice.dto.CategoryRequest;
import com.demoproject.expenseservice.dto.CategoryResponse;
import com.demoproject.expenseservice.security.CustomUserPrincipal;
import com.demoproject.expenseservice.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
@Tag(name = "Category Management", description = "APIs for managing expense categories")
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    @Operation(summary = "Get all categories", description = "Retrieve all categories for the logged-in user.")
    public ResponseEntity<List<CategoryResponse>> getAllCategories(
            @AuthenticationPrincipal CustomUserPrincipal principal) {
        return ResponseEntity.ok(categoryService.getAllCategoriesByUser(principal.getUserId()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get category by ID", description = "Retrieve category by ID if owned by logged-in user.")
    public ResponseEntity<CategoryResponse> getCategoryById(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserPrincipal principal) {
        return ResponseEntity.ok(categoryService.getCategoryByIdForUser(id, principal.getUserId()));
    }

    @PostMapping
    @Operation(summary = "Create category", description = "Create a new category for the logged-in user.")
    @ApiResponse(responseCode = "201", description = "Category created successfully")
    public ResponseEntity<CategoryResponse> createCategory(
            @Valid @RequestBody CategoryRequest request,
            @AuthenticationPrincipal CustomUserPrincipal principal) {
        return ResponseEntity.status(201).body(categoryService.createCategory(request, principal.getUserId()));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update category", description = "Update an existing category for the logged-in user.")
    public ResponseEntity<CategoryResponse> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody CategoryRequest request,
            @AuthenticationPrincipal CustomUserPrincipal principal) {
        return ResponseEntity.ok(categoryService.updateCategoryForUser(id, request, principal.getUserId()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete category", description = "Delete a category and all its associated expenses for the logged-in user.")
    @ApiResponse(responseCode = "200", description = "Category and related expenses deleted successfully")
    public ResponseEntity<String> deleteCategory(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserPrincipal principal) {

        categoryService.deleteCategoryForUser(id, principal.getUserId());

        return ResponseEntity.ok("Category and its related expenses deleted successfully.");
    }

}
