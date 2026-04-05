# Finance Data Processing and Access Control Backend

A well-structured backend API for a **Finance Dashboard System** built with Java 21, Spring Boot 3, and H2 embedded database. The system supports user management with role-based access control (RBAC), financial records CRUD with filtering/pagination, and dashboard analytics with summary and trend data.

---

## Table of Contents

- [Tech Stack](#tech-stack)
- [Architecture](#architecture)
- [Getting Started](#getting-started)
- [API Documentation](#api-documentation)
- [Authentication](#authentication)
- [Role-Based Access Control](#role-based-access-control)
- [API Endpoints](#api-endpoints)
- [Data Model](#data-model)
- [Features](#features)
- [Testing](#testing)
- [Assumptions & Design Decisions](#assumptions--design-decisions)
- [Project Structure](#project-structure)

---

## Tech Stack

| Technology | Purpose |
|---|---|
| **Java 21** | Programming language |
| **Spring Boot 3.2.5** | Application framework |
| **Spring Security** | Authentication & authorization |
| **Spring Data JPA** | Data persistence & ORM |
| **H2 Database** | Embedded relational database (file-based, persisted) |
| **JWT (jjwt 0.12.5)** | Stateless token-based authentication |
| **Jakarta Validation** | Input validation |
| **Lombok** | Boilerplate reduction |
| **SpringDoc OpenAPI** | Auto-generated Swagger documentation |
| **JUnit 5 + MockMvc** | Unit and integration testing |
| **Gradle** | Build tool |

---

## Architecture

The project follows a **layered architecture** with clear separation of concerns:

```
Controller Layer  →  Handles HTTP requests, validation, response formatting
       ↓
Service Layer     →  Contains business logic, orchestrates operations
       ↓
Repository Layer  →  Data access, custom queries, persistence
       ↓
Entity Layer      →  JPA entities, enums, data model
```

**Cross-cutting concerns** are handled through:
- **Security Filters** — JWT authentication filter intercepts every request
- **RBAC Middleware** — `@PreAuthorize` annotations enforce role-based access at controller level
- **Global Exception Handler** — `@RestControllerAdvice` provides consistent error responses
- **Rate Limiting Filter** — IP-based request throttling (60 req/min)

---

## Getting Started

### Prerequisites

- **Java 21** or higher
- **Gradle 7.6+** (or use the included Gradle wrapper)

### Setup & Run

```bash
# 1. Clone the repository
git clone <repository-url>
cd finance-backend

# 2. Build the project
gradle build

# 3. Run the application
gradle bootRun
```

The server starts at `http://localhost:8080`.

### Quick Access

| Resource | URL |
|---|---|
| API Base | http://localhost:8080/api |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| H2 Console | http://localhost:8080/h2-console |
| Health Check | http://localhost:8080/api/health |

### H2 Console Access

- **JDBC URL**: `jdbc:h2:file:./data/financedb`
- **Username**: `sa`
- **Password**: *(empty)*

### Seeded Test Accounts

The application automatically seeds sample data on first run:

| Role | Email | Password |
|---|---|---|
| **Admin** | admin@finance.com | admin123 |
| **Analyst** | analyst@finance.com | analyst123 |
| **Viewer** | viewer@finance.com | viewer123 |

---

## API Documentation

Full interactive API documentation is available via **Swagger UI** at:

```
http://localhost:8080/swagger-ui.html
```

OpenAPI JSON spec is available at:

```
http://localhost:8080/api-docs
```

---

## Authentication

The API uses **JWT (JSON Web Tokens)** for stateless authentication.

### Flow

1. **Register** or **Login** to receive a JWT token
2. Include the token in the `Authorization` header for subsequent requests:
   ```
   Authorization: Bearer <your-jwt-token>
   ```
3. Tokens expire after **24 hours**

### Example

```bash
# Register
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name": "John Doe", "email": "john@example.com", "password": "secret123"}'

# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email": "admin@finance.com", "password": "admin123"}'
```

---

## Role-Based Access Control

| Action | Viewer | Analyst | Admin |
|---|:---:|:---:|:---:|
| View records | Yes | Yes | Yes |
| View recent activity | Yes | Yes | Yes |
| View dashboard summary | No | Yes | Yes |
| View category totals | No | Yes | Yes |
| View monthly trends | No | Yes | Yes |
| Create records | No | No | Yes |
| Update records | No | No | Yes |
| Delete records (soft) | No | No | Yes |
| Manage users | No | No | Yes |
| Assign roles | No | No | Yes |
| Activate/deactivate users | No | No | Yes |

**Implementation**: Access control is enforced using Spring Security's `@PreAuthorize` annotations on controller methods, backed by JWT authentication and role-based authorities.

---

## API Endpoints

### Authentication

| Method | Endpoint | Description | Auth |
|---|---|---|---|
| POST | `/api/auth/register` | Register new user (default: VIEWER) | No |
| POST | `/api/auth/login` | Login and receive JWT token | No |

### Users

| Method | Endpoint | Description | Role |
|---|---|---|---|
| GET | `/api/users` | List all users | Admin |
| GET | `/api/users/me` | Get current user profile | Any |
| GET | `/api/users/{id}` | Get user by ID | Admin |
| PUT | `/api/users/{id}` | Update user name/email | Admin |
| PATCH | `/api/users/{id}/role` | Change user role | Admin |
| PATCH | `/api/users/{id}/status` | Activate/deactivate user | Admin |
| DELETE | `/api/users/{id}` | Delete user | Admin |

### Financial Records

| Method | Endpoint | Description | Role |
|---|---|---|---|
| GET | `/api/records` | List records (with filtering & pagination) | Any |
| GET | `/api/records/{id}` | Get single record | Any |
| POST | `/api/records` | Create new record | Admin |
| PUT | `/api/records/{id}` | Update record | Admin |
| DELETE | `/api/records/{id}` | Soft-delete record | Admin |

**Query Parameters for GET /api/records:**

| Param | Type | Description |
|---|---|---|
| `type` | INCOME / EXPENSE | Filter by record type |
| `category` | SALARY, FOOD, etc. | Filter by category |
| `startDate` | YYYY-MM-DD | Filter from date |
| `endDate` | YYYY-MM-DD | Filter to date |
| `search` | String | Search in description |
| `page` | Integer (default: 0) | Page number |
| `size` | Integer (default: 10) | Page size |

### Dashboard

| Method | Endpoint | Description | Role |
|---|---|---|---|
| GET | `/api/dashboard/summary` | Full summary (income, expenses, net, categories, recent) | Analyst, Admin |
| GET | `/api/dashboard/category-totals` | Category-wise breakdown | Analyst, Admin |
| GET | `/api/dashboard/trends?months=12` | Monthly income vs expense trends | Analyst, Admin |
| GET | `/api/dashboard/recent?limit=10` | Recent financial activity | Any |

### Other

| Method | Endpoint | Description | Auth |
|---|---|---|---|
| GET | `/api/health` | Health check | No |

---

## Data Model

### User

| Field | Type | Constraints |
|---|---|---|
| id | Long | Auto-generated PK |
| email | String | Unique, not null |
| password | String | BCrypt hashed, not null |
| name | String | Not null |
| role | Enum | VIEWER, ANALYST, ADMIN |
| status | Enum | ACTIVE, INACTIVE |
| createdAt | DateTime | Auto-generated |
| updatedAt | DateTime | Auto-updated |

### FinancialRecord

| Field | Type | Constraints |
|---|---|---|
| id | Long | Auto-generated PK |
| amount | BigDecimal(15,2) | Not null, > 0 |
| type | Enum | INCOME, EXPENSE |
| category | Enum | SALARY, FREELANCE, INVESTMENTS, FOOD, TRANSPORT, UTILITIES, ENTERTAINMENT, HEALTHCARE, EDUCATION, SHOPPING, RENT, OTHER |
| date | LocalDate | Not null |
| description | String | Max 500 chars |
| createdBy | User (FK) | ManyToOne relationship |
| deletedAt | DateTime | Null = active (soft delete) |
| createdAt | DateTime | Auto-generated |
| updatedAt | DateTime | Auto-updated |

---

## Features

### Core Features
- **User & Role Management** — Full CRUD with role assignment and status toggling
- **Financial Records** — Create, read, update, and soft-delete transactions
- **Dashboard Analytics** — Total income/expenses, net balance, category breakdown, monthly trends
- **Access Control** — Role-based endpoint protection (Viewer < Analyst < Admin)
- **Input Validation** — Jakarta Bean Validation on all request DTOs
- **Error Handling** — Global exception handler with consistent JSON error responses and proper HTTP status codes

### Optional Enhancements Implemented
- **JWT Authentication** — Stateless token-based auth with 24-hour expiry
- **Pagination** — Configurable page/size on record listing
- **Search** — Full-text search on record descriptions
- **Soft Delete** — Records are marked as deleted (preserving data) rather than permanently removed
- **Rate Limiting** — IP-based throttling at 60 requests/minute
- **API Documentation** — Auto-generated Swagger UI via SpringDoc OpenAPI
- **Unit & Integration Tests** — 26 test cases covering controllers and services
- **Database Seeding** — Auto-populated sample data for quick testing

---

## Testing

```bash
# Run all tests
gradle test

# Run with verbose output
gradle test --info
```

### Test Coverage

| Test Class | Tests | Focus |
|---|---|---|
| `AuthControllerTest` | 5 | Registration, login, validation, duplicate handling |
| `RecordControllerTest` | 8 | CRUD, RBAC enforcement, pagination, validation |
| `DashboardControllerTest` | 6 | Summary access, trends, role-based restrictions |
| `UserServiceTest` | 8 | User CRUD, role/status updates, error cases |
| `FinancialRecordServiceTest` | 7 | Record CRUD, filtering, soft delete, search |

---

## Assumptions & Design Decisions

1. **H2 File-Based Database**: Chose H2 with file persistence (`./data/financedb`) for zero-setup local development while still providing SQL compliance. Data persists across restarts. Easily swappable to PostgreSQL/MySQL by changing `application.yml`.

2. **New users default to VIEWER role**: Self-registered users get the least-privilege role. Only admins can promote users to ANALYST or ADMIN.

3. **Soft Delete for Records**: Financial records use soft delete (`deletedAt` timestamp) instead of hard delete, preserving audit trails — a common practice in financial systems.

4. **BigDecimal for Amounts**: Using `BigDecimal` instead of `double` for monetary values to avoid floating-point precision issues.

5. **Centralized Error Handling**: A single `@RestControllerAdvice` handles all exceptions, ensuring every API response follows the same `{success, message, data, timestamp}` structure.

6. **Stateless Authentication**: JWT tokens with no server-side session storage, making the API horizontally scalable.

7. **Rate Limiting**: Simple IP-based rate limiting (60 req/min) implemented as a servlet filter. In production, this would be replaced by a distributed solution like Redis-backed rate limiting.

8. **Category as Enum**: Categories are defined as a fixed enum for data consistency. In a production system, this could be a separate table for dynamic management.

9. **CORS Open**: CORS is configured to allow all origins for development convenience. Should be restricted in production.

---

## Project Structure

```
src/main/java/com/finance/backend/
├── FinanceBackendApplication.java      # Spring Boot entry point
├── config/
│   ├── SecurityConfig.java             # Spring Security + JWT configuration
│   ├── OpenApiConfig.java              # Swagger/OpenAPI configuration
│   └── RateLimitFilter.java            # IP-based rate limiting
├── controller/
│   ├── AuthController.java             # Registration & login endpoints
│   ├── UserController.java             # User management endpoints
│   ├── FinancialRecordController.java  # Financial record CRUD endpoints
│   ├── DashboardController.java        # Analytics & summary endpoints
│   └── HealthController.java           # Health check endpoint
├── dto/
│   ├── request/                        # Validated request objects
│   │   ├── RegisterRequest.java
│   │   ├── LoginRequest.java
│   │   ├── CreateRecordRequest.java
│   │   ├── UpdateRecordRequest.java
│   │   ├── UpdateUserRequest.java
│   │   ├── UpdateUserRoleRequest.java
│   │   └── UpdateUserStatusRequest.java
│   └── response/                       # Response objects
│       ├── ApiResponse.java            # Generic wrapper
│       ├── AuthResponse.java
│       ├── UserResponse.java
│       ├── RecordResponse.java
│       ├── PaginatedResponse.java
│       ├── DashboardSummaryResponse.java
│       ├── CategoryTotal.java
│       └── MonthlyTrendResponse.java
├── entity/
│   ├── User.java                       # User JPA entity
│   ├── FinancialRecord.java            # Financial record JPA entity
│   └── enums/
│       ├── Role.java                   # VIEWER, ANALYST, ADMIN
│       ├── UserStatus.java             # ACTIVE, INACTIVE
│       ├── RecordType.java             # INCOME, EXPENSE
│       └── Category.java              # 12 financial categories
├── exception/
│   ├── GlobalExceptionHandler.java     # Centralized error handling
│   ├── ResourceNotFoundException.java
│   ├── DuplicateResourceException.java
│   └── BadRequestException.java
├── repository/
│   ├── UserRepository.java
│   └── FinancialRecordRepository.java  # Custom queries for analytics
├── security/
│   ├── JwtTokenProvider.java           # JWT token generation & validation
│   ├── JwtAuthenticationFilter.java    # Request filter for JWT extraction
│   └── CustomUserDetailsService.java   # Loads user details from DB
├── seed/
│   └── DataSeeder.java                 # Sample data initialization
└── service/
    ├── AuthService.java                # Registration & login business logic
    ├── UserService.java                # User CRUD, role & status management
    ├── FinancialRecordService.java     # Record CRUD, filtering, soft delete
    └── DashboardService.java           # Summary, category totals, trends


src/test/java/com/finance/backend/
├── controller/
│   ├── AuthControllerTest.java         # Auth integration tests
│   ├── RecordControllerTest.java       # Record CRUD + RBAC tests
│   └── DashboardControllerTest.java    # Dashboard + RBAC tests
└── service/
    ├── UserServiceTest.java            # User service unit tests
    └── FinancialRecordServiceTest.java # Record service unit tests
```

---

## Response Format

All API responses follow a consistent structure:

```json
{
    "success": true,
    "message": "Success",
    "data": { ... },
    "timestamp": "2025-01-15T10:30:00"
}
```

Error responses:

```json
{
    "success": false,
    "message": "User not found with id: '99'",
    "timestamp": "2025-01-15T10:30:00"
}
```

Validation errors:

```json
{
    "success": false,
    "message": "Validation failed",
    "data": {
        "email": "Invalid email format",
        "password": "Password must be between 6 and 100 characters"
    },
    "timestamp": "2025-01-15T10:30:00"
}
```
