# Implementation Plan

## Overview

This plan implements the Personal Expense Tracker in six phases: backend foundation (entity, DTOs, repository, config), service layer, REST controller and error handling, backend tests, the static single-page UI, and end-to-end verification. All tasks follow the steering rules: layered architecture, DTO records, constructor injection, JUnit 5 + MockMvc tests.

## Tasks

## 1. Backend Foundation

- [x] 1.1 Add `spring-boot-starter-validation` to `pom.xml` and update `application.yaml` with JPA `ddl-auto: update`, `open-in-view: false`, and the enabled H2 console. _Requirements: 5.1, 5.2, 6.3_
- [x] 1.2 Create the `Expense` JPA entity (`model/Expense.java`) with `id`, `title`, `amount` (`BigDecimal`, precision 12 scale 2), `category`, and `date` (`LocalDate`), all non-null except id. _Requirements: 5.1_
- [x] 1.3 Create DTO records in the `dto` package: `CreateExpenseRequest` (validated with `@NotBlank`, `@NotNull`, `@DecimalMin("0.01")`) and `ExpenseDto` (id, title, amount, category, date). _Requirements: 1.1, 1.2, 6.1_
- [x] 1.4 Create `ExpenseRepository` extending `JpaRepository<Expense, Long>` with `findByCategoryIgnoreCase(String category)`. _Requirements: 3.3, 6.1_

## 2. Service Layer

- [x] 2.1 Create `ExpenseService` with constructor injection (`private final` repository): `create(CreateExpenseRequest)` that maps to entity, enforces positive amount, saves, and returns `ExpenseDto`; `findAll()`; and `findByCategory(String)`, all mapping entities to DTO records. _Requirements: 1.1, 1.2, 2.2, 3.3, 6.1, 6.2_

## 3. REST API

- [x] 3.1 Create `ExpenseController` (`@RestController`, `/api/expenses`) with constructor injection: `POST /api/expenses` returning 201 + `ExpenseDto`, and `GET /api/expenses` (optional `?category=`) returning 200 + list of `ExpenseDto`. _Requirements: 1.1, 2.2, 3.3, 6.1, 6.2_
- [x] 3.2 Create a `@RestControllerAdvice` exception handler that returns HTTP 400 with a JSON error body for `MethodArgumentNotValidException` and invalid-amount service rejections. _Requirements: 1.2_

## 4. Backend Tests

- [x] 4.1 Write MockMvc integration tests for `POST /api/expenses`: valid request -> 201 with echoed fields and id; missing title, negative/zero amount, missing date -> 400 and expense not persisted. _Requirements: 1.1, 1.2_
- [x] 4.2 Write MockMvc integration tests for `GET /api/expenses` (all rows) and `GET /api/expenses?category=Food` (only matching rows, empty list for unknown category). _Requirements: 2.2, 3.3_
- [x] 4.3 Write service unit tests (Mockito) for entity/DTO mapping, the positive-amount check, and filter delegation to the repository. _Requirements: 1.2, 6.1_

## 5. Frontend

- [x] 5.1 Create `src/main/resources/static/index.html` with Tailwind via CDN: header, total-spent summary card, expense form (title, amount, category with datalist, date defaulting to today), category filter select, and expense table with Title/Amount/Category/Date columns. _Requirements: 2.1, 6.3_
- [x] 5.2 Add vanilla JS to `index.html`: fetch and render all expenses on load, handle the empty state ("No expenses yet."), and refresh the current view after a successful create without page reload; show inline errors on 400/fetch failure. _Requirements: 1.3, 2.1, 2.3_
- [x] 5.3 Wire the category filter: populate options from distinct loaded categories plus "All"; selecting a category fetches `?category=`, "All" fetches everything. _Requirements: 3.1, 3.2_
- [x] 5.4 Compute and display the total spent as the sum of the currently displayed expenses, updating after every render and reset to 0 for an empty view. _Requirements: 4.1, 4.2, 4.3_

## 6. End-to-End Verification

- [x] 6.1 Run the full build (`mvnw test`) and fix any failures. _Requirements: 1.1, 1.2, 2.2, 3.3_
- [x] 6.2 Start the application and manually smoke test the UI: add an expense (appears without reload), filter by category and "All", verify total updates per view, and verify the empty state with a clean database. _Requirements: 1.3, 2.1, 2.3, 3.1, 3.2, 4.1, 4.2, 4.3_

## Notes

- Every task must keep the `controller -> service -> repository -> model/dto` layering; never expose JPA entities in controllers.
- The frontend must remain a single file: `src/main/resources/static/index.html` with Tailwind via CDN and vanilla JS only.
- Checkpoint after wave 3 (API complete and tested) and after wave 5 (UI complete) before end-to-end verification.

## Task Dependency Graph

```json
{
  "waves": [
    { "id": 0, "tasks": ["1.1", "1.2", "1.3", "1.4"] },
    { "id": 1, "tasks": ["2.1"] },
    { "id": 2, "tasks": ["3.1", "3.2"] },
    { "id": 3, "tasks": ["4.1", "4.2", "4.3"] },
    { "id": 4, "tasks": ["5.1", "5.2", "5.3", "5.4"] },
    { "id": 5, "tasks": ["6.1", "6.2"] }
  ]
}
```
