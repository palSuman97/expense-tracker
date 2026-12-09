# Design Document

## Overview

The Personal Expense Tracker is a full-stack Spring Boot application. The backend exposes a REST API over a layered architecture (controller -> service -> repository -> model/dto) with H2 in-memory persistence. The frontend is a single static page served by the same application, styled with Tailwind CSS via CDN and driven by vanilla JavaScript calling the REST API with `fetch`.

### Key Decisions

- **Single deployable**: UI lives in `src/main/resources/static/index.html` inside the same JAR (Requirement 6.3, per steering rules).
- **DTO records, never entities in controllers**: controllers map entities to Java `record` DTOs (Requirement 6.1).
- **Amount as `BigDecimal`**, date as `LocalDate` to avoid floating-point and time-zone issues.
- **Validation with Bean Validation** (`spring-boot-starter-validation`, needs to be added to `pom.xml`); the service layer rejects invalid input with HTTP 400 (Requirement 1.2).
- **Filtering server-side**: `GET /api/expenses?category=X` filtered by the repository; the UI also keeps a client-side category filter so filtering is instant and the API stays the source of truth (Requirement 3).
- **Total computed client-side** from the currently displayed expenses, so filtered and unfiltered totals are always consistent (Requirement 4).
- **H2 in-memory** with `ddl-auto: update`, so the schema is created from entities at startup (Requirement 5.2). The H2 console stays enabled for inspection.
- **Spring Boot 4.2 / Java 25** as already configured in `pom.xml`; the web starter in this project is `spring-boot-starter-webmvc`.

## Architecture

```mermaid
flowchart TD
    subgraph Browser
        UI[index.html SPA - Tailwind CDN + Vanilla JS]
    end
    subgraph Spring Boot
        C[ExpenseController]
        S[ExpenseService]
        R[ExpenseRepository - Spring Data JPA]
        M[Expense entity]
    end
    DB[(H2 in-memory)]

    UI -->|POST /api/expenses| C
    UI -->|GET /api/expenses?category=| C
    C --> S
    S --> R
    R --> M
    R --> DB
```

## Components and Interfaces

Package root: `com.projects.expense_tracker`, with sub-packages `controller`, `service`, `repository`, `model`, `dto`.

### ExpenseController (`controller/ExpenseController.java`)

```java
@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {
    // constructor injection, private final ExpenseService

    @PostMapping                      // -> 201 + ExpenseDto
    ResponseEntity<ExpenseDto> create(@Valid @RequestBody CreateExpenseRequest request);

    @GetMapping                       // -> 200 + List<ExpenseDto>, optional ?category=
    ResponseEntity<List<ExpenseDto>> list(@RequestParam(required = false) String category);
}
```

- `POST` returns `ResponseEntity.created(...).body(dto)` (Requirement 1.1).
- Invalid body triggers `MethodArgumentNotValidException`, handled by a `@RestControllerAdvice` returning HTTP 400 with a JSON error body (Requirement 1.2).

### ExpenseService (`service/ExpenseService.java`)

- `ExpenseDto create(CreateExpenseRequest request)`: validates amount is strictly positive (defense in depth beyond Bean Validation), maps to entity, saves, maps to DTO.
- `List<ExpenseDto> findAll()` and `List<ExpenseDto> findByCategory(String category)`: delegate to repository, map entities to DTOs.
- Constructor injection, `private final` fields (Requirement 6.2).

### ExpenseRepository (`repository/ExpenseRepository.java`)

```java
public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findByCategoryIgnoreCase(String category);
}
```

Case-insensitive matching keeps the UI filter forgiving (Requirement 3.3).

### DTOs (`dto` package, Java records)

```java
public record CreateExpenseRequest(
        @NotBlank String title,
        @NotNull @DecimalMin(value = "0.01") BigDecimal amount,
        @NotBlank String category,
        @NotNull LocalDate date) {}

public record ExpenseDto(Long id, String title, BigDecimal amount, String category, LocalDate date) {}
```

## Data Models

### Expense entity (`model/Expense.java`)

| Field     | Type         | Constraints                          |
|-----------|--------------|--------------------------------------|
| id        | Long         | `@Id @GeneratedValue`                |
| title     | String       | `@Column(nullable = false)`          |
| amount    | BigDecimal   | `@Column(nullable = false, precision = 12, scale = 2)` |
| category  | String       | `@Column(nullable = false)`          |
| date      | LocalDate    | `@Column(nullable = false)`          |

### application.yaml (additions)

```yaml
spring:
  jpa:
    hibernate.ddl-auto: update
    open-in-view: false
  h2:
    console:
      enabled: true
```

## Frontend Design (`src/main/resources/static/index.html`)

- **Layout**: single page, Tailwind CDN (`<script src="https://cdn.tailwindcss.com"></script>`). Header with app title, summary card showing "Total Spent", expense form, category filter dropdown, expense table.
- **Form**: inputs for title (text), amount (number, step 0.01, min 0.01), category (text with datalist of known categories), date (date input, defaults to today). Submit calls `POST /api/expenses`; on 400, shows the error message inline.
- **List**: table with Title, Amount, Category, Date columns; empty-state row "No expenses yet." (Requirement 2.3).
- **Filter**: `<select>` populated from distinct categories present in the loaded data plus an "All" option. Selecting a category fetches `/api/expenses?category=X`; "All" fetches `/api/expenses` (Requirements 3.1-3.2).
- **Total**: after every render, sum the amounts of the displayed rows and update the total card; shows 0 when empty (Requirements 4.1-4.3).
- **Refresh**: after a successful create, re-fetch the current view and re-render; no page reload (Requirement 1.3).

## Error Handling

| Situation | Response |
|-----------|----------|
| Invalid/missing fields, amount <= 0 | HTTP 400, JSON `{"errors": [...]}` from `@RestControllerAdvice` |
| Valid create | HTTP 201 with created `ExpenseDto` |
| Unknown category in filter | HTTP 200 with empty list |
| UI fetch failure | Inline error banner in the page; list left unchanged |

## Testing Strategy

This is simple CRUD with side-effect behavior and UI rendering, so property-based testing is not a good fit; example- and integration-based tests are used instead, and no correctness properties are defined (per steering: JUnit 5 + MockMvc for every endpoint).

- **Controller integration tests** (`@SpringBootTest` + MockMvc against the real H2 context):
  - `POST /api/expenses` valid -> 201, body echoes fields with id (Requirement 1.1).
  - `POST` missing title / negative amount / missing date -> 400 and not persisted (Requirement 1.2).
  - `GET /api/expenses` -> 200 with all seeded expenses (Requirement 2.2).
  - `GET /api/expenses?category=Food` -> 200, only matching rows (Requirement 3.3).
- **Service unit tests** (Mockito): mapping entity<->DTO, positive-amount check, filter delegation.
- **UI verification**: manual smoke test — open `http://localhost:8080/index.html`, add an expense, confirm it appears without reload, filter by category, confirm total updates; empty state shown with clean database.

Test strategy mapping: Requirements 1, 2, 3, 3.3, 5 are covered by integration tests; Requirements 4, 2.1, 2.3, 6.3 are covered by the manual UI smoke test; Requirement 5.2 is implicitly covered by every integration test booting against auto-created H2 schema; Requirement 6 is enforced by code review of the layered structure.
