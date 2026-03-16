# User Service API Testing

This file lists the user management endpoints exposed by `user-service` and ready-to-use `curl` commands.

## Base URL

Use one of these base URLs:

- Through gateway (recommended): `http://localhost:8080`
- Direct service access: `http://localhost:8084`

Set your base URL before running tests:

```bash
BASE_URL="http://localhost:8080"
```

## Enums

- `UserRole`: `PASSENGER`, `DRIVER`, `ADMIN`
- `ReliabilityScore`: `LOW`, `MEDIUM`, `HIGH`

## User Management Endpoints

### 1) Create user

- Method: `POST`
- Path: `/api/users`

```bash
curl -X POST "$BASE_URL/api/users" \
	-H "Content-Type: application/json" \
	-d '{
		"username": "john_doe",
		"email": "john@example.com",
		"firstName": "John",
		"lastName": "Doe",
		"password": "Password123!",
		"role": "PASSENGER"
	}'
```

### 2) Get all users

- Method: `GET`
- Path: `/api/users`

```bash
curl -X GET "$BASE_URL/api/users"
```

### 3) Get user by ID

- Method: `GET`
- Path: `/api/users/{id}`

```bash
curl -X GET "$BASE_URL/api/users/<USER_ID>"
```

### 4) Get user by username

- Method: `GET`
- Path: `/api/users/username/{username}`

```bash
curl -X GET "$BASE_URL/api/users/username/john_doe"
```

### 5) Get user by email

- Method: `GET`
- Path: `/api/users/email/{email}`

```bash
curl -X GET "$BASE_URL/api/users/email/john@example.com"
```

### 6) Get users by role

- Method: `GET`
- Path: `/api/users/role/{role}`

```bash
curl -X GET "$BASE_URL/api/users/role/PASSENGER"
```

### 7) Update user

- Method: `PUT`
- Path: `/api/users/{id}`

```bash
curl -X PUT "$BASE_URL/api/users/<USER_ID>" \
	-H "Content-Type: application/json" \
	-d '{
		"firstName": "John",
		"lastName": "Doe Updated",
		"email": "john.updated@example.com",
		"password": "NewPassword123!",
		"role": "DRIVER"
	}'
```

### 8) Update reliability score

- Method: `PATCH`
- Path: `/api/users/{id}/reliability-score/{score}`

```bash
curl -X PATCH "$BASE_URL/api/users/<USER_ID>/reliability-score/HIGH"
```

### 9) Activate user

- Method: `POST`
- Path: `/api/users/{id}/activate`

```bash
curl -X POST "$BASE_URL/api/users/<USER_ID>/activate"
```

### 10) Deactivate user

- Method: `POST`
- Path: `/api/users/{id}/deactivate`

```bash
curl -X POST "$BASE_URL/api/users/<USER_ID>/deactivate"
```

### 11) Check username exists

- Method: `GET`
- Path: `/api/users/exists/username/{username}`

```bash
curl -X GET "$BASE_URL/api/users/exists/username/john_doe"
```

### 12) Check email exists

- Method: `GET`
- Path: `/api/users/exists/email/{email}`

```bash
curl -X GET "$BASE_URL/api/users/exists/email/john@example.com"
```

### 13) Delete user

- Method: `DELETE`
- Path: `/api/users/{id}`

```bash
curl -X DELETE "$BASE_URL/api/users/<USER_ID>"
```

## Quick test order

1. Create user
2. Get all users
3. Get by ID or username
4. Update user
5. Update reliability score
6. Activate or deactivate user
7. Check exists endpoints
8. Delete user

