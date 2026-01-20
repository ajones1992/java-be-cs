# Java RESTful API Proof of Concept - Project Plan

## Overview

This project is a proof of concept RESTful API built with Java, Spring Boot, and MongoDB. It demonstrates best practices for building a modern Java backend application with a NoSQL data store.

## Technology Stack

| Component | Technology | Version |
|-----------|------------|---------|
| Language | Java | 21 (LTS) |
| Framework | Spring Boot | 3.4.x |
| Build Tool | Maven | 3.9+ |
| Database | MongoDB | Embedded (de.flapdoodle) |
| Data Access | Spring Data MongoDB | 4.x |
| Testing | JUnit 5 + Spring Boot Test | - |

## Project Structure

```
java-be-cs/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── example/
│   │   │           └── api/
│   │   │               ├── Application.java
│   │   │               ├── config/
│   │   │               │   └── MongoConfig.java
│   │   │               ├── controller/
│   │   │               │   └── ItemController.java
│   │   │               ├── exception/
│   │   │               │   ├── GlobalExceptionHandler.java
│   │   │               │   └── ResourceNotFoundException.java
│   │   │               ├── model/
│   │   │               │   └── Item.java
│   │   │               ├── repository/
│   │   │               │   └── ItemRepository.java
│   │   │               └── service/
│   │   │                   ├── ItemService.java
│   │   │                   └── ItemServiceImpl.java
│   │   └── resources/
│   │       └── application.yml
│   └── test/
│       └── java/
│           └── com/
│               └── example/
│                   └── api/
│                       ├── ApplicationTests.java
│                       └── controller/
│                           └── ItemControllerIntegrationTest.java
├── plans/
│   └── project-plan.md
└── README.md
```

## Architecture

```mermaid
flowchart TB
    subgraph Client
        HTTP[HTTP Client]
    end
    
    subgraph Spring Boot Application
        Controller[REST Controller]
        Service[Service Layer]
        Repository[MongoDB Repository]
    end
    
    subgraph Data Store
        MongoDB[(Embedded MongoDB)]
    end
    
    HTTP -->|REST API| Controller
    Controller -->|Business Logic| Service
    Service -->|Data Access| Repository
    Repository -->|CRUD Operations| MongoDB
```

## API Endpoints

The API will expose CRUD operations for a sample `Item` resource:

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/items` | Get all items |
| GET | `/api/items/{id}` | Get item by ID |
| POST | `/api/items` | Create new item |
| PUT | `/api/items/{id}` | Update existing item |
| DELETE | `/api/items/{id}` | Delete item |

## Sample Domain Model

```java
@Document(collection = "items")
public class Item {
    @Id
    private String id;
    private String name;
    private String description;
    private BigDecimal price;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

## Key Dependencies

1. **spring-boot-starter-web** - REST API support
2. **spring-boot-starter-data-mongodb** - MongoDB integration
3. **spring-boot-starter-validation** - Input validation
4. **de.flapdoodle.embed.mongo.spring3x** - Embedded MongoDB for development/testing
5. **spring-boot-starter-test** - Testing support
6. **lombok** (optional) - Reduce boilerplate code

## Implementation Steps

### Phase 1: Project Setup
- [x] Gather requirements and clarify technology choices
- [ ] Create Maven `pom.xml` with all dependencies
- [ ] Create main Spring Boot application class
- [ ] Create `application.yml` configuration

### Phase 2: Core Implementation
- [ ] Create `Item` domain model/entity
- [ ] Create `ItemRepository` interface
- [ ] Create `ItemService` interface and implementation
- [ ] Create `ItemController` with REST endpoints

### Phase 3: Error Handling & Polish
- [ ] Add global exception handling
- [ ] Add input validation
- [ ] Create custom exceptions

### Phase 4: Testing
- [ ] Configure embedded MongoDB for tests
- [ ] Create integration tests for REST endpoints

## Configuration

### application.yml

```yaml
spring:
  application:
    name: java-be-cs
  data:
    mongodb:
      database: poc_db
      auto-index-creation: true

server:
  port: 8080

logging:
  level:
    com.example.api: DEBUG
    org.springframework.data.mongodb: DEBUG
```

## Running the Application

```bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run

# Run tests
mvn test
```

## Next Steps After PoC

1. Add authentication/authorization (Spring Security + JWT)
2. Add API documentation (OpenAPI/Swagger)
3. Add pagination and sorting for list endpoints
4. Add caching layer
5. Containerize with Docker
6. Add CI/CD pipeline
