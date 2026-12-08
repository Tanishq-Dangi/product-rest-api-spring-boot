# Product REST API

A production-ready Spring Boot 3 REST API built with Java 21, demonstrating clean architecture patterns including Controller-Service-Repository separation, DTO validation, global exception handling, and proper HTTP status codes.

## Overview

This project implements a product management REST API with full CRUD operations, search capabilities, filtering, and pagination. It follows Spring Boot best practices and SOLID principles, making it suitable as a reference implementation or starting point for production applications.

## Technologies

| Technology | Version |
|------------|---------|
| Java | 21 |
| Spring Boot | 3.3.4 |
| Spring Data JPA | 3.3.4 |
| H2 Database | In-memory (runtime) |
| ModelMapper | 3.2.2 |
| Maven | 3.9+ |
| JUnit 5 | Jupiter |
| Mockito | 5.13.0 |
| AssertJ | 3.26.3 |

## Features

- **Full CRUD Operations**: Create, read, update, delete products
- **Search & Filtering**: Search by name, filter by price range, low-stock alerts
- **Pagination & Sorting**: Configurable page size, page number, sort field and direction
- **Input Validation**: Bean Validation (JSR-380) on request DTOs
- **Global Exception Handling**: Centralized error responses with consistent format
- **H2 Console**: In-browser database inspection during development
- **Actuator Endpoints**: Health, metrics, and Prometheus monitoring
- **Comprehensive Tests**: Unit and integration tests with Mockito and AssertJ

## Project Structure

```
src/main/java/com/example/demo/
├── DemoApplication.java              # Application entry point
├── config/
│   └── ModelMapperConfig.java        # ModelMapper configuration
├── controller/
│   └── ProductController.java        # REST endpoints
├── domain/
│   └── Product.java                  # JPA Entity
├── dto/
│   ├── ProductRequestDto.java        # Request DTO with validation
│   ├── ProductResponseDto.java       # Response DTO
│   └── PageResponseDto.java          # Paginated response wrapper
├── exception/
│   ├── ResourceNotFoundException.java
│   ├── DuplicateResourceException.java
│   ├── ErrorResponseDto.java         # Standardized error response
│   └── GlobalExceptionHandler.java   # Global exception handling
├── repository/
│   └── ProductRepository.java        # Spring Data JPA repository
└── service/
    └── ProductService.java           # Business logic layer

src/test/java/com/example/demo/
├── controller/
│   └── ProductControllerTest.java    # Controller layer tests
├── exception/
│   └── GlobalExceptionHandlerTest.java # Exception handler tests
└── service/
    └── ProductServiceTest.java       # Service layer tests
```

## API Endpoints

**Base URL**: `http://localhost:8080/api/api/v1/products`

