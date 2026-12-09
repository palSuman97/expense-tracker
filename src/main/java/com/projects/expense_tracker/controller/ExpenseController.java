package com.projects.expense_tracker.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.projects.expense_tracker.dto.CreateExpenseRequest;
import com.projects.expense_tracker.dto.ExpenseDto;
import com.projects.expense_tracker.service.ExpenseService;

/**
 * REST controller for expense endpoints (Requirements 1.1, 2.2, 3.3, 6.1, 6.2).
 * Only DTOs are exposed; the JPA entity never leaves the service layer (6.1).
 */
@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

    private final ExpenseService service;

    public ExpenseController(ExpenseService service) {
        this.service = service;
    }

    /**
     * Creates a new expense. Returns 201 Created with the created expense (Requirements 1.1, 6.2).
     */
    @PostMapping
    public ResponseEntity<ExpenseDto> create(@Valid @RequestBody CreateExpenseRequest request) {
        ExpenseDto dto = service.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    /**
     * Lists expenses, optionally filtered by category (Requirements 2.2, 3.3, 6.2).
     */
    @GetMapping
    public ResponseEntity<List<ExpenseDto>> list(@RequestParam(required = false) String category) {
        List<ExpenseDto> expenses;
        if (category != null && !category.isBlank()) {
            expenses = service.findByCategory(category);
        } else {
            expenses = service.findAll();
        }
        return ResponseEntity.ok(expenses);
    }
}
