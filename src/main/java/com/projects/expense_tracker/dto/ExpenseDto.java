package com.projects.expense_tracker.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Response DTO for an expense, so JPA entities are never exposed
 * in controller responses (Requirement 6.1).
 */
public record ExpenseDto(Long id, String title, BigDecimal amount, String category, LocalDate date) {
}
