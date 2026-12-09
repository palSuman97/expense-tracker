package com.projects.expense_tracker.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.greaterThan;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.projects.expense_tracker.repository.ExpenseRepository;

/**
 * Integration tests for POST /api/expenses (Requirements 1.1, 1.2).
 */
@SpringBootTest
@AutoConfigureMockMvc
class ExpenseControllerPostTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ExpenseRepository repository;

    private static final String VALID_BODY = """
            {
              "title": "Lunch",
              "amount": 12.50,
              "category": "Food",
              "date": "2025-01-15"
            }
            """;

    @BeforeEach
    void cleanDatabase() {
        repository.deleteAll();
    }

    @Test
    void createValidExpenseReturns201WithEchoedFields() throws Exception {
        // Validates: Requirements 1.1
        mockMvc.perform(post("/api/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", greaterThan(0)))
                .andExpect(jsonPath("$.title").value("Lunch"))
                .andExpect(jsonPath("$.amount").value(12.50))
                .andExpect(jsonPath("$.category").value("Food"))
                .andExpect(jsonPath("$.date").value("2025-01-15"));

        assertThat(repository.count()).isEqualTo(1);
    }

    @Test
    void createMissingTitleReturns400AndDoesNotPersist() throws Exception {
        // Validates: Requirements 1.2
        String body = """
                {
                  "amount": 12.50,
                  "category": "Food",
                  "date": "2025-01-15"
                }
                """;
        expectBadRequestAndNothingPersisted(body);
    }

    @Test
    void createNegativeAmountReturns400AndDoesNotPersist() throws Exception {
        // Validates: Requirements 1.2
        String body = """
                {
                  "title": "Lunch",
                  "amount": -5.00,
                  "category": "Food",
                  "date": "2025-01-15"
                }
                """;
        expectBadRequestAndNothingPersisted(body);
    }

    @Test
    void createZeroAmountReturns400AndDoesNotPersist() throws Exception {
        // Validates: Requirements 1.2
        String body = """
                {
                  "title": "Lunch",
                  "amount": 0,
                  "category": "Food",
                  "date": "2025-01-15"
                }
                """;
        expectBadRequestAndNothingPersisted(body);
    }

    @Test
    void createMissingDateReturns400AndDoesNotPersist() throws Exception {
        // Validates: Requirements 1.2
        String body = """
                {
                  "title": "Lunch",
                  "amount": 12.50,
                  "category": "Food"
                }
                """;
        expectBadRequestAndNothingPersisted(body);
    }

    private void expectBadRequestAndNothingPersisted(String body) throws Exception {
        ResultActions result = mockMvc.perform(post("/api/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").isArray())
                .andExpect(jsonPath("$.errors.length()", greaterThan(0)));

        assertThat(repository.count())
                .as("No expense must be persisted for an invalid request")
                .isZero();
        assertThat(repository.findAll()).isEmpty();
    }
}
