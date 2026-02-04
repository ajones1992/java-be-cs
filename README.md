# Product API

A proof-of-concept RESTful API built with **Java 21** and **Spring Boot 3.4** that demonstrates data aggregation from multiple sources.

[![Java](https://img.shields.io/badge/Java-21-orange)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.1-green)](https://spring.io/projects/spring-boot)
[![MongoDB](https://img.shields.io/badge/MongoDB-7.0-green)](https://www.mongodb.com/)

## Overview

This API aggregates product information from two sources:
- **Internal Product Details API** - Product names and metadata
- **MongoDB** - Pricing information

## Quick Start

### Prerequisites

- Java 21+
- Maven 3.9+
- Docker (for MongoDB and tests)

### Run

```bash
# Start MongoDB
docker run -d -p 27017:27017 --name mongodb mongo:7.0

# Run the application
mvn spring-boot:run
```

### Test

```bash
# Get a product
curl http://localhost:8080/api/products/PROD-001

# Update pricing
curl -X PUT http://localhost:8080/api/products/PROD-001 \
  -H "Content-Type: application/json" \
  -d '{"price": 89.99, "currency": "USD"}'
```

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/products/{productId}` | Get aggregated product info |
| PUT | `/api/products/{productId}` | Update product pricing |

### Sample Response

```json
{
    "productId": "PROD-001",
    "name": "Wireless Headphones",
    "price": 79.99,
    "currency": "USD"
}
```

## Sample Data

| Product ID | Name | Price |
|------------|------|-------|
| PROD-001 | Wireless Headphones | $79.99 |
| PROD-002 | Mechanical Keyboard | $149.99 |
| PROD-003 | USB-C Hub | $49.99 |
| PROD-004 | Webcam HD | $89.99 |
| PROD-005 | Monitor Stand | $39.99 |

## Project Structure

```
src/main/java/com/example/api/
├── Application.java          # Entry point
├── client/                   # HTTP clients
├── config/                   # Configuration
├── controller/               # REST endpoints
├── dto/                      # Data Transfer Objects
├── exception/                # Exception handling
├── model/                    # Domain models
├── repository/               # Data access
└── service/                  # Business logic
```

## Documentation

📖 **[Full Architecture Documentation](docs/ARCHITECTURE.md)** - Detailed documentation including:
- System architecture and data flow diagrams
- Component descriptions
- API reference with examples
- Configuration options
- Testing guide

## Running Tests

```bash
# Run all tests (requires Docker)
mvn test
```

Tests use **Testcontainers** to spin up a real MongoDB instance in Docker.

## Technology Stack

| Component | Technology |
|-----------|------------|
| Language | Java 21 |
| Framework | Spring Boot 3.4.1 |
| Database | MongoDB 7.0 |
| HTTP Client | Spring WebFlux WebClient |
| Testing | JUnit 5 + Testcontainers |
| Build | Maven |

## Future Enhancements

- [ ] Authentication (Spring Security + JWT)
- [ ] API Documentation (OpenAPI/Swagger)
- [ ] Caching (Redis)
- [ ] Circuit Breaker (Resilience4j)
- [ ] Metrics (Micrometer)
- [ ] Docker Compose deployment
- [ ] CI/CD pipeline

## License

This project is for demonstration purposes only.
