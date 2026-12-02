# SpendWiseService

A Java and Spring Boot REST API for expense tracking, using PostgreSQL for persistent data.

## Features

- Register and sign in with email and password.
- Issue short-lived JWT access tokens; passwords are stored with BCrypt hashes.
- Create, list, update, and delete expenses by authenticated user.
- Set a monthly budget and read a monthly spending summary.
- Validate request data and return consistent HTTP errors.
- Keep database schema changes in Flyway migrations.
- Run the integration suite against in-memory H2; use PostgreSQL locally through Docker Compose.

## Stack

| Area | Technology |
| --- | --- |
| Language | Java 21 |
| Framework | Spring Boot 4.2 |
| API | Spring MVC, REST, Jakarta Validation |
| Persistence | Spring Data JPA, PostgreSQL 17 |
| Database changes | Flyway |
| Authentication | Spring Security, OAuth2 Resource Server, JWT, BCrypt |
| Tests | JUnit 5, Spring MockMvc, H2 |
| Build | Maven Wrapper |

## API routes

Except for sign-up, sign-in, and health, routes require `Authorization: Bearer <accessToken>`.

| Method | Route | Purpose |
| --- | --- | --- |
| `POST` | `/api/v1/auth/register` | Create an account and receive a token |
| `POST` | `/api/v1/auth/login` | Sign in and receive a token |
| `GET` | `/api/v1/expenses?month=2026-12` | List the signed-in user's expenses for a month; month defaults to the current month |
| `POST` | `/api/v1/expenses` | Add an expense |
| `GET` | `/api/v1/expenses/{expenseId}` | Get one of the signed-in user's expenses |
| `PUT` | `/api/v1/expenses/{expenseId}` | Update an expense |
| `DELETE` | `/api/v1/expenses/{expenseId}` | Delete an expense |
| `GET` | `/api/v1/budgets/{yyyy-MM}` | Get a monthly budget |
| `PUT` | `/api/v1/budgets/{yyyy-MM}` | Set or update a monthly budget |
| `GET` | `/api/v1/summary/{yyyy-MM}` | Get budget, spending, remaining amount, and expense count |
| `GET` | `/actuator/health` | Health check |

Example expense body:

```json
{
  "amount": 125.50,
  "category": "FOOD",
  "spentOn": "2026-12-02",
  "note": "Lunch"
}
```

Supported categories: `FOOD`, `TRAVEL`, `SHOPPING`, `BILLS`, `HEALTH`, `ENTERTAINMENT`, and `OTHER`.

## Run locally

Requirements: Java 21 and Docker Desktop (for PostgreSQL).

1. Copy `.env.example` to `.env` and change the local database password if you want.
2. Start PostgreSQL:

   ```bash
   docker compose up -d postgres
   ```

3. Run the app from IntelliJ by opening this project and running `SpendWiseServiceApplication`, or run:

   ```bash
   ./mvnw spring-boot:run
   ```

The `dev` profile is the default for local use. It has a development-only signing key. Set `SPENDWISE_JWT_SECRET` to a random value of at least 32 bytes for any shared environment. Never use the development profile or its default key in a deployed service.

Database settings can be changed with `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`. Flyway applies the schema on startup.

## Tests

Run the unit and HTTP integration tests without Docker or PostgreSQL:

```bash
./mvnw test
```

## Project layout

```text
src/main/java/com/sunilshetty/spendwise/
  auth/       registration, login, and JWT creation
  budget/     monthly budget API and persistence
  config/     stateless API security and JWT validation
  core/       shared API error responses
  expense/    expense API, validation, and persistence
  summary/    monthly totals and budget calculation
  user/       account model and repository
src/main/resources/db/migration/  PostgreSQL schema migrations
src/test/                         H2-backed API flow and calculation tests
```
