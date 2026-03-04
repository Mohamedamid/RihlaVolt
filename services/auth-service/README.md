# 🔐 RihlaVolt Auth Service

Welcome to the **Auth Service** documentation for the RihlaVolt platform! 

This microservice acts as the central hub for **User Identity and Access Management (IAM)**. It is the only service in the RihlaVolt ecosystem that communicates directly with the **Keycloak Admin REST API**. It handles user registration, authentication, and role assignments, issuing JWTs that are subsequently validated by the API Gateway and downstream services.

---

## 🏗 Architecture & Flow

The authentication flow is designed to centralize secret management and keep downstream services entirely stateless. 

```mermaid
graph TD
    Client[Client App] -->|POST /api/auth/*| Gateway[API Gateway :8080]
    Gateway -->|Forwards| Auth[Auth Service :8081]
    
    Auth -->|1. Admin Token| KC_Admin[Keycloak Admin API]
    Auth -->|2. Create User & Assign Role| KC_Admin
    Auth -->|3. Get User JWT| KC_Token[Keycloak Token Endpoint]
    
    KC_Token -->|Returns JWT| Auth
    Auth -->|Returns JWT| Client
    
    Client -.->|Bearer JWT| Gateway
    Gateway -.->|Validates via JWKS| Keycloak[Keycloak]
    Gateway -.->|Routes Request| Downstream[Other Services]
```

---

## 🚀 API Reference

All external requests should go through the API Gateway at `http://localhost:8080`.

### 1. Register a New User

Creates a new user account in Keycloak and assigns the requested role.

* **URL:** `/api/auth/register`
* **Method:** `POST`
* **Headers:** `Content-Type: application/json`

**Body:**
```json
{
  "username": "johndoe",
  "email": "johndoe@example.com",
  "password": "securepassword123",
  "firstName": "John",
  "lastName": "Doe",
  "role": "PASSENGER"
}
```
*(Note: `role` defaults to `PASSENGER` if omitted. Allowed values: `PASSENGER`, `DRIVER`, `ADMIN`)*

**Success Response (201 Created):**
```json
{
  "message": "User registered successfully",
  "userId": "uuid-v4-string"
}
```

### 2. Login

Authenticates a user and returns Keycloak-issued JWT tokens.

* **URL:** `/api/auth/login`
* **Method:** `POST`
* **Headers:** `Content-Type: application/json`

**Body:**
```json
{
  "username": "johndoe",
  "password": "securepassword123"
}
```

**Success Response (200 OK):**
```json
{
  "access_token": "eyJhbGciOiJSUzI1...",
  "refresh_token": "eyJhbGciOiJIUzI1...",
  "expires_in": 300,
  "refresh_expires_in": 1800,
  "token_type": "Bearer"
}
```

### 3. Accessing Protected Routes

Once logged in, attach the `access_token` to the `Authorization` header for all downstream requests:

```http
GET /api/rides HTTP/1.1
Host: localhost:8080
Authorization: Bearer eyJhbGciOiJSUzI1...
```

---

## 🛑 Error Handling

The service uses a unified `GlobalExceptionHandler` to ensure consistent error responses across the platform.

**Standard Error Definition:**
```json
{
  "timestamp": "2026-03-03T10:00:00",
  "status": 400,
  "error": "Validation failed",
  "details": {
    "email": "Email must be valid"
  }
}
```

**Common HTTP Status Codes:**
* `400 Bad Request`: Missing or invalid fields.
* `401 Unauthorized`: Invalid username or password during login.
* `409 Conflict`: Username or email already registered.
* `500 Internal Server Error`: Issue communicating with Keycloak.

---

## 🧪 Testing & Development

### Pre-configured Accounts
If you are running the default Keycloak initialization scripts, the following test accounts are available:

| Username | Password | Assigned Role |
|----------|----------|---------------|
| `adminuser` | `admin123` | `ADMIN` |
| `driver1` | `driver123` | `DRIVER` |
| `passenger1` | `pass123` | `PASSENGER` |

### Quick CLI Tests

**Register a User**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","email":"test@test.com","password":"password123","firstName":"Test","lastName":"User","role":"PASSENGER"}'
```

**Login**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"password123"}'
```

---

## ⚙️ Configuration Properties

These properties are managed by the Spring Cloud Config Server (`auth-service.properties`).

| Property Key | Example Value | Description |
|--------------|---------------|-------------|
| `server.port` | `8081` | Local port for the Auth Service. |
| `keycloak.server-url` | `http://keycloak:8080` | Internal Docker Keycloak URL. |
| `keycloak.realm` | `rihlavolt` | The target Keycloak realm. |
| `keycloak.client-id` | `gateway-client` | Public client used for Authentication. |
| `keycloak.admin.client-id` | `auth-service-admin` | Confidential client for Admin API access. |
| `keycloak.admin.client-secret`| `********` | Client secret for Admin API. |

---

## 📂 Internal Project Structure

* **`AuthServiceApplication.java`**: Spring Boot entry point with `@EnableDiscoveryClient`.
* **`config/WebClientConfig.java`**: Configures the non-blocking Reavtive WebClient for Keycloak communication.
* **`controller/AuthController.java`**: Defines the `/login` and `/register` REST endpoints.
* **`controller/GlobalExceptionHandler.java`**: Centralized error mapping and formatting.
* **`dto/*`**: Data Transfer Objects for requests and Keycloak responses mapping.
* **`service/AuthService.java`**: Core business logic implementing Keycloak HTTP calls and processing.
