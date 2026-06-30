# User API

Spring Boot REST API with versioned endpoints, JWT authentication, role-based access, and a secure OpenAI proxy.

**Base URL:** `http://localhost:8080/api/v1`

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
├── security/       # JWT filter, user principal
└── exception/      # API errors and global handler
```

**Flow:** `Controller` → `Service` → `Repository` → `H2`

## Prerequisites

- JDK 21 or newer (`JAVA_HOME` set)
- Environment variables:
  - `JWT_SECRET` — at least 32 characters (required)
  - `OPENAI_API_KEY` — required for AI chat endpoints

## Run

```powershell
$env:JWT_SECRET = "your-long-random-secret-at-least-32-characters"
$env:OPENAI_API_KEY = "sk-..."
cd C:\Users\yashs\Projects\spring-user-api
.\mvnw.cmd spring-boot:run
```

H2 console: http://localhost:8080/h2-console

| Setting | Value |
|---------|-------|
| JDBC URL | `jdbc:h2:mem:userdb` |
| Username | `sa` |
| Password | *(empty)* |

## Authentication

Register or login to receive a JWT, then send it on protected requests:

```
Authorization: Bearer <accessToken>
```

## REST Endpoints

### Auth (public)

| Method | Path | Description |
|--------|------|-------------|
| `POST` | `/api/v1/auth/register` | Register a new user (`USER` role) |
| `POST` | `/api/v1/auth/login` | Login and receive JWT |

### Current user (authenticated)

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/api/v1/me` | Get own profile |
| `PATCH` | `/api/v1/me` | Update own profile (no password required) |
| `PUT` | `/api/v1/me/password` | Change own password |

### Admin users (`ADMIN` role)

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/api/v1/users` | List all users |
| `POST` | `/api/v1/users` | Create user with role |
| `GET` | `/api/v1/users/{id}` | Get user by ID |
| `PATCH` | `/api/v1/users/{id}` | Update user profile and role |
| `DELETE` | `/api/v1/users/{id}` | Delete user |

### AI chat (authenticated)

| Method | Path | Description |
|--------|------|-------------|
| `POST` | `/api/v1/ai/chats` | Send prompt; backend calls OpenAI and saves response |
| `GET` | `/api/v1/ai/chats` | List current user's recent chats |

## Examples

```powershell
# Register
$auth = Invoke-RestMethod -Method POST -Uri http://localhost:8080/api/v1/auth/register `
  -ContentType "application/json" `
  -Body '{"firstName":"Ada","lastName":"Lovelace","email":"ada@example.com","password":"password123"}'

$token = $auth.accessToken
$headers = @{ Authorization = "Bearer $token" }

# Get own profile
Invoke-RestMethod http://localhost:8080/api/v1/me -Headers $headers

# Update own profile
Invoke-RestMethod -Method PATCH -Uri http://localhost:8080/api/v1/me `
  -Headers $headers -ContentType "application/json" `
  -Body '{"firstName":"Ada","lastName":"Lovelace","email":"ada@example.com"}'

# Change password
Invoke-RestMethod -Method PUT -Uri http://localhost:8080/api/v1/me/password `
  -Headers $headers -ContentType "application/json" `
  -Body '{"currentPassword":"password123","newPassword":"newpassword123"}'

# AI chat (OpenAI key stays on server)
Invoke-RestMethod -Method POST -Uri http://localhost:8080/api/v1/ai/chats `
  -Headers $headers -ContentType "application/json" `
  -Body '{"prompt":"Explain REST APIs in one sentence"}'
```

## Error responses

```json
{
  "timestamp": "2026-06-29T00:00:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "User not found with id: 99",
  "path": "/api/v1/users/99",
  "fieldErrors": []
}
```

| Status | When |
|--------|------|
| `400` | Validation failure |
| `401` | Missing/invalid JWT or wrong password |
| `403` | Insufficient role |
| `404` | Resource not found |
| `409` | Duplicate email |
| `502` | OpenAI call failed |
| `500` | Unexpected error |

## Tests

```powershell
.\mvnw.cmd test
```

Tests use the `test` profile with a dedicated JWT secret in `src/test/resources/application-test.yml`.
