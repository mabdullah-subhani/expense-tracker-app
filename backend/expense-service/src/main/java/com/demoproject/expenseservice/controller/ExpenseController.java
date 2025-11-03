package com.demoproject.expenseservice.controller;

import com.demoproject.expenseservice.dto.ExpenseFilterRequest;
import com.demoproject.expenseservice.dto.ExpenseRequest;
import com.demoproject.expenseservice.dto.ExpenseResponse;
import com.demoproject.expenseservice.security.CustomUserPrincipal;
import com.demoproject.expenseservice.service.ExpenseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/expenses")
@RequiredArgsConstructor
@Tag(name = "Expense Management", description = "APIs for managing personal expenses")
public class ExpenseController {

    private final ExpenseService expenseService;

    @PostMapping
    @Operation(summary = "Create a new expense", description = "Adds a new expense for the authenticated user.")
    @ApiResponse(responseCode = "201", description = "Expense created successfully")
    public ResponseEntity<ExpenseResponse> createExpense(
            @Valid @RequestBody ExpenseRequest request,
            @AuthenticationPrincipal CustomUserPrincipal principal
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(expenseService.createExpense(request, principal.getUserId()));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an expense", description = "Update an existing expense by its ID for the logged-in user.")
    public ResponseEntity<ExpenseResponse> updateExpense(
            @PathVariable Long id,
            @Valid @RequestBody ExpenseRequest request,
            @AuthenticationPrincipal CustomUserPrincipal principal
    ) {
        return ResponseEntity.ok(expenseService.updateExpense(id, request, principal.getUserId()));
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Delete an expense",
            description = "Deletes an expense by ID. If it’s the only expense under its category, the category will also be deleted."
    )
    @ApiResponse(responseCode = "200", description = "Expense deleted successfully")
    @ApiResponse(responseCode = "403", description = "User not authorized to delete this expense")
    @ApiResponse(responseCode = "404", description = "Expense not found")
    public ResponseEntity<Map<String, String>> deleteExpense(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserPrincipal principal
    ) {
        expenseService.deleteExpense(id, principal.getUserId());
        Map<String, String> response = new HashMap<>();
        response.put("message", "Expense deleted successfully");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get expense by ID", description = "Retrieve a specific expense by its unique ID.")
    public ResponseEntity<ExpenseResponse> getExpenseById(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserPrincipal principal
    ) {
        return ResponseEntity.ok(expenseService.getExpenseByIdForUser(id, principal.getUserId()));
    }

    @GetMapping
    @Operation(summary = "Get all expenses", description = "Retrieve all expenses of the logged-in user.")
    public ResponseEntity<List<ExpenseResponse>> getAllExpenses(
            @AuthenticationPrincipal CustomUserPrincipal principal
    ) {
        return ResponseEntity.ok(expenseService.getAllExpenses(principal.getUserId()));
    }

    @GetMapping("/category/{category}")
    @Operation(summary = "Get expenses by category", description = "Retrieve expenses filtered by category for current user.")
    public ResponseEntity<List<ExpenseResponse>> getByCategory(
            @PathVariable String category,
            @AuthenticationPrincipal CustomUserPrincipal principal
    ) {
        return ResponseEntity.ok(expenseService.getExpensesByCategory(category, principal.getUserId()));
    }

    @GetMapping("/filter")
    @Operation(summary = "Filter expenses", description = "Filter by predefined range or custom date range. Optional categories allowed.")
    public ResponseEntity<List<ExpenseResponse>> filterExpenses(
            @RequestParam(required = false) String range,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) List<String> categories,
            @AuthenticationPrincipal CustomUserPrincipal principal
    ) {
        Long userId = principal.getUserId();

        if (range != null && !range.isBlank()) {
            return ResponseEntity.ok(expenseService.getExpensesByRange(range, categories, userId));
        }

        if (startDate != null || endDate != null) {
            if (startDate == null || endDate == null)
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Both startDate and endDate must be provided.");

            if (startDate.isAfter(endDate))
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "startDate must be before or equal to endDate.");

            ExpenseFilterRequest filter = ExpenseFilterRequest.builder()
                    .startDate(startDate)
                    .endDate(endDate)
                    .categories(categories)
                    .build();

            return ResponseEntity.ok(expenseService.getExpensesByCustomFilter(filter, userId));
        }

        return ResponseEntity.ok(expenseService.getAllExpenses(userId));
    }

    @PostMapping("/custom")
    @Operation(summary = "Custom filter", description = "POST body filter with startDate, endDate, and categories.")
    public ResponseEntity<List<ExpenseResponse>> filterExpensesPost(
            @Valid @RequestBody ExpenseFilterRequest filterRequest,
            @AuthenticationPrincipal CustomUserPrincipal principal
    ) {
        return ResponseEntity.ok(expenseService.getExpensesByCustomFilter(filterRequest, principal.getUserId()));
    }
}
