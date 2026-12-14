package com.projects.expense_tracker.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Structured output record that Spring AI populates via .entity(ExtractedExpense.class).
 *
 * <p>The model is asked to return all four fields; {@code null} in any field means
 * the information could not be reliably extracted from the user's text.
 *
 * <ul>
 *   <li>{@code title}    — a short, human-readable description of the expense</li>
 *   <li>{@code amount}   — the numeric value (positive)</li>
 *   <li>{@code category} — one of: Food, Transport, Bills, Entertainment, Health,
 *                          Shopping, Other</li>
 *   <li>{@code date}     — ISO-8601 date resolved from words like "today" or
 *                          "yesterday" relative to the current date supplied in the
 *                          system prompt</li>
 * </ul>
 */
public record ExtractedExpense(
        String title,
        BigDecimal amount,
        String category,
        LocalDate date) {
}
