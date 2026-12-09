# Requirements Document

## Introduction

This document specifies a full-stack Personal Expense Tracker built on the existing Spring Boot skeleton in this repository. The application lets a user record expenses (title, amount, category, date), browse them in a single-page web UI, filter the list by category, and see the total amount spent. The backend exposes REST APIs over Spring Data JPA with an H2 in-memory database, and the frontend is a single static HTML page styled with Tailwind CSS via CDN.

## Glossary

- **Expense**: A single spending record consisting of a title, amount, category, and date.
- **Category**: A free-text classification of an expense (e.g. Food, Transport, Bills).
- **Expense Tracker**: The Spring Boot application providing REST APIs and the single-page UI.
- **REST API**: HTTP endpoints exposed by the backend under `/api/expenses`.
- **UI**: The single-page application served from `src/main/resources/static/index.html`.
- **H2**: The embedded in-memory relational database used for persistence.
- **Total Spent**: The sum of the amounts of the expenses currently visible in the UI list.

## Requirements

### Requirement 1: Create Expense

**User Story:** As a user, I want to record an expense with a title, amount, category, and date so that I can track my spending.

The system shall allow a user to create an expense.

#### Acceptance Criteria

1.1 WHEN the user submits an expense with a title, a positive amount, a category, and a date via the UI form, THE system SHALL persist the expense and return HTTP 201 with the created expense as JSON.

1.2 IF the user submits an expense with a missing title, a missing category, a missing date, or an amount that is not a positive number, THEN THE system SHALL reject the request with HTTP 400 and an error message, and SHALL NOT persist the expense.

1.3 WHEN an expense is created successfully, THE UI SHALL show the new expense in the list without requiring a page reload.

### Requirement 2: View All Expenses

**User Story:** As a user, I want to see all my expenses in a list so that I can review my spending history.

The system shall allow a user to view all recorded expenses.

#### Acceptance Criteria

2.1 WHEN the user opens the UI, THE system SHALL fetch and display every persisted expense in a list showing title, amount, category, and date.

2.2 WHEN the user requests `GET /api/expenses`, THE system SHALL return HTTP 200 with a JSON array of all persisted expenses.

2.3 WHILE no expenses exist, THE UI SHALL display an empty-state message instead of an empty table.

### Requirement 3: Filter by Category

**User Story:** As a user, I want to filter my expenses by category so that I can focus on a specific kind of spending.

The system shall allow a user to filter expenses by category.

#### Acceptance Criteria

3.1 WHEN the user selects a category filter, THE system SHALL display only expenses whose category matches the selection.

3.2 WHEN the user clears or selects "All" as the category filter, THE system SHALL display all expenses.

3.3 WHEN the user requests `GET /api/expenses?category=<value>`, THE system SHALL return HTTP 200 with only expenses matching that category.

### Requirement 4: Total Spent

**User Story:** As a user, I want to see the total spent for the expenses in view so that I know how much I have spent overall or per category.

The system shall show the user the total amount spent for the expenses currently displayed.

#### Acceptance Criteria

4.1 WHEN expenses are displayed in the UI, THE system SHALL show the sum of their amounts as the total spent.

4.2 WHEN the category filter is active, THE system SHALL show the total of the filtered expenses only.

4.3 WHILE no expenses match the current view, THE system SHALL show a total of 0.

### Requirement 5: Persistence in H2

**User Story:** As a developer, I want expenses stored in H2 with an automatically created schema so that the application runs with zero database setup.

The system shall persist expenses in H2 and expose the schema appropriately.

#### Acceptance Criteria

5.1 THE system SHALL store expenses in H2 with fields for id, title, amount, category, and date, with amount held as a decimal type and date as a calendar date.

5.2 WHEN the application starts, THE system SHALL create the database schema automatically from the JPA entities.

### Requirement 6: Architectural Rules

**User Story:** As a developer, I want the codebase to follow the project's layered architecture and coding rules so that it stays consistent and maintainable.

The system shall follow the project's architectural rules.

#### Acceptance Criteria

6.1 THE system SHALL use a layered architecture (controller -> service -> repository -> model/dto) and SHALL NOT expose JPA entities in controller responses; DTO records SHALL be used instead.

6.2 THE system SHALL use constructor injection with `private final` fields.

6.3 THE system SHALL serve the single-page UI from `src/main/resources/static/index.html` styled with Tailwind CSS via CDN and vanilla JavaScript.
