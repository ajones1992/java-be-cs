# Product API Architecture Documentation

## Table of Contents

1. [Overview](#overview)
2. [Architecture](#architecture)
3. [Project Structure](#project-structure)
4. [Components](#components)
5. [API Reference](#api-reference)
6. [Data Models](#data-models)
7. [Configuration](#configuration)
8. [Testing](#testing)
9. [Error Handling](#error-handling)
10. [Running the Application](#running-the-application)

---

## Overview

The Product API is a proof-of-concept RESTful service built with **Java 21** and **Spring Boot 3.4**. It demonstrates a common enterprise pattern: **data aggregation from multiple sources**.

### Purpose

This API serves product information by combining data from two distinct sources:

1. **Internal Product Details API** - Provides product metadata like name, description, and category
2. **MongoDB Pricing Store** - Contains pricing information like price and currency

When a client requests product information, the API fetches data from both sources and returns a unified response.

### Key Features

- **Data Aggregation** - Combines data from HTTP API and NoSQL database
- **Non-blocking HTTP Client** - Uses Spring WebFlux WebClient
- **Testcontainers Integration** - Docker-based MongoDB for testing
- **Comprehensive Error Handling** - Consistent error responses across all endpoints
- **Validation** - Request validation using Jakarta Bean Validation

---

## Architecture

### High-Level Architecture

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                              Client Request                                  │
│                         GET /api/products/{productId}                        │
└─────────────────────────────────────────────────────────────────────────────┘
                                      │
                                      ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                         Product API - Spring Boot                            │
│  ┌─────────────────────────────────────────────────────────────────────────┐│
│  │                        ProductController                                 ││
│  │                    @GetMapping, @PutMapping                              ││
│  └─────────────────────────────────────────────────────────────────────────┘│
│                                      │                                       │
│                                      ▼                                       │
│  ┌─────────────────────────────────────────────────────────────────────────┐│
│  │                         ProductService                                   ││
│  │              Orchestrates calls to both data sources                     ││
│  └─────────────────────────────────────────────────────────────────────────┘│
│           │                                              │                   │
│           ▼                                              ▼                   │
│  ┌─────────────────────┐                    ┌─────────────────────────────┐ │
│  │ ProductDetailsClient│                    │   PricingRepository         │ │
│  │   WebClient HTTP    │                    │   Spring Data MongoDB       │ │
│  └─────────────────────┘                    └─────────────────────────────┘ │
└─────────────────────────────────────────────────────────────────────────────┘
           │                                              │
           ▼                                              ▼
┌─────────────────────────┐                  ┌─────────────────────────────────┐
│  Mock Internal API      │                  │         MongoDB                 │
│  /internal/products/{id}│                  │   product_pricing collection    │
└─────────────────────────┘                  └─────────────────────────────────┘
```

### Data Flow

```mermaid
sequenceDiagram
    participant Client
    participant ProductController
    participant ProductService
    participant ProductDetailsClient
    participant MockInternalAPI
    participant PricingRepository
    participant MongoDB

    Client->>ProductController: GET /api/products/PROD-001
    ProductController->>ProductService: getProductById - PROD-001
    
    par Fetch Product Details
        ProductService->>ProductDetailsClient: getProductDetails - PROD-001
        ProductDetailsClient->>MockInternalAPI: HTTP GET /internal/products/PROD-001
        MockInternalAPI-->>ProductDetailsClient: ProductDetailsResponse
        ProductDetailsClient-->>ProductService: name, description, category
    and Fetch Pricing
        ProductService->>PricingRepository: findByProductId - PROD-001
        PricingRepository->>MongoDB: Query product_pricing
        MongoDB-->>PricingRepository: PricingInfo document
        PricingRepository-->>ProductService: price, currency
    end
    
    ProductService->>ProductService: Combine data
    ProductService-->>ProductController: ProductResponse
    ProductController-->>Client: JSON Response
```

### Design Patterns Used

| Pattern | Implementation | Purpose |
|---------|----------------|---------|
| **Repository Pattern** | `PricingRepository` | Abstracts data access from business logic |
| **Service Layer** | `ProductService` | Encapsulates business logic and orchestration |
| **DTO Pattern** | `ProductResponse`, `ProductDetailsResponse` | Separates API contracts from domain models |
| **Builder Pattern** | `ProductResponse.Builder` | Fluent object construction |
| **Dependency Injection** | Constructor injection | Loose coupling and testability |

---

## Project Structure

```
src/
├── main/
│   ├── java/com/example/api/
│   │   ├── Application.java              # Spring Boot entry point
│   │   │
│   │   ├── client/                       # HTTP clients for external services
│   │   │   └── ProductDetailsClient.java # WebClient for internal API
│   │   │
│   │   ├── config/                       # Spring configuration
│   │   │   ├── DataInitializer.java      # Sample data loader
│   │   │   └── WebClientConfig.java      # HTTP client configuration
│   │   │
│   │   ├── controller/                   # REST endpoints
│   │   │   ├── ProductController.java    # Public API: /api/products
│   │   │   └── ProductDetailsController.java # Mock internal API
│   │   │
│   │   ├── dto/                          # Data Transfer Objects
│   │   │   ├── ProductDetailsResponse.java # From internal API
│   │   │   └── ProductResponse.java      # Aggregated response
│   │   │
│   │   ├── exception/                    # Exception handling
│   │   │   ├── ErrorResponse.java        # Standard error format
│   │   │   ├── GlobalExceptionHandler.java # Central exception handler
│   │   │   ├── ProductNotFoundException.java
│   │   │   └── ProductServiceException.java
│   │   │
│   │   ├── model/                        # Domain models
│   │   │   └── PricingInfo.java          # MongoDB entity
│   │   │
│   │   ├── repository/                   # Data access
│   │   │   └── PricingRepository.java    # MongoDB repository
│   │   │
│   │   └── service/                      # Business logic
│   │       └── ProductService.java       # Orchestration service
│   │
│   └── resources/
│       └── application.yml               # Application configuration
│
└── test/
    ├── java/com/example/api/
    │   ├── ApplicationTests.java         # Context load test
    │   ├── TestcontainersConfiguration.java # MongoDB container setup
    │   ├── controller/
    │   │   └── ProductControllerIntegrationTest.java
    │   └── service/
    │       └── ProductServiceTest.java   # Unit tests
    │
    └── resources/
        └── application-test.yml          # Test configuration
```

---

## Components

### Application Entry Point

**File**: [`Application.java`](../src/main/java/com/example/api/Application.java)

The main Spring Boot application class. Uses `@SpringBootApplication` which enables:
- Component scanning
- Auto-configuration
- Configuration properties

```java
@SpringBootApplication
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
```

---

### Controllers

#### ProductController

**File**: [`ProductController.java`](../src/main/java/com/example/api/controller/ProductController.java)

The public-facing REST API controller that handles product requests.

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/products/{productId}` | GET | Retrieve aggregated product info |
| `/api/products/{productId}` | PUT | Update product pricing |

**Key Features**:
- Request validation using `@Valid`
- Logging for debugging
- Delegates to `ProductService` for business logic

#### ProductDetailsController

**File**: [`ProductDetailsController.java`](../src/main/java/com/example/api/controller/ProductDetailsController.java)

A mock controller that simulates an internal product details API. In a real system, this would be a separate microservice.

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/internal/products/{productId}` | GET | Get product details |

**Mock Data**:
The controller contains a static `HashMap` with 5 sample products:
- PROD-001: Wireless Headphones
- PROD-002: Mechanical Keyboard
- PROD-003: USB-C Hub
- PROD-004: Webcam HD
- PROD-005: Monitor Stand

---

### Service Layer

#### ProductService

**File**: [`ProductService.java`](../src/main/java/com/example/api/service/ProductService.java)

The central business logic component that orchestrates data aggregation.

**Responsibilities**:
1. Fetch product details from internal API via `ProductDetailsClient`
2. Fetch pricing from MongoDB via `PricingRepository`
3. Combine data into `ProductResponse`
4. Handle pricing updates

**Methods**:

| Method | Description |
|--------|-------------|
| `getProductById(String productId)` | Aggregates product details and pricing |
| `updateProductPricing(String productId, BigDecimal price, String currency)` | Updates or creates pricing record |

---

### Client Layer

#### ProductDetailsClient

**File**: [`ProductDetailsClient.java`](../src/main/java/com/example/api/client/ProductDetailsClient.java)

HTTP client for communicating with the internal Product Details API using Spring WebFlux `WebClient`.

**Features**:
- Non-blocking HTTP calls
- Error handling for 4xx and 5xx responses
- Configurable base URL for testing
- Timeout configuration

**Error Handling**:
- 404 → `ProductNotFoundException`
- Other 4xx → `ProductServiceException`
- 5xx → `ProductServiceException`

---

### Repository Layer

#### PricingRepository

**File**: [`PricingRepository.java`](../src/main/java/com/example/api/repository/PricingRepository.java)

Spring Data MongoDB repository for pricing data access.

**Methods**:

| Method | Description |
|--------|-------------|
| `findByProductId(String productId)` | Find pricing by product ID |
| `existsByProductId(String productId)` | Check if pricing exists |
| `deleteByProductId(String productId)` | Delete pricing by product ID |

---

### Configuration

#### WebClientConfig

**File**: [`WebClientConfig.java`](../src/main/java/com/example/api/config/WebClientConfig.java)

Configures the `WebClient.Builder` bean with:
- Connection timeout
- Response timeout
- Read/Write timeout handlers

#### DataInitializer

**File**: [`DataInitializer.java`](../src/main/java/com/example/api/config/DataInitializer.java)

Implements `CommandLineRunner` to populate MongoDB with sample pricing data on startup.

**Sample Data**:

| Product ID | Price | Currency |
|------------|-------|----------|
| PROD-001 | 79.99 | USD |
| PROD-002 | 149.99 | USD |
| PROD-003 | 49.99 | USD |
| PROD-004 | 89.99 | USD |
| PROD-005 | 39.99 | USD |

---

### DTOs

#### ProductResponse

**File**: [`ProductResponse.java`](../src/main/java/com/example/api/dto/ProductResponse.java)

The aggregated response returned to clients.

```json
{
    "productId": "PROD-001",
    "name": "Wireless Headphones",
    "price": 79.99,
    "currency": "USD"
}
```

**Features**:
- Builder pattern for fluent construction
- Proper `equals()`, `hashCode()`, and `toString()` implementations

#### ProductDetailsResponse

**File**: [`ProductDetailsResponse.java`](../src/main/java/com/example/api/dto/ProductDetailsResponse.java)

Response from the internal Product Details API.

```json
{
    "productId": "PROD-001",
    "name": "Wireless Headphones",
    "description": "Premium noise-canceling wireless headphones",
    "category": "Electronics"
}
```

---

### Models

#### PricingInfo

**File**: [`PricingInfo.java`](../src/main/java/com/example/api/model/PricingInfo.java)

MongoDB document entity for pricing information.

**Annotations**:
- `@Document(collection = "product_pricing")` - MongoDB collection mapping
- `@Id` - Document identifier
- `@Indexed(unique = true)` - Unique index on productId
- `@LastModifiedDate` - Automatic timestamp updates
- Jakarta validation annotations for data integrity

**Fields**:

| Field | Type | Description |
|-------|------|-------------|
| `id` | String | MongoDB document ID |
| `productId` | String | Product identifier (unique index) |
| `price` | BigDecimal | Product price |
| `currency` | String | Currency code (e.g., USD) |
| `lastUpdated` | Instant | Last modification timestamp |

---

### Exception Handling

#### GlobalExceptionHandler

**File**: [`GlobalExceptionHandler.java`](../src/main/java/com/example/api/exception/GlobalExceptionHandler.java)

Central exception handler using `@RestControllerAdvice`.

**Handled Exceptions**:

| Exception | HTTP Status | Description |
|-----------|-------------|-------------|
| `ProductNotFoundException` | 404 | Product or pricing not found |
| `ProductServiceException` | 503 | External service error |
| `MethodArgumentNotValidException` | 400 | Validation failure |
| `IllegalArgumentException` | 400 | Invalid argument |
| `Exception` | 500 | Unexpected error |

#### Custom Exceptions

**ProductNotFoundException**: Thrown when a product or its pricing cannot be found.

**ProductServiceException**: Thrown when there's an error communicating with external services.

---

## API Reference

### GET /api/products/{productId}

Retrieves aggregated product information.

**Request**:
```http
GET /api/products/PROD-001 HTTP/1.1
Host: localhost:8080
```

**Success Response** (200 OK):
```json
{
    "productId": "PROD-001",
    "name": "Wireless Headphones",
    "price": 79.99,
    "currency": "USD"
}
```

**Error Response** (404 Not Found):
```json
{
    "error": "Product Not Found",
    "message": "Product not found: INVALID-001",
    "timestamp": "2026-01-26T20:00:00.000Z",
    "path": "/api/products/INVALID-001",
    "status": 404,
    "productId": "INVALID-001"
}
```

---

### PUT /api/products/{productId}

Updates product pricing.

**Request**:
```http
PUT /api/products/PROD-001 HTTP/1.1
Host: localhost:8080
Content-Type: application/json

{
    "price": 89.99,
    "currency": "USD"
}
```

**Success Response** (200 OK):
```json
{
    "productId": "PROD-001",
    "name": "Wireless Headphones",
    "price": 89.99,
    "currency": "USD"
}
```

**Validation Error** (400 Bad Request):
```json
{
    "timestamp": "2026-01-26T20:00:00.000Z",
    "status": 400,
    "error": "Bad Request",
    "message": "Validation failed",
    "path": "/api/products/PROD-001",
    "fieldErrors": [
        {
            "field": "price",
            "message": "Price must be positive"
        }
    ]
}
```

---

### GET /internal/products/{productId}

Mock internal API for product details.

**Request**:
```http
GET /internal/products/PROD-001 HTTP/1.1
Host: localhost:8080
```

**Success Response** (200 OK):
```json
{
    "productId": "PROD-001",
    "name": "Wireless Headphones",
    "description": "Premium noise-canceling wireless headphones with 30-hour battery life",
    "category": "Electronics"
}
```

---

## Data Models

### MongoDB Collection: product_pricing

```json
{
    "_id": "ObjectId",
    "productId": "PROD-001",
    "price": 79.99,
    "currency": "USD",
    "lastUpdated": "2026-01-26T20:00:00.000Z",
    "_class": "com.example.api.model.PricingInfo"
}
```

**Indexes**:
- `_id` - Primary key (automatic)
- `productId` - Unique index

---

## Configuration

### application.yml

```yaml
spring:
  application:
    name: product-api
  data:
    mongodb:
      database: product_db
      auto-index-creation: true

product:
  details:
    api:
      base-url: http://localhost:${server.port}
      timeout: 5000

server:
  port: 8080

logging:
  level:
    root: INFO
    com.example.api: DEBUG
```

### Configuration Properties

| Property | Default | Description |
|----------|---------|-------------|
| `server.port` | 8080 | HTTP server port |
| `spring.data.mongodb.database` | product_db | MongoDB database name |
| `product.details.api.base-url` | http://localhost:8080 | Internal API base URL |
| `product.details.api.timeout` | 5000 | HTTP client timeout (ms) |

---

## Testing

### Test Strategy

The project uses a layered testing approach:

1. **Unit Tests** - Test business logic in isolation with mocks
2. **Integration Tests** - Test full request/response cycle with real MongoDB

### Test Configuration

**Testcontainers**: Integration tests use Testcontainers to spin up a real MongoDB instance in Docker.

```java
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {
    @Bean
    @ServiceConnection
    MongoDBContainer mongoDBContainer() {
        return new MongoDBContainer(DockerImageName.parse("mongo:7.0"));
    }
}
```

### Running Tests

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=ProductServiceTest

# Run with verbose output
mvn test -X
```

**Prerequisites**:
- Docker must be running for integration tests
- JDK 21 or higher

### Test Coverage

| Component | Test Class | Coverage |
|-----------|------------|----------|
| ProductService | ProductServiceTest | Unit tests with mocks |
| ProductController | ProductControllerIntegrationTest | Integration tests |
| Application | ApplicationTests | Context load test |

---

## Error Handling

### Error Response Format

All errors follow a consistent JSON structure:

```json
{
    "error": "Error Type",
    "message": "Detailed error message",
    "timestamp": "ISO-8601 timestamp",
    "path": "/api/endpoint",
    "status": 404
}
```

### HTTP Status Codes

| Status | Meaning | When Used |
|--------|---------|-----------|
| 200 | OK | Successful request |
| 400 | Bad Request | Validation failure |
| 404 | Not Found | Product or pricing not found |
| 500 | Internal Server Error | Unexpected error |
| 503 | Service Unavailable | External service error |

---

## Running the Application

### Prerequisites

- Java 21 or higher
- Maven 3.9 or higher
- Docker (for MongoDB and tests)

### Development Mode

```bash
# Start MongoDB
docker run -d -p 27017:27017 --name mongodb mongo:7.0

# Run the application
mvn spring-boot:run
```

### Production Build

```bash
# Build the JAR
mvn clean package -DskipTests

# Run the JAR
java -jar target/java-be-cs-0.0.1-SNAPSHOT.jar
```

### Docker Compose (Recommended)

Create a `docker-compose.yml`:

```yaml
version: '3.8'
services:
  mongodb:
    image: mongo:7.0
    ports:
      - "27017:27017"
    volumes:
      - mongodb_data:/data/db

  product-api:
    build: .
    ports:
      - "8080:8080"
    depends_on:
      - mongodb
    environment:
      - SPRING_DATA_MONGODB_URI=mongodb://mongodb:27017/product_db

volumes:
  mongodb_data:
```

### Verifying the Application

```bash
# Health check (if actuator enabled)
curl http://localhost:8080/actuator/health

# Get a product
curl http://localhost:8080/api/products/PROD-001

# Update pricing
curl -X PUT http://localhost:8080/api/products/PROD-001 \
  -H "Content-Type: application/json" \
  -d '{"price": 89.99, "currency": "USD"}'
```

---

## Future Enhancements

- [ ] Add authentication/authorization (Spring Security + JWT)
- [ ] Add API documentation (OpenAPI/Swagger)
- [ ] Add caching layer (Redis)
- [ ] Implement circuit breaker (Resilience4j)
- [ ] Add metrics and monitoring (Micrometer + Prometheus)
- [ ] Containerize with Docker
- [ ] Add CI/CD pipeline
- [ ] Add async data fetching for improved performance
