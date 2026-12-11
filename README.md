# IT Helpdesk & Ticket Management API

A clean, modular **Java 17 & Spring Boot 3** RESTful backend service designed for internal IT Operations. It manages employee support tickets, agent assignment workflows, threaded ticket comments, dynamic filtering with pagination, and real-time operational analytics.

---

## Tech Stack
- **Language:** Java 17
- **Framework:** Spring Boot 3.3.5 (Spring Web, Spring Data JPA, Spring Validation)
- **Database:** H2 (In-Memory for instant local demo) & MySQL 8+ (via Spring Profiles)
- **API Documentation:** Swagger / OpenAPI 3 (`springdoc-openapi`)
- **Testing:** JUnit 5 & Mockito
- **Build Tool:** Apache Maven

---

## Architecture Overview

```
Client (Postman / Swagger UI)
        │
        ▼
┌───────────────────┐
│   Controller      │  -> Request routing, Jakarta Bean Validation (@Valid), HTTP Status codes
└────────┬──────────┘
         ▼
┌───────────────────┐
│     Service       │  -> Business rules, workflow transitions, DTO mapping, @Transactional
└────────┬──────────┘
         ▼
┌───────────────────┐
│    Repository     │  -> Spring Data JPA, Custom JPQL Filtering, Pagination & Sorting
└────────┬──────────┘
         ▼
┌───────────────────┐
│  Database (SQL)   │  -> Relational tables: users, tickets, ticket_comments
└───────────────────┘
```

### Key Engineering Highlights
- **DTO Pattern using Java 17 Records:** Decouples JPA entities from API contracts.
- **Role-Aware Business Rules:**
  - Tickets can only be assigned to `SUPPORT_AGENT` or `ADMIN` roles.
  - Assigning an `OPEN` ticket automatically transitions it to `IN_PROGRESS`.
  - Unassigned tickets cannot be marked as `RESOLVED`.
  - `CLOSED` tickets block comments/reassignment until explicitly reopened.
- **Global Exception Handling (`@RestControllerAdvice`):** Standardized JSON error responses with field-level validation feedback.
- **Pagination, Sorting & Dynamic JPQL Filtering:** Query tickets by `status`, `priority`, `category`, and `assignedToId` simultaneously.
- **Auto-Seeded Demo Data:** Pre-populates realistic users, tickets, and comments on startup via `CommandLineRunner`.

---

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/users` | Register an employee, support agent, or admin |
| `GET` | `/api/users?role=SUPPORT_AGENT` | List all users (optional role filter) |
| `GET` | `/api/users/{id}` | Fetch user by ID |
| `POST` | `/api/tickets` | Raise a new IT support ticket |
| `GET` | `/api/tickets` | List tickets with filters (`status`, `priority`, `category`, `assignedToId`) & pagination |
| `GET` | `/api/tickets/{id}` | Get full ticket details including comment history |
| `PATCH` | `/api/tickets/{id}/assign` | Assign a ticket to an IT Support Agent |
| `PATCH` | `/api/tickets/{id}/status` | Update ticket workflow status |
| `POST` | `/api/tickets/{id}/comments` | Add a comment to a ticket |
| `DELETE` | `/api/tickets/{id}` | Delete a ticket |
| `GET` | `/api/analytics/summary` | Get dashboard metrics grouped by status, priority, and category |

---

## How to Run Locally

### Prerequisites
- Java 17+ installed (`java -version`)
- Maven 3.8+ installed (`mvn -version`)

### 1. Run with Default H2 Database (Zero Setup)
```bash
mvn spring-boot:run
```
Once started, open:
- **Interactive Swagger UI:** http://localhost:8080/swagger-ui.html
- **H2 Database Console:** http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:mem:helpdeskdb`, User: `sa`, Password: *(empty)*)

### 2. Run with MySQL
Update credentials in `src/main/resources/application-mysql.properties`, then run:
```bash
mvn spring-boot:run -Dspring-boot.run.arguments=--spring.profiles.active=mysql
```

### 3. Run Unit Tests
```bash
mvn test
```

### 4. Postman Testing
Import `postman_collection.json` directly into Postman to test all endpoints with pre-filled payloads.
