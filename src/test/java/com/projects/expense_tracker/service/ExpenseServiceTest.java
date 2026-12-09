package com.projects.expense_tracker.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.projects.expense_tracker.dto.CreateExpenseRequest;
import com.projects.expense_tracker.dto.ExpenseDto;
import com.projects.expense_tracker.model.Expense;
import com.projects.expense_tracker.repository.ExpenseRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ExpenseService (Requirements 1.2, 6.1).
 */
@ExtendWith(MockitoExtension.class)
class ExpenseServiceTest {

    @Mock
    private ExpenseRepository repository;

    @InjectMocks
    private ExpenseService service;

    @Test
    void createSavesEntityAndReturnsDtoWithGeneratedId() {
        // Valid: Requirements 1.1, 6.1
        CreateExpenseRequest request = new CreateExpenseRequest(
                "Coffee", new BigDecimal("4.50"), "Food", LocalDate.of(2025, 1, 15));

        when(repository.save(any(Expense.class))).thenAnswer(inv -> {
            Expense e = inv.getArgument(0);
            // simulate DB-assigned generated id
            java.lang.reflect.Field idField = Expense.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(e, 42L);
            return e;
        });

        ExpenseDto dto = service.create(request);

        assertEquals(42L, dto.id());
        assertEquals("Coffee", dto.title());
        assertEquals(0, new BigDecimal("4.50").compareTo(dto.amount()));
        assertEquals("Food", dto.category());
        assertEquals(LocalDate.of(2025, 1, 15), dto.date());
        verify(repository).save(any(Expense.class));
    }

    @Test
    void createWithZeroAmountThrowsAndNeverSaves() {
        // Validates: Requirements 1.2
        CreateExpenseRequest request = new CreateExpenseRequest(
                "Coffee", BigDecimal.ZERO, "Food", LocalDate.of(2025, 1, 15));

        assertThrows(IllegalArgumentException.class, () -> service.create(request));
        verify(repository, never()).save(any());
    }

    @Test
    void createWithNegativeAmountThrowsAndNeverSaves() {
        // Validates: Requirements 1.2
        CreateExpenseRequest request = new CreateExpenseRequest(
                "Coffee", new BigDecimal("-1.00"), "Food", LocalDate.of(2025, 1, 15));

        assertThrows(IllegalArgumentException.class, () -> service.create(request));
        verify(repository, never()).save(any());
    }

    @Test
    void createWithNullAmountThrowsAndNeverSaves() {
        // Validates: Requirements 1.2
        CreateExpenseRequest request = new CreateExpenseRequest(
                "Coffee", null, "Food", LocalDate.of(2025, 1, 15));

        assertThrows(IllegalArgumentException.class, () -> service.create(request));
        verify(repository, never()).save(any());
    }

    @Test
    void findAllDelegatesToRepositoryAndMapsToDtos() {
        // Validates: Requirements 6.1
        Expense first = new Expense("Coffee", new BigDecimal("4.50"), "Food", LocalDate.of(2025, 1, 15));
        Expense second = new Expense("Bus ticket", new BigDecimal("2.00"), "Travel", LocalDate.of(2025, 1, 16));
        when(repository.findAll()).thenReturn(List.of(first, second));

        List<ExpenseDto> dtos = service.findAll();

        assertEquals(2, dtos.size());
        assertEquals("Coffee", dtos.get(0).title());
        assertEquals("Food", dtos.get(0).category());
        assertEquals("Bus ticket", dtos.get(1).title());
        assertEquals("Travel", dtos.get(1).category());
        verify(repository).findAll();
    }

    @Test
    void findByCategoryDelegatesWithGivenStringAndMapsToDtos() {
        Expense e = new Expense("Coffee", new BigDecimal("4.50"), "food", LocalDate.of(2025, 1, 15));
        when(repository.findByCategoryIgnoreCase("food")).thenReturn(List.of(e));

        List<ExpenseDto> dtos = service.findByCategory("food");

        assertEquals(1, dtos.size());
        assertEquals("Coffee", dtos.get(0).title());
        assertEquals("food", dtos.get(0).category());
        verify(repository).findByCategoryIgnoreCase("food");
    }
}