> **Important**: The application defines a servlet context path of `/api` in `application.yml` (`server.servlet.context-path: /api`), and the controller maps to `/api/v1/products`. The effective runtime base URL is therefore `/api/api/v1/products`.

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/api/v1/products` | Get all products (paginated, sortable) |
| GET | `/api/api/v1/products/{id}` | Get product by ID |
| GET | `/api/api/v1/products/name/{name}` | Get product by name (case-insensitive) |
| POST | `/api/api/v1/products` | Create new product |
| PUT | `/api/api/v1/products/{id}` | Update product |
| DELETE | `/api/api/v1/products/{id}` | Delete product |
| GET | `/api/api/v1/products/search?name={name}` | Search products by name (partial match) |
| GET | `/api/api/v1/products/price-range?minPrice={min}&maxPrice={max}` | Find products within price range |
| GET | `/api/api/v1/products/low-stock?threshold={threshold}` | Find products with stock quantity ≤ threshold |

### Query Parameters

**Pagination & Sorting** (applies to `/products`):
| Parameter | Default | Description |
|-----------|---------|-------------|
| `page` | 0 | Zero-based page index |
| `size` | 20 | Number of elements per page |
| `sortBy` | id | Field to sort by |
| `sortDir` | asc | Sort direction: `asc` or `desc` |

**Filtering**:
| Endpoint | Parameters |
|----------|------------|
| `/search` | `name` (required), `page`, `size` |
| `/price-range` | `minPrice`, `maxPrice` (required), `page`, `size` |
| `/low-stock` | `threshold` (default: 10), `page`, `size` |

## Request & Response Examples

### Create Product
**POST** `/api/api/v1/products`
```json
{
  "name": "Laptop Pro",
  "description": "High-performance laptop",
  "price": 1299.99,
  "stockQuantity": 50
}
```

**Response (201 Created)**
```json
{
  "id": 1,
  "name": "Laptop Pro",
  "description": "High-performance laptop",
  "price": 1299.99,
  "stockQuantity": 50,
  "createdAt": "2024-01-15T10:30:00Z",
  "updatedAt": "2024-01-15T10:30:00Z"
}
```

### Get All Products (Paginated)
**GET** `/api/api/v1/products?page=0&size=10&sortBy=name&sortDir=asc`

**Response (200 OK)**
```json
{
  "content": [
    {
      "id": 1,
      "name": "Laptop Pro",
      "description": "High-performance laptop",
      "price": 1299.99,
      "stockQuantity": 50,
      "createdAt": "2024-01-15T10:30:00Z",
      "updatedAt": "2024-01-15T10:30:00Z"
    }
  ],
  "pageNumber": 0,
  "pageSize": 10,
  "totalElements": 1,
  "totalPages": 1,
  "first": true,
  "last": true,
  "empty": false
}
```

### Error Response Format
All error responses follow a consistent structure:
```json
{
  "timestamp": "2024-01-15T10:30:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/api/v1/products",
  "validationErrors": {
    "name": "Product name is required",
    "price": "Price must be positive"
  }
}
```

## Validation Rules

| Field | Constraints |
|-------|-------------|
| `name` | Required, 2–100 characters, unique |
| `description` | Optional, max 500 characters |
| `price` | Required, positive decimal |
| `stockQuantity` | Required, non-negative integer |

## Exception Handling & HTTP Status Codes

| Code | Scenario |
|------|----------|
| 200 | Successful GET, PUT |
| 201 | Successful POST |
| 204 | Successful DELETE |
| 400 | Validation error, malformed JSON, missing/invalid parameters |
| 404 | Resource not found |
| 409 | Duplicate resource (product name conflict) |
| 500 | Internal server error |

The `GlobalExceptionHandler` class handles all exceptions and returns standardized `ErrorResponseDto` payloads.

## H2 Database Console

- **URL**: `http://localhost:8080/api/h2-console`
- **JDBC URL**: `jdbc:h2:mem:productdb`
- **Username**: `sa`
- **Password**: (empty)

The console is enabled in development profile for database inspection.

## Actuator Endpoints

| Endpoint | Description |
|----------|-------------|
| `/api/actuator/health` | Application health status |
| `/api/actuator/metrics` | Application metrics |
| `/api/actuator/prometheus` | Prometheus-formatted metrics |

## Building & Running

### Prerequisites
- Java 21+
- Maven 3.9+

### Commands
```bash
# Build the project
mvn clean compile

# Run tests
mvn test

# Package as JAR
mvn clean package

# Run the application
mvn spring-boot:run
```

The API will be available at `http://localhost:8080/api/api/v1/products`

## Running Tests

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=ProductServiceTest

# Run with verbose output
mvn test -q
```

### Test Summary (Latest Run)
- **Total Tests**: 25
- **Passed**: 25
- **Failed**: 0
- **Errors**: 0

Test breakdown:
- `ProductServiceTest`: 12 tests (CRUD, search, price-range, low-stock boundary tests)
- `ProductControllerTest`: 12 tests (all endpoints + validation + error handling)
- `GlobalExceptionHandlerTest`: 4 tests (validation, not found, missing params, type mismatch)

All low-stock boundary tests pass:
- Stock below threshold (5 ≤ 10) → **included**
- Stock equal to threshold (10 ≤ 10) → **included**
- Stock above threshold (15 ≤ 10) → **excluded**

## Design Principles

- **SOLID**: Single responsibility, dependency inversion via repository interfaces
- **Clean Architecture**: Controller → Service → Repository separation
- **Validation First**: Bean Validation on DTOs at API boundary
- **Centralized Errors**: `@RestControllerAdvice` for consistent error responses
- **Efficient Pagination**: Spring Data `Pageable` for large dataset handling
- **DTO Mapping**: ModelMapper for Entity↔DTO conversion with strict matching

## License

This project is intended for educational and portfolio purposes.