# User API

Spring Boot REST API for user management with clean layered architecture, H2 in-memory database, validation, and centralized exception handling.

**Location:** `C:\Users\yashs\Projects\spring-user-api`

## Stack

| Technology | Version |
|------------|---------|
| Java | 21 |
| Spring Boot | 3.5.11 |
| Maven | Wrapper included (`mvnw`) |
| Database | H2 (in-memory) |

## Architecture

```
com.example.userapi
├── controller/     # REST endpoints (HTTP layer)
├── service/        # Business logic
├── repository/     # Data access (Spring Data JPA)
├── domain/         # JPA entities
├── dto/            # Request/response models
└── exception/      # API errors and global handler
```

**Flow:** `Controller` → `Service` → `Repository` → `H2`

## Prerequisites

- JDK 21 or newer (`JAVA_HOME` set)
- No global Maven install required (use `mvnw`)

## Run

```powershell
cd C:\Users\yashs\Projects\spring-user-api
.\mvnw.cmd spring-boot:run
```

API: http://localhost:8080/api/users

H2 console: http://localhost:8080/h2-console

| Setting | Value |
|---------|-------|
| JDBC URL | `jdbc:h2:mem:userdb` |
| Username | `sa` |
| Password | *(empty)* |

## REST Endpoints

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/api/users` | List all users |
| `GET` | `/api/users/{id}` | Get user by ID |
| `POST` | `/api/users` | Create user |
| `PUT` | `/api/users/{id}` | Update user |
| `DELETE` | `/api/users/{id}` | Delete user |

### Examples

```powershell
# Create
Invoke-RestMethod -Method POST -Uri http://localhost:8080/api/users `
  -ContentType "application/json" `
  -Body '{"name":"Ada Lovelace","email":"ada@example.com"}'

# List
Invoke-RestMethod http://localhost:8080/api/users

# Get by ID
Invoke-RestMethod http://localhost:8080/api/users/1

# Update
Invoke-RestMethod -Method PUT -Uri http://localhost:8080/api/users/1 `
  -ContentType "application/json" `
  -Body '{"name":"Ada L.","email":"ada.lovelace@example.com"}'

# Delete
Invoke-RestMethod -Method DELETE -Uri http://localhost:8080/api/users/1
```

## Validation

- `name` — required, max 100 characters
- `email` — required, valid format, max 150 characters, unique in database

Invalid requests return `400` with field-level errors.

## Error responses

```json
{
  "timestamp": "2026-06-29T00:00:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "User not found with id: 99",
  "path": "/api/users/99",
  "fieldErrors": []
}
```

| Status | When |
|--------|------|
| `400` | Validation failure |
| `404` | User not found |
| `409` | Duplicate email |
| `500` | Unexpected error |

## Tests

```powershell
.\mvnw.cmd test
```

- `UserServiceImplTest` — service unit tests (Mockito)
- `UserControllerTest` — REST slice tests (MockMvc)
- `UserApiApplicationTests` — context load smoke test

## Project structure

```
spring-user-api/
├── pom.xml
├── mvnw / mvnw.cmd
├── README.md
└── src/
    ├── main/java/com/example/userapi/
    ├── main/resources/application.yml
    └── test/java/com/example/userapi/
```
