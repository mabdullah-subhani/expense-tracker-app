package com.demoproject.expenseservice.service;

import com.demoproject.expenseservice.dto.ExpenseFilterRequest;
import com.demoproject.expenseservice.dto.ExpenseRequest;
import com.demoproject.expenseservice.dto.ExpenseResponse;
import com.demoproject.expenseservice.entity.Category;
import com.demoproject.expenseservice.entity.Expense;
import com.demoproject.expenseservice.exception.ResourceNotFoundException;
import com.demoproject.expenseservice.mapper.ExpenseMapper;
import com.demoproject.expenseservice.repository.CategoryRepository;
import com.demoproject.expenseservice.repository.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExpenseServiceImpl implements ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final CategoryRepository categoryRepository;
    private final ExpenseMapper expenseMapper;

    // ------------------------ Create ------------------------
    @Override
    @Transactional
    public ExpenseResponse createExpense(ExpenseRequest request, Long userId) {
        String normalizedCategory = request.getCategory().trim().toLowerCase();

        Category category = categoryRepository.findByNameIgnoreCaseAndUserId(normalizedCategory, userId)
                .orElseGet(() -> {
                    Category newCategory = new Category();
                    newCategory.setName(normalizedCategory);
                    newCategory.setUserId(userId);
                    return categoryRepository.save(newCategory);
                });

        Expense expense = expenseMapper.toEntity(request);
        expense.setUserId(userId);
        expense.setCategory(category);

        Expense saved = expenseRepository.save(expense);
        log.info("Expense created successfully for userId={}, category={}", userId, category.getName());
        return expenseMapper.toResponse(saved);
    }

    // ------------------------ Update ------------------------
    @Override
    @Transactional
    public ExpenseResponse updateExpense(Long id, ExpenseRequest request, Long userId) {
        Expense existing = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found with id: " + id));

        if (!existing.getUserId().equals(userId)) {
            throw new AccessDeniedException("You are not authorized to update this expense");
        }

        Category oldCategory = existing.getCategory();
        String newCategoryName = request.getCategory().trim().toLowerCase();

        // Check if new category exists for this user; otherwise create it
        Category newCategory = categoryRepository.findByNameIgnoreCaseAndUserId(newCategoryName, userId)
                .orElseGet(() -> {
                    Category created = new Category();
                    created.setName(newCategoryName);
                    created.setUserId(userId);
                    return categoryRepository.save(created);
                });

        // Assign the new category and update other fields
        existing.setCategory(newCategory);
        expenseMapper.updateEntityFromRequest(request, existing);
        Expense updatedExpense = expenseRepository.save(existing);

        // After updating, check if old category is still used
        if (!oldCategory.getName().equalsIgnoreCase(newCategoryName)) {
            boolean oldCategoryStillUsed = expenseRepository.existsByUserIdAndCategory_Id(userId, oldCategory.getId());
            if (!oldCategoryStillUsed) {
                categoryRepository.delete(oldCategory);
                log.info("Deleted unused category '{}' for userId={}", oldCategory.getName(), userId);
            }
        }

        log.info("Expense updated successfully: id={}, userId={}, newCategory={}", id, userId, newCategoryName);
        return expenseMapper.toResponse(updatedExpense);
    }


    // ------------------------ Delete ------------------------
    @Override
    @Transactional
    public void deleteExpense(Long id, Long userId) {
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found with id: " + id));

        if (!expense.getUserId().equals(userId)) {
            throw new AccessDeniedException("You are not authorized to delete this expense");
        }

        Category category = expense.getCategory();
        expenseRepository.delete(expense);

        boolean otherExpensesExist = expenseRepository.existsByUserIdAndCategory_Id(userId, category.getId());
        if (!otherExpensesExist) {
            categoryRepository.delete(category);
            log.info("Deleted empty category '{}' for userId={}", category.getName(), userId);
        }

        log.info("Expense deleted successfully: id={}, userId={}", id, userId);
    }

    // ------------------------ Get by ID ------------------------
    @Override
    @Transactional(readOnly = true)
    public ExpenseResponse getExpenseByIdForUser(Long id, Long userId) {
        Expense expense = expenseRepository.findById(id)
                .filter(e -> e.getUserId().equals(userId))
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found or not accessible with id: " + id));

        return expenseMapper.toResponse(expense);
    }

    // ------------------------ Get All ------------------------
    @Override
    @Transactional(readOnly = true)
    public List<ExpenseResponse> getAllExpenses(Long userId) {
        return expenseRepository.findByUserId(userId)
                .stream()
                .map(expenseMapper::toResponse)
                .toList();
    }

    // ------------------------ Get by Category ------------------------
    @Override
    @Transactional(readOnly = true)
    public List<ExpenseResponse> getExpensesByCategory(String category, Long userId) {
        return expenseRepository.findByUserIdAndCategory_NameIgnoreCase(userId, category)
                .stream()
                .map(expenseMapper::toResponse)
                .toList();
    }

    // ------------------------ Range Filter ------------------------
    @Override
    @Transactional(readOnly = true)
    public List<ExpenseResponse> getExpensesByRange(String range, List<String> categories, Long userId) {
        LocalDate now = LocalDate.now();
        LocalDate start;
        LocalDate end = now;

        switch (range.toLowerCase()) {
            case "last30days" -> start = now.minusDays(30);
            case "thismonth" -> start = now.withDayOfMonth(1);
            case "thisyear" -> start = now.withDayOfYear(1);
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid range: " + range);
        }

        List<Expense> expenses = expenseRepository.findByUserIdAndDateBetween(userId, start, end);

        if (categories != null && !categories.isEmpty()) {
            List<String> lowerCats = categories.stream().map(String::toLowerCase).toList();
            expenses = expenses.stream()
                    .filter(e -> lowerCats.contains(e.getCategory().getName().toLowerCase()))
                    .toList();
        }

        return expenses.stream().map(expenseMapper::toResponse).toList();
    }

    // ------------------------ Custom Filter ------------------------
    @Override
    @Transactional(readOnly = true)
    public List<ExpenseResponse> getExpensesByCustomFilter(ExpenseFilterRequest filter, Long userId) {
        List<Expense> expenses = expenseRepository.findByUserIdAndDateBetween(
                userId, filter.getStartDate(), filter.getEndDate()
        );

        if (filter.getCategories() != null && !filter.getCategories().isEmpty()) {
            List<String> lowerCats = filter.getCategories().stream().map(String::toLowerCase).toList();
            expenses = expenses.stream()
                    .filter(e -> lowerCats.contains(e.getCategory().getName().toLowerCase()))
                    .toList();
        }

        return expenses.stream().map(expenseMapper::toResponse).toList();
    }
}
