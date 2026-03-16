# RihlaVolt - Electric Carpooling Microservices Platform

![RihlaVolt Architecture](https://img.shields.io/badge/Architecture-Microservices-blue)
![Java Version](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.2-brightgreen)
![Docker](https://img.shields.io/badge/Docker-Ready-blue)

## 📌 Overview

**RihlaVolt** is a modern carpooling platform dedicated exclusively to electric vehicles. Built on a scalable Microservices Architecture using Java 17, Spring Boot, Spring Cloud, and Docker. It features a complete ecosystem with Service Discovery, API Gateway routing, centralized Configuration Management, Distributed Tracing, and robust OAuth2/OIDC Security via Keycloak.

---

## 🏗️ Architecture & Services

| Service | Port | Description |
|---------|------|-------------|
| **Config Server** | `8888` | Centralized Configuration Management for all microservices |
| **Eureka Server** | `8761` | Service Discovery and Registry |
| **API Gateway** | `8080` | Single entry point for all client requests & routing |
| **Keycloak** | `8083` | Identity and Access Management (OAuth2, JWT) |
| **Auth Service** | `8081` | Authentication logic and internal Keycloak integration |
| **User Service** | `8086` | Manages Users profiles, Reliability scores, and Vehicles |
| **Ride Service** | `8082` | Manages Routes, Electric Vehicle rides, and Search |
| **Booking Service** | `8084` | Manages Ride Bookings and passenger assignments |
| **PostgreSQL** | `5433` | Primary Database for Core Services |
| **User PostgreSQL**| `5434` | Dedicated DB for the User Service |
| **Zipkin** | `9411` | Distributed Tracing UI |
| **Prometheus** | `9090` | Metrics Collection |
| **Grafana** | `3000` | System Monitoring and Visualization |

---

## 🚀 Quick Start (Docker)

### Prerequisites
- **Docker** and **Docker Compose** installed
- **Java 17 JRE/JDK** (required to compile before building images)
- **Maven**

### 1. Build the Services (Important)
Because some Dockerfiles use pre-built JARs, you must compile them locally first:
```bash
# In the root RihlaVolt directory, run Maven builds for the services:
mvn clean package -DskipTests -f services/auth-service/pom.xml
mvn clean package -DskipTests -f services/user-service/pom.xml
mvn clean package -DskipTests -f services/ride-service/pom.xml
mvn clean package -DskipTests -f services/booking-service/pom.xml
mvn clean package -DskipTests -f infrastructure/config-server/pom.xml
mvn clean package -DskipTests -f infrastructure/eureka-server/pom.xml
mvn clean package -DskipTests -f infrastructure/gateway/pom.xml
```

### 2. Start the Stack
```bash
docker-compose up -d --build
```
*Note: Keycloak may take up to 60 seconds to fully initialize and import the `rihlavolt` realm.*

### 3. Verify Health
```bash
docker-compose ps
docker-compose logs -f
```

---

## 🔑 Authentication (Keycloak)
Security is fully managed by Keycloak. Endpoints require a legitimate `Bearer Token`.
- **Realm**: `rihlavolt`
- **Client**: `gateway-client` (Public mapping)
- **Roles generated**: `DRIVER`, `PASSENGER`

### Test Users
Keycloak is pre-loaded with these test credentials:
- Driver: `driver2` / `password`
- Passenger: `passenger2` / `password`

---

## 🧪 Testing the APIs (Postman Collection)

A highly comprehensive **Postman Collection** is provided to make testing the APIs plug-and-play. It automatically retrieves and stores OAuth tokens.

1. **Import the Collection**: In Postman, click `Import` -> Select the file `postman/RihlaVolt_Complete_API_Tests.postman_collection.json` located in the root of this project.
2. **Authenticate**: Open the imported collection, go to the folder `0. Authentication (Keycloak)`, and run the request **Get Access Token (Driver)**.
3. *(Magic)*: Postman will automatically save the `access_token` to the collection variables.
4. **Test Everything**: You can now freely test User creations, Vehicle registrations, Ride publications, and Bookings without manually copying JWT tokens!

---

## 📂 Project Structure

```text
├── infrastructure/
│   ├── config-repo/         # Centralized properties files (*.properties)
│   ├── config-server/       # Spring Cloud Config Server (Port 8888)
│   ├── eureka-server/       # Netflix Eureka Service Discovery (Port 8761)
│   └── gateway/             # Spring Cloud Gateway (Port 8080)
├── services/
│   ├── auth-service/        # (Port 8081)
│   ├── booking-service/     # (Port 8084)
│   ├── ride-service/        # (Port 8082)
│   └── user-service/        # (Port 8086)
├── docker/
│   ├── init-scripts/        # Keycloak realm exported JSON
│   └── prometheus/          # Monitoring scraping config
├── postman/
│   └── RihlaVolt_Complete_API_Tests.postman_collection.json # 🚀 The Main Testing Suite
└── docker-compose.yml       # Orchestrates the entire architecture
```

---

## 📊 Observability
- **Zipkin Tracing UI**: Available at `http://localhost:9411` (Track requests bouncing through API Gateway -> Microservices)
- **Eureka Dashboard**: Available at `http://localhost:8761` (Verify services are registered safely)
- **Grafana Monitoring**: Available at `http://localhost:3000` (Login: `admin` / `admin`)
- **Prometheus UI**: Available at `http://localhost:9090`