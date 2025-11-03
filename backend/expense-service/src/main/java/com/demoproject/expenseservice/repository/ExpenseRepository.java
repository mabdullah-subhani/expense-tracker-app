package com.demoproject.expenseservice.repository;

import com.demoproject.expenseservice.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findByUserId(Long userId);

    List<Expense> findByUserIdAndDateBetween(Long userId, LocalDate startDate, LocalDate endDate);

    List<Expense> findByUserIdAndCategory_NameIgnoreCase(Long userId, String categoryName);

    void deleteByUserIdAndCategory_Id(Long userId, Long categoryId);

    boolean existsByUserIdAndCategory_Id(Long userId, Long id);
}
