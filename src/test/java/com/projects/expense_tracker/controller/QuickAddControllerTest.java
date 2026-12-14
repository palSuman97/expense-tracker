package com.projects.expense_tracker.controller;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.projects.expense_tracker.dto.ExpenseDto;
import com.projects.expense_tracker.service.QuickAddService;

/**
 * Integration tests for POST /api/expenses/quick-add.
 * {@link QuickAddService} is mocked so no real AI call is made.
 */
@SpringBootTest
@AutoConfigureMockMvc
class QuickAddControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private QuickAddService quickAddService;

    @Test
    void quickAddValidTextReturns201WithExpense() throws Exception {
        ExpenseDto stub = new ExpenseDto(42L, "Zomato dinner", new BigDecimal("450.00"), "Food",
                LocalDate.of(2026, 12, 12));
        when(quickAddService.quickAdd(anyString())).thenReturn(stub);

        mockMvc.perform(post("/api/expenses/quick-add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"Paid 450 for Zomato dinner yesterday\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(42))
                .andExpect(jsonPath("$.title").value("Zomato dinner"))
                .andExpect(jsonPath("$.amount").value(450.00))
                .andExpect(jsonPath("$.category").value("Food"))
                .andExpect(jsonPath("$.date").value("2026-12-12"));
    }

    @Test
    void quickAddBlankTextReturns400() throws Exception {
        mockMvc.perform(post("/api/expenses/quick-add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    void quickAddMissingTextFieldReturns400() throws Exception {
        mockMvc.perform(post("/api/expenses/quick-add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    void quickAddAiFailureReturns400() throws Exception {
        when(quickAddService.quickAdd(anyString()))
                .thenThrow(new IllegalArgumentException("Could not extract a valid positive amount"));

        mockMvc.perform(post("/api/expenses/quick-add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"bought something\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0]").value("Could not extract a valid positive amount"));
    }
}
