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
import com.projects.expense_tracker.dto.QuickAddRequest;
import com.projects.expense_tracker.service.ExpenseService;
import com.projects.expense_tracker.service.QuickAddService;

/**
 * REST controller for expense endpoints (Requirements 1.1, 2.2, 3.3, 6.1, 6.2).
 * Only DTOs are exposed; the JPA entity never leaves the service layer (6.1).
 */
@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

    private final ExpenseService service;
    private final QuickAddService quickAddService;

    public ExpenseController(ExpenseService service, QuickAddService quickAddService) {
        this.service = service;
        this.quickAddService = quickAddService;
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

    /**
     * Natural-language quick-add: parses the free-text description with Spring AI
     * (Gemini via OpenAI-compatible API), extracts structured fields, and saves
     * the expense. Returns 201 with the created ExpenseDto.
     */
    @PostMapping("/quick-add")
    public ResponseEntity<ExpenseDto> quickAdd(@Valid @RequestBody QuickAddRequest request) {
        ExpenseDto dto = quickAddService.quickAdd(request.text());
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }
}
