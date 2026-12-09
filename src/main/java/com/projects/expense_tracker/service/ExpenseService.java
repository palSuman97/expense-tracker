package com.projects.expense_tracker.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import com.projects.expense_tracker.dto.CreateExpenseRequest;
import com.projects.expense_tracker.dto.ExpenseDto;
import com.projects.expense_tracker.model.Expense;
import com.projects.expense_tracker.repository.ExpenseRepository;

/**
 * Service layer for expense business logic (Requirements 1.1, 1.2, 2.2, 3.3, 6.1, 6.2).
 * Entities are never returned to controllers; responses use ExpenseDto (6.1).
 */
@Service
public class ExpenseService {

    private final ExpenseRepository repository;

    public ExpenseService(ExpenseRepository repository) {
        this.repository = repository;
    }

    /**
     * Creates and persists a new expense. The amount must be strictly positive
     * (Requirement 1.2); this check is defense in depth beyond Bean Validation.
     * IllegalArgumentException will be mapped to HTTP 400 by the global handler.
     */
    public ExpenseDto create(CreateExpenseRequest request) {
        BigDecimal amount = request.amount();
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be strictly positive");
        }
        Expense expense = new Expense(request.title(), amount, request.category(), request.date());
        Expense saved = repository.save(expense);
        return toDto(saved);
    }

    /**
     * Returns all expenses as DTOs (Requirement 2.2).
     */
    public List<ExpenseDto> findAll() {
        return repository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    /**
     * Returns expenses filtered by category, case-insensitively (Requirement 3.3).
     */
    public List<ExpenseDto> findByCategory(String category) {
        return repository.findByCategoryIgnoreCase(category).stream()
                .map(this::toDto)
                .toList();
    }

    private ExpenseDto toDto(Expense expense) {
        return new ExpenseDto(
                expense.getId(),
                expense.getTitle(),
                expense.getAmount(),
                expense.getCategory(),
                expense.getDate());
    }
}
