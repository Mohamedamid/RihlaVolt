# 📋 RihlaVolt — Modification Documentation

> **Date:** March 4, 2026  
> **Purpose:** Document every modified file, the reason for the modification, and exactly what was added.

---

# 🗂️ Table of Contents

1. [First Issue — 404 on `/api/auth/login`](#first-issue--404-on-apiauthlogin)
2. [Second Issue — Account is not fully set up](#second-issue--account-is-not-fully-set-up)
3. [Third Issue — Role not found PASSENGER](#third-issue--role-not-found-passenger)
4. [Summary of Modified Files](#summary-of-modified-files)
5. [Complete Project Structure](#complete-project-structure)
6. [Test Users](#test-users)
7. [API Endpoints](#api-endpoints)
8. [Run the Project](#run-the-project)
9. [JWT Authentication Flow](#jwt-authentication-flow)
10. [Update & Delete User API](#update--delete-user-api)

---

# 🔴 First Issue — 404 on `/api/auth/login`

## Error

```json
{
  "status": 404,
  "error": "Not Found",
  "path": "/api/auth/login"
}
```

## Root Cause

The **API Gateway** did not contain explicit routes.

It relied only on **Eureka Discovery Locator**, which automatically generates routes using service names.

Example:

```
/auth-service/**  → auth-service  ✅
/api/auth/**      → auth-service  ❌
```

Since `/api/auth/login` had **no matching route**, the gateway returned **404**.

---

## Solution

### Modified File

```
infrastructure/config-repo/gateway.properties
```

### Added Routes

```properties
# Auth Service
spring.cloud.gateway.routes[0].id=auth-service
spring.cloud.gateway.routes[0].uri=lb://auth-service
spring.cloud.gateway.routes[0].predicates[0]=Path=/api/auth/**

# User Service
spring.cloud.gateway.routes[1].id=user-service
spring.cloud.gateway.routes[1].uri=lb://user-service
spring.cloud.gateway.routes[1].predicates[0]=Path=/api/users/**

# Ride Service
spring.cloud.gateway.routes[2].id=ride-service
spring.cloud.gateway.routes[2].uri=lb://ride-service
spring.cloud.gateway.routes[2].predicates[0]=Path=/api/rides/**

# Booking Service
spring.cloud.gateway.routes[3].id=booking-service
spring.cloud.gateway.routes[3].uri=lb://booking-service
spring.cloud.gateway.routes[3].predicates[0]=Path=/api/bookings/**
```

### What is `lb://` ?

`lb://` means **Load Balancer**.

It tells Spring Cloud Gateway to:

> Locate the service in Eureka and route requests automatically.

Example:

```
lb://auth-service
```

instead of

```
http://auth-service:8081
```

Eureka resolves the **IP and port automatically**.

---

# 🟡 Second Issue — Account is not fully set up

## Error

```json
{
  "status": 400,
  "error": "Invalid credentials"
}
```

Auth service logs:

```
Login failed for passenger1:
{"error":"invalid_grant","error_description":"Account is not fully set up"}
```

---

## Root Cause

**Keycloak 24** enables the feature:

```
VERIFY_PROFILE
```

by default.

This feature prevents login when the user profile is incomplete.

Our seed users were missing **email fields**.

Affected users:

- passenger1
- driver1
- adminuser

Keycloak logic:

```
User has no email
→ profile incomplete
→ login blocked
```

---

## Solution

### Modified File

```
docker/init-scripts/keycloak-realm.json
```

### Fix 1 — Add Emails

| User | Email |
|-----|------|
| adminuser | adminuser@rihlavolt.com |
| driver1 | driver1@rihlavolt.com |
| passenger1 | passenger1@rihlavolt.com |

Example:

```json
{
  "username": "passenger1",
  "email": "passenger1@rihlavolt.com"
}
```

---

### Fix 2 — Disable VERIFY_PROFILE

```json
"requiredActions": [
  {
    "alias": "VERIFY_PROFILE",
    "enabled": false,
    "defaultAction": false
  }
]
```

### Why disable it?

Because **our application already manages user data during registration**.

We don't want Keycloak asking users to complete profiles after login.

---

# 🔴 Third Issue — Role not found PASSENGER

## Error

```json
{
  "status": 403,
  "error": "Role not found: PASSENGER"
}
```

---

## Root Cause

During registration the **auth-service** performs:

1️⃣ Create user in Keycloak  
2️⃣ Fetch role from Keycloak  
3️⃣ Assign role to user  

Step **2 fails** because the service account did not have permission.

Existing permissions:

```
manage-users
view-users
query-users
```

But retrieving roles requires:

```
view-realm
```

---

## Solution

### Modified File

```
docker/init-scripts/keycloak-realm.json
```

### Added Permissions

```json
"clientRoles": {
  "realm-management": [
    "manage-users",
    "view-users",
    "query-users",
    "view-realm",
    "query-groups",
    "query-clients"
  ]
}
```

---

# 📁 Summary of Modified Files

## 1️⃣ gateway.properties

```
infrastructure/config-repo/gateway.properties
```

Changes:

- Added explicit routes for API paths

---

## 2️⃣ keycloak-realm.json

```
docker/init-scripts/keycloak-realm.json
```

Changes:

1. Added emails to seed users  
2. Disabled VERIFY_PROFILE  
3. Added permissions to service account  

---

# 🏗️ Complete Project Structure

```
RihlaVolt/
│
├── docker-compose.yml
│
├── docker/
│   └── init-scripts/
│       ├── init-postgres.sql
│       └── keycloak-realm.json
│
├── infrastructure/
│   │
│   ├── config-repo/
│   │   ├── gateway.properties
│   │   ├── auth-service.properties
│   │   ├── eureka-server.properties
│   │   ├── user-service.properties
│   │   ├── ride-service.properties
│   │   └── booking-service.properties
│   │
│   ├── config-server/
│   │
│   ├── eureka-server/
│   │
│   └── gateway/
│       ├── pom.xml
│       └── SecurityConfig.java
│
└── services/
    └── auth-service/
        ├── controller/AuthController.java
        ├── service/AuthService.java
        └── dto/
```

---

# 🐳 Containers

| Container | Port | Purpose |
|---|---|---|
| volt-gateway | 8080 | API Gateway |
| volt-auth-service | 8081 | Authentication |
| keycloak | 8083 | Identity Provider |
| volt-eureka-server | 8761 | Service Discovery |
| volt-config-server | 8888 | Configuration Server |
| volt-postgres | 5433 | Database |

---

# 👥 Test Users

| Username | Password | Role | Email |
|---|---|---|---|
| passenger1 | pass123 | PASSENGER | passenger1@rihlavolt.com |
| driver1 | driver123 | DRIVER | driver1@rihlavolt.com |
| adminuser | admin123 | ADMIN | adminuser@rihlavolt.com |

---

# 🔌 API Endpoints

## Login

```
POST http://localhost:8080/api/auth/login
```

Body

```json
{
  "username": "passenger1",
  "password": "pass123"
}
```

Response

```json
{
  "access_token": "eyJ...",
  "expires_in": 300,
  "refresh_token": "eyJ...",
  "token_type": "Bearer"
}
```

---

## Register

```
POST http://localhost:8080/api/auth/register
```

Body

```json
{
  "username": "newuser",
  "email": "newuser@example.com",
  "password": "password123",
  "firstName": "John",
  "lastName": "Doe",
  "role": "PASSENGER"
}
```

Response

```
201 Created
```

```json
{
  "message": "User registered successfully",
  "userId": "uuid-here"
}
```

---

# ⚙️ Run the Project

Start containers:

```bash
docker-compose up -d
```

Wait ~60 seconds.

Check containers:

```bash
docker-compose ps
```

Test login:

```powershell
Invoke-RestMethod -Method Post `
  -Uri "http://localhost:8080/api/auth/login" `
  -ContentType "application/json" `
  -Body '{"username":"passenger1","password":"pass123"}'
```

---

⚠️ Important

Keycloak imports the realm **only once**.

If you change `keycloak-realm.json`:

```bash
docker-compose down -v
docker-compose up -d
```

---

# 🔒 JWT Authentication Flow

```
User → Gateway → auth-service → Keycloak
```

Flow:

1. User sends **username + password**
2. Gateway forwards request
3. auth-service sends password grant to Keycloak
4. Keycloak validates credentials
5. Keycloak returns JWT token
6. auth-service returns token to client
7. Client sends token with each request

Header:

```
Authorization: Bearer eyJ...
```

Gateway validates token using:

```
http://keycloak:8080/realms/rihlavolt/protocol/openid-connect/certs
```

---

# ✏️ Update & Delete User API

## What was added

Two new endpoints were added **only** to the auth-service — no other files were modified.

| File | Change |
|---|---|
| `services/auth-service/.../service/AuthService.java` | Added `updateUser()` and `deleteUser()` methods |
| `services/auth-service/.../controller/AuthController.java` | Added `PUT /api/auth/users/{userId}` and `DELETE /api/auth/users/{userId}` endpoints |

---

## New Methods in `AuthService.java`

### `updateUser(String userId, UpdateUserRequest request)`

1. Gets an admin token via `client_credentials`
2. Builds a **partial** user representation — only non-null fields are sent
3. Sends `PUT /admin/realms/{realm}/users/{userId}` to Keycloak
4. If `role` is provided, calls the existing `assignRole()` helper

### `deleteUser(String userId)`

1. Gets an admin token via `client_credentials`
2. Sends `DELETE /admin/realms/{realm}/users/{userId}` to Keycloak

---

## New Endpoints in `AuthController.java`

### Update User

```
PUT http://localhost:8080/api/auth/users/{userId}
```

**Request Body** (all fields optional):

```json
{
  "firstName": "NewFirstName",
  "lastName": "NewLastName",
  "email": "newemail@example.com",
  "password": "newpassword123",
  "role": "DRIVER"
}
```

**Responses:**

| Status | Meaning |
|---|---|
| `204 No Content` | ✅ User updated successfully |
| `404 Not Found` | ❌ userId does not exist in Keycloak |
| `400 Bad Request` | ❌ Validation error (e.g. password < 6 chars) |

---

### Delete User

```
DELETE http://localhost:8080/api/auth/users/{userId}
```

**No request body.**

**Responses:**

| Status | Meaning |
|---|---|
| `204 No Content` | ✅ User deleted successfully |
| `404 Not Found` | ❌ userId does not exist in Keycloak |

---

## How to Get the User ID

### 🥇 Method 1 — From Register Response (Easiest)

Call `POST /api/auth/register` — the response already contains the `userId`:

```json
{
  "message": "User registered successfully",
  "userId": "xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx"
}
```

---

### 🥈 Method 2 — From Keycloak Admin Console (UI)

1. Open `http://localhost:8083`
2. Login with `admin` / `admin`
3. Select realm **`rihlavolt`**
4. Go to **Users** → click on any user
5. Copy the ID from the URL:

```
http://localhost:8083/.../users/xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx
```

---

### 🥉 Method 3 — From Keycloak Admin REST API

**Step 1 — Get Admin Token**

```
POST http://localhost:8083/realms/rihlavolt/protocol/openid-connect/token
Content-Type: application/x-www-form-urlencoded
```

| Key | Value |
|---|---|
| `grant_type` | `client_credentials` |
| `client_id` | `auth-service-admin` |
| `client_secret` | `auth-service-secret` |

**Step 2 — Search by username**

```
GET http://localhost:8083/admin/realms/rihlavolt/users?username=testuser
Authorization: Bearer <access_token>
```

Response:

```json
[
  {
    "id": "xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx",
    "username": "testuser",
    "email": "test@test.com"
  }
]
```

---

## How to Test in Postman

### Step 1 — Register a user and copy the userId

```
POST http://localhost:8080/api/auth/register
```

```json
{
  "username": "testuser",
  "email": "test@test.com",
  "firstName": "Test",
  "lastName": "User",
  "password": "password123",
  "role": "PASSENGER"
}
```

Response:

```json
{
  "message": "User registered successfully",
  "userId": "xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx"
}
```

> Copy the `userId` value.

---

### Step 2 — Update the user

```
PUT http://localhost:8080/api/auth/users/xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx
Content-Type: application/json
```

```json
{
  "firstName": "Updated",
  "role": "DRIVER"
}
```

Expected: `204 No Content`

---

### Step 3 — Delete the user

```
DELETE http://localhost:8080/api/auth/users/xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx
```

Expected: `204 No Content`

---

### Postman Auto-save userId (Tests tab on Register request)

```javascript
const res = pm.response.json();
pm.collectionVariables.set("userId", res.userId);
```

Then use `{{userId}}` in the URL of Update and Delete requests.

---

_Last Updated: March 4, 2026_anouar