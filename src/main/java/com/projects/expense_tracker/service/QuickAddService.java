package com.projects.expense_tracker.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import com.projects.expense_tracker.dto.CreateExpenseRequest;
import com.projects.expense_tracker.dto.ExpenseDto;
import com.projects.expense_tracker.dto.ExtractedExpense;

/**
 * Uses Spring AI's ChatClient with Structured Output to parse a natural-language
 * expense description and persist it via {@link ExpenseService}.
 */
@Service
public class QuickAddService {

    private static final List<String> VALID_CATEGORIES =
            List.of("Food", "Transport", "Bills", "Entertainment", "Health", "Shopping", "Other");

    private static final String SYSTEM_PROMPT = """
            You are an expense-parsing assistant. Today's date is {today}.

            Extract the following fields from the user's message and return them as JSON:
              - title: a concise description of what the expense is for (string, required)
              - amount: the numeric amount spent, as a positive decimal number (required)
              - category: one of exactly these values — Food, Transport, Bills, Entertainment,
                Health, Shopping, Other — pick the closest match (required)
              - date: the ISO-8601 date (YYYY-MM-DD) of the expense; resolve relative words
                like "today", "yesterday", "last Monday" against today's date shown above (required)

            Return ONLY valid JSON with these four keys. If a required field cannot be
            determined from the message, set it to null. Do not add any explanation.
            """;

    private final ChatClient chatClient;
    private final ExpenseService expenseService;

    public QuickAddService(ChatClient.Builder chatClientBuilder, ExpenseService expenseService) {
        this.chatClient = chatClientBuilder.build();
        this.expenseService = expenseService;
    }

    /**
     * Parses {@code text} with Gemini, validates the result, and saves the expense.
     *
     * @throws IllegalArgumentException if the AI returns null for any required field,
     *         or if the extracted amount is not positive — this surfaces as HTTP 400.
     */
    public ExpenseDto quickAdd(String text) {
        String today = LocalDate.now().toString();

        ExtractedExpense extracted = chatClient.prompt()
                .system(SYSTEM_PROMPT.replace("{today}", today))
                .user(text)
                .call()
                .entity(ExtractedExpense.class);

        validate(extracted, text);

        String category = normaliseCategory(extracted.category());

        CreateExpenseRequest request = new CreateExpenseRequest(
                extracted.title().strip(),
                extracted.amount(),
                category,
                extracted.date());

        return expenseService.create(request);
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private void validate(ExtractedExpense e, String originalText) {
        if (e == null) {
            throw new IllegalArgumentException(
                    "Could not understand the expense description. Please be more specific.");
        }
        if (e.title() == null || e.title().isBlank()) {
            throw new IllegalArgumentException(
                    "Could not extract a title from: \"" + originalText + "\"");
        }
        if (e.amount() == null || e.amount().signum() <= 0) {
            throw new IllegalArgumentException(
                    "Could not extract a valid positive amount from: \"" + originalText + "\"");
        }
        if (e.category() == null || e.category().isBlank()) {
            throw new IllegalArgumentException(
                    "Could not determine a category from: \"" + originalText + "\"");
        }
        if (e.date() == null) {
            throw new IllegalArgumentException(
                    "Could not determine a date from: \"" + originalText + "\"");
        }
    }

    /**
     * Case-insensitive match against the known category list; falls back to "Other".
     */
    private String normaliseCategory(String raw) {
        return VALID_CATEGORIES.stream()
                .filter(c -> c.equalsIgnoreCase(raw.strip()))
                .findFirst()
                .orElse("Other");
    }
}
