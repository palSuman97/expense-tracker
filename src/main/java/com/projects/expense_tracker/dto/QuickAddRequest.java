package com.projects.expense_tracker.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Request payload for the natural-language quick-add endpoint.
 * The {@code text} field carries the user's free-form description of an expense,
 * e.g. "Paid 450 for Zomato dinner yesterday".
 */
public record QuickAddRequest(@NotBlank String text) {
}
