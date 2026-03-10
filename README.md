# RihlaVolt - Microservices Architecture

## Overview

RihlaVolt is a ride-sharing platform built with a microservices architecture using Spring Boot, Spring Cloud, and Keycloak for authentication. The project demonstrates a modern cloud-native application with service discovery, configuration management, API gateway, and monitoring.

## 🚀 Quick Start

### Prerequisites

- **Docker** and **Docker Compose** installed
- **Java 17** (for local development)
- **Maven** (for local development)

### 1. Start All Services

```bash
# Start all services in detached mode
docker-compose up -d --build
```

### 2. Wait for Services to Initialize

Services will start in the following order:

1. **Config Server** (8888)
2. **Eureka Server** (8761)
3. **Keycloak** (8083) - *May take 30-60 seconds to initialize*
4. **Auth Service** (8081)
5. **Ride Service** (8082)
6. **Booking Service** (8084)

### 3. Verify Services are Running

```bash
# Check all services
docker-compose ps

# Check logs for errors
docker-compose logs
```

## 🛠️ Services Overview

| Service | Port | Description |
|---------|------|-------------|
| **Config Server** | 8888 | Centralized configuration management |
| **Eureka Server** | 8761 | Service discovery and registry |
| **API Gateway** | 8080 | Entry point for all client requests |
| **Keycloak** | 8083 | Authentication and authorization |
| **Auth Service** | 8081 | User authentication and token validation |
| **Ride Service** | 8082 | Ride management and search |
| **Booking Service** | 8084 | Booking management |
| **Postgres** | 5433 | Database |
| **Zipkin** | 9411 | Distributed tracing |
| **Prometheus** | 9090 | Metrics collection |
| **Grafana** | 3000 | Monitoring and visualization |

## 🔑 Authentication

### Keycloak Setup

Keycloak is pre-configured with the following:

- **Realm**: `rihlavolt`
- **Admin User**: `admin` / `admin`
- **Client**: `rihlavolt-client`
- **Roles**: `driver`, `passenger`

### Obtaining Access Token

```bash
# Get access token from Keycloak
curl -X POST http://localhost:8083/realms/rihlavolt/protocol/openid-connect/token \
  -d "client_id=rihlavolt-client" \
  -d "client_secret=your-client-secret" \
  -d "grant_type=password" \
  -d "username=testuser" \
  -d "password=testpassword"
```

### Securing API Requests

Include the access token in the `Authorization` header:

```bash
curl -X GET http://localhost:8080/api/rides \
  -H "Authorization: Bearer <access_token>"
```

## 🧪 Testing with Postman

### 1. Get Access Token

- **Method**: `POST`
- **URL**: `http://localhost:8083/realms/rihlavolt/protocol/openid-connect/token`
- **Body** (x-www-form-urlencoded):
  ```
  client_id=rihlavolt-client
  client_secret=your-client-secret
  grant_type=password
  username=testuser
  password=testpassword
  ```

### 2. Create a Ride (Driver)

- **Method**: `POST`
- **URL**: `http://localhost:8080/api/rides`
- **Headers**:
  ```
  Authorization: Bearer <access_token>
  Content-Type: application/json
  ```
- **Body**:
  ```json
  {
    "departureCity": "Casablanca",
    "arrivalCity": "Marrakech",
    "departureTime": "2024-12-01T10:00:00",
    "availableSeats": 3,
    "pricePerSeat": 150.0,
    "driverId": 1
  }
  ```

### 3. Search Available Rides

- **Method**: `GET`
- **URL**: `http://localhost:8080/api/rides/search?departureCity=Casablanca&arrivalCity=Marrakech&date=2024-12-01T10:00:00&seats=2`
- **Headers**:
  ```
  Authorization: Bearer <access_token>
  ```

## 📊 Monitoring

### Grafana Dashboard

Access Grafana at `http://localhost:3000` (admin/admin)

### Prometheus Metrics

Access Prometheus at `http://localhost:9090`

### Zipkin Tracing

Access Zipkin at `http://localhost:9411`

## 📂 Project Structure

```
services/
├── auth-service/        # Authentication service
├── booking-service/     # Booking management
├── ride-service/        # Ride management
└── ...
```

## ⚙️ Configuration

Configuration is managed centrally in the **Config Server**:

- **Config Repo**: `./infrastructure/config-repo`
- **Application Properties**: `application.properties` for each service
- **Profiles**: `dev`, `prod`, etc.

## 🔧 Building and Running Locally

### Build Services

```bash
# Build all services
mvn clean install

# Or build individual service
mvn clean install -pl services/ride-service -am
```

### Run Locally

```bash
# Run auth service
cd services/auth-service
mvn spring-boot:run

# Run ride service
cd services/ride-service
mvn spring-boot:run
```

## 📚 Documentation

- [Postman Test Guide](postman_test_guide.md)
- [API Documentation](API_DOCUMENTATION.md)

## 🤝 Contributing

1. Create a feature branch
2. Make your changes
3. Test thoroughly
4. Submit a pull request

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 📞 Support

For issues or questions, please open an issue in the repository.