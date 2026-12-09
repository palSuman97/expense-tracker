package com.projects.expense_tracker.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import com.projects.expense_tracker.model.Expense;
import com.projects.expense_tracker.repository.ExpenseRepository;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * MockMvc integration tests for the GET endpoints of ExpenseController.
 * Validates: Requirements 2.2 (list all), 3.3 (category filter, case-insensitive).
 */
@SpringBootTest
@AutoConfigureMockMvc
class ExpenseControllerGetTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ExpenseRepository repository;

    @BeforeEach
    void seedData() {
        repository.deleteAll();
        repository.saveAll(List.of(
                new Expense("Coffee", new BigDecimal("4.50"), "food", LocalDate.of(2025, 1, 15)),
                new Expense("Groceries", new BigDecimal("55.20"), "Food", LocalDate.of(2025, 1, 16)),
                new Expense("Bus ticket", new BigDecimal("2.00"), "Travel", LocalDate.of(2025, 1, 16))));
    }

    @AfterEach
    void cleanUp() {
        repository.deleteAll();
    }

    @Test
    void getAllExpensesReturnsSeededExpensesWithFields() throws Exception {
        // Validates: Requirements 2.2
        mockMvc.perform(get("/api/expenses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[*].title", org.hamcrest.Matchers.containsInAnyOrder("Coffee", "Groceries", "Bus ticket")))
                .andExpect(jsonPath("$[*].category", org.hamcrest.Matchers.containsInAnyOrder("food", "Food", "Travel")))
                .andExpect(jsonPath("$[?(@.title == 'Coffee')].amount", org.hamcrest.Matchers.hasItem(4.50)))
                .andExpect(jsonPath("$[?(@.title == 'Coffee')].date", org.hamcrest.Matchers.hasItem("2025-01-15")))
                .andExpect(jsonPath("$[*].id").isNotEmpty());;
    }

    @Test
    void getByCategoryReturnsOnlyMatchingRows() throws Exception {
        // Validates: Requirements 3.3 (Food and food both match)
        mockMvc.perform(get("/api/expenses").param("category", "Food"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].title", org.hamcrest.Matchers.containsInAnyOrder("Coffee", "Groceries")))
                .andExpect(jsonPath("$[?(@.title == 'Groceries')].amount", org.hamcrest.Matchers.hasItem(55.20)))
                .andExpect(jsonPath("$[?(@.title == 'Coffee')].date", org.hamcrest.Matchers.hasItem("2025-01-15")));;
    }

    @Test
    void getByCategoryIsCaseInsensitive() throws Exception {
        // Validates: Requirements 3.3 (query "FOOD" also matches)
        mockMvc.perform(get("/api/expenses").param("category", "FOOD"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void getByCategoryIsCaseInsensitiveLowercaseQuery() throws Exception {
        // Validates: Requirements 3.3 (query "food" matches seeded "Food")
        repository.deleteAll();
        repository.save(new Expense("Lunch", new BigDecimal("12.00"), "Food", LocalDate.of(2025, 2, 1)));

        mockMvc.perform(get("/api/expenses").param("category", "food"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title", is("Lunch")))
                .andExpect(jsonPath("$[0].category", is("Food")));
    }

    @Test
    void getByUnknownCategoryReturnsEmptyArray() throws Exception {
        mockMvc.perform(get("/api/expenses").param("category", "Unknown"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }
}
