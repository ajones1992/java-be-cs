# Java RESTful API Proof of Concept

A proof of concept RESTful API built with Java 21, Spring Boot 3.4, and MongoDB.

## Technology Stack

| Component | Technology | Version |
|-----------|------------|---------|
| Language | Java | 21 (LTS) |
| Framework | Spring Boot | 3.4.1 |
| Build Tool | Maven | 3.9+ |
| Database | MongoDB | Embedded (de.flapdoodle) |
| Data Access | Spring Data MongoDB | 4.x |
| Testing | JUnit 5 + Spring Boot Test | - |

## Project Structure

```
java-be-cs/
├── pom.xml                          # Maven configuration
├── src/
│   ├── main/
│   │   ├── java/com/example/api/
│   │   │   ├── Application.java     # Main entry point
│   │   │   ├── controller/          # REST controllers
│   │   │   ├── exception/           # Exception handling
│   │   │   ├── model/               # Domain models
│   │   │   ├── repository/          # Data access layer
│   │   │   └── service/             # Business logic
│   │   └── resources/
│   │       └── application.yml      # Configuration
│   └── test/                        # Test classes
├── plans/
│   └── project-plan.md              # Project documentation
└── README.md
```

## Getting Started

### Prerequisites

- Java 21 or higher
- Maven 3.9 or higher

### Build

```bash
mvn clean install
```

### Run

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`.

### Run Tests

```bash
mvn test
```

## API Endpoints

### Items Resource

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/items` | Get all items |
| GET | `/api/items/{id}` | Get item by ID |
| POST | `/api/items` | Create new item |
| PUT | `/api/items/{id}` | Update existing item |
| DELETE | `/api/items/{id}` | Delete item |
| GET | `/api/items/search?name={name}` | Search items by name |

### Example Requests

#### Create an Item

```bash
curl -X POST http://localhost:8080/api/items \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Sample Item",
    "description": "A sample item description",
    "price": 29.99
  }'
```

#### Get All Items

```bash
curl http://localhost:8080/api/items
```

#### Get Item by ID

```bash
curl http://localhost:8080/api/items/{id}
```

#### Update an Item

```bash
curl -X PUT http://localhost:8080/api/items/{id} \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Updated Item",
    "description": "Updated description",
    "price": 39.99
  }'
```

#### Delete an Item

```bash
curl -X DELETE http://localhost:8080/api/items/{id}
```

#### Search Items by Name

```bash
curl "http://localhost:8080/api/items/search?name=Sample"
```

## Item Model

```json
{
  "id": "string (auto-generated)",
  "name": "string (required, 1-100 chars)",
  "description": "string (optional, max 500 chars)",
  "price": "number (required, positive)",
  "createdAt": "datetime (auto-generated)",
  "updatedAt": "datetime (auto-generated)"
}
```

## Error Responses

All errors follow a consistent format:

```json
{
  "timestamp": "2024-01-20T12:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Item not found with id: 'abc123'",
  "path": "/api/items/abc123"
}
```

### Validation Errors

```json
{
  "timestamp": "2024-01-20T12:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/items",
  "fieldErrors": [
    {
      "field": "name",
      "message": "Name is required"
    }
  ]
}
```

## Configuration

The application uses embedded MongoDB by default, which requires no external setup. Configuration can be modified in `src/main/resources/application.yml`.

### Key Configuration Options

```yaml
spring:
  data:
    mongodb:
      database: poc_db          # Database name
      auto-index-creation: true # Auto-create indexes

server:
  port: 8080                    # Server port

logging:
  level:
    com.example.api: DEBUG      # Application log level
```

## Future Enhancements

- [ ] Add authentication/authorization (Spring Security + JWT)
- [ ] Add API documentation (OpenAPI/Swagger)
- [ ] Add pagination and sorting for list endpoints
- [ ] Add caching layer
- [ ] Containerize with Docker
- [ ] Add CI/CD pipeline

## License

This project is for demonstration purposes only.
