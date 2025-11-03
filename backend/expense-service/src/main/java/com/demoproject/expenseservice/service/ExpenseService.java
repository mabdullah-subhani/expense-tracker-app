package com.demoproject.expenseservice.service;

import com.demoproject.expenseservice.dto.ExpenseFilterRequest;
import com.demoproject.expenseservice.dto.ExpenseRequest;
import com.demoproject.expenseservice.dto.ExpenseResponse;

import java.util.List;

public interface ExpenseService {

    // ------------------------ Create ------------------------
    ExpenseResponse createExpense(ExpenseRequest request, Long userId);

    // ------------------------ Update ------------------------
    ExpenseResponse updateExpense(Long id, ExpenseRequest request, Long userId);

    // ------------------------ Delete ------------------------
    void deleteExpense(Long id, Long userId);

    // ------------------------ Get Single (User-Specific) ------------------------
    ExpenseResponse getExpenseByIdForUser(Long id, Long userId);

    // ------------------------ Get All (User-Specific) ------------------------
    List<ExpenseResponse> getAllExpenses(Long userId);

    // ------------------------ Get by Category ------------------------
    List<ExpenseResponse> getExpensesByCategory(String category, Long userId);

    // ------------------------ Get by Predefined Range ------------------------
    List<ExpenseResponse> getExpensesByRange(String range, List<String> categories, Long userId);

    // ------------------------ Custom Filter ------------------------
    List<ExpenseResponse> getExpensesByCustomFilter(ExpenseFilterRequest filter, Long userId);
}
