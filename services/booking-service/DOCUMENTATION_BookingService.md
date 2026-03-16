# 📋 Documentation — Booking Service
> **Projet :** RihlaVolt  
> **Service :** booking-service  
> **Port :** `8083`  
> **Version :** `0.0.1-SNAPSHOT`  
> **Java :** 17 | **Spring Boot :** 3.4.2 | **Spring Cloud :** 2024.0.0

---

## 📌 Description

Le **Booking Service** est le microservice responsable de la gestion des réservations (bookings) dans la plateforme RihlaVolt. Il permet à un passager de réserver un trajet (ride) en vérifiant d'abord la disponibilité de ce trajet via le **Ride Service**.

---

## 🏗️ Architecture & Structure

```
booking-service/
├── controllers/
│   └── BookingController.java       → Endpoints REST
├── services/
│   └── BookingService.java          → Logique métier + Circuit Breaker
├── entities/
│   ├── Booking.java                 → Entité JPA
│   └── BookingStatus.java           → Enum des statuts
├── repositories/
│   └── BookingRepository.java       → Accès base de données (JPA)
├── clients/
│   └── RideClient.java              → Feign Client → Ride Service
├── config/
│   └── FeignClientInterceptor.java  → Propagation du token JWT
└── resources/
    └── application.properties       → Configuration
```

---

## 🔗 Dépendances (pom.xml)

| Dépendance | Rôle |
|---|---|
| `spring-boot-starter-web` | API REST |
| `spring-boot-starter-data-jpa` | Persistance base de données |
| `postgresql` | Driver PostgreSQL |
| `spring-cloud-starter-config` | Config Server centralisé |
| `spring-cloud-starter-netflix-eureka-client` | Enregistrement Eureka |
| `spring-cloud-starter-openfeign` | Communication inter-services |
| `resilience4j-spring-boot3` | Circuit Breaker |
| `spring-boot-starter-oauth2-resource-server` | Sécurité JWT / Keycloak |
| `spring-boot-starter-actuator` | Health checks & monitoring |
| `lombok` | Réduction du boilerplate Java |

---

## 🗄️ Entité — `Booking`

```java
@Entity
@Table(name = "bookings")
public class Booking {
    Long id;          // Clé primaire auto-générée
    Long rideId;      // ID du trajet réservé
    Long passengerId; // ID du passager
    BookingStatus status; // Statut de la réservation
}
```

### Statuts disponibles (`BookingStatus`)

| Statut | Description |
|---|---|
| `PENDING` | Réservation en attente de confirmation |
| `CONFIRMED` | Réservation confirmée |
| `COMPLETED` | Trajet terminé |
| `CANCELED` | Réservation annulée (ou fallback Circuit Breaker) |

---

## 🌐 API REST

**Base URL :** `/api/bookings`

| Méthode | Endpoint | Description | Body |
|---|---|---|---|
| `POST` | `/api/bookings` | Créer une nouvelle réservation | `Booking` (JSON) |

### Exemple de requête

**POST** `/api/bookings`

```json
{
  "rideId": 1,
  "passengerId": 42
}
```

### Exemple de réponse (succès)

```json
{
  "id": 7,
  "rideId": 1,
  "passengerId": 42,
  "status": "PENDING"
}
```

### Exemple de réponse (fallback — Ride Service indisponible)

```json
{
  "id": 8,
  "rideId": 1,
  "passengerId": 42,
  "status": "CANCELED"
}
```

---

## ⚙️ Logique Métier — `BookingService`

### Flux normal (`saveBooking`)

```
Client → POST /api/bookings
           ↓
    RideClient.getRideById(rideId)   ← appel Feign vers Ride Service
           ↓
    booking.setStatus(PENDING)
           ↓
    bookingRepository.save(booking)
           ↓
    Retourne le Booking sauvegardé
```

### Flux fallback (Circuit Breaker déclenché)

```
Ride Service indisponible / timeout
           ↓
    fallbackCreate() appelé
           ↓
    booking.setStatus(CANCELED)
           ↓
    bookingRepository.save(booking)  ← sauvegardé quand même pour garder l'ID
           ↓
    Retourne le Booking avec statut CANCELED
```

---

## 🔌 Feign Client — `RideClient`

Permet d'appeler le **Ride Service** directement via HTTP.

```java
@FeignClient(name = "ride-service", url = "http://volt-ride-service:8082")
public interface RideClient {
    @GetMapping("/api/rides/{id}")
    Object getRideById(@PathVariable("id") Long id);
}
```

| Propriété | Valeur |
|---|---|
| Nom du service | `ride-service` |
| URL Docker | `http://volt-ride-service:8082` |
| Endpoint appelé | `GET /api/rides/{id}` |

---

## 🔐 Sécurité — `FeignClientInterceptor`

Lors de chaque appel Feign vers le Ride Service, l'intercepteur **propage automatiquement le token JWT** de la requête entrante.

```
Requête entrante (avec Authorization: Bearer <token>)
           ↓
    FeignClientInterceptor.apply()
           ↓
    Ajoute le header Authorization dans la requête Feign sortante
           ↓
    Ride Service reçoit le token et peut valider l'utilisateur
```

---

## 🛡️ Circuit Breaker — Resilience4j

| Paramètre | Valeur |
|---|---|
| Nom de l'instance | `rideService` |
| Taille de la fenêtre glissante | `10` appels |
| Health indicator | `activé` |
| Méthode de fallback | `fallbackCreate(Booking, Throwable)` |

> Le Circuit Breaker protège le service contre les pannes du Ride Service. Si ce dernier est indisponible, la réservation est tout de même sauvegardée avec le statut `CANCELED`.

---

## ⚙️ Configuration — `application.properties`

```properties
spring.application.name=booking-service
spring.config.import=optional:configserver:http://config-server:8888/

# Logs SQL (debug)
logging.level.org.hibernate.SQL=DEBUG
logging.level.org.hibernate.type.descriptor.sql.BasicBinder=TRACE

# Logs Feign Client
logging.level.com.rihlavolt.bookingservice.clients.RideClient=DEBUG

# Circuit Breaker
resilience4j.circuitbreaker.instances.rideService.registerHealthIndicator=true
resilience4j.circuitbreaker.instances.rideService.slidingWindowSize=10
```

---

## 🐳 Docker

Le service utilise le JAR pré-compilé directement (pas de build Maven dans Docker) :

```dockerfile
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
RUN apk add --no-cache curl
COPY target/*.jar app.jar
EXPOSE 8083
ENTRYPOINT ["java","-jar","app.jar"]
```

> ⚠️ Le JAR doit être compilé en local avec `mvn package -DskipTests` **avant** de lancer `docker compose up`.

---

## 🔄 Communication inter-services

```
┌─────────────┐     POST /api/bookings     ┌─────────────────┐
│   Client    │ ─────────────────────────► │ booking-service │
│  (Gateway)  │                            │   port: 8083    │
└─────────────┘                            └────────┬────────┘
                                                    │ Feign Client
                                                    │ GET /api/rides/{id}
                                                    ▼
                                           ┌─────────────────┐
                                           │  ride-service   │
                                           │   port: 8082    │
                                           └─────────────────┘
```

---

## 📊 Endpoints Actuator (Monitoring)

| Endpoint | Description |
|---|---|
| `/actuator/health` | État de santé du service |
| `/actuator/health/circuitbreakers` | État du Circuit Breaker |
| `/actuator/info` | Informations sur le service |

---

## ✅ Points clés à retenir

1. **Le booking-service ne construit pas le JAR dans Docker** → compiler en local d'abord
2. **Le Circuit Breaker** sauvegarde quand même la réservation avec `CANCELED` en cas de panne
3. **Le token JWT est propagé automatiquement** via `FeignClientInterceptor` vers le Ride Service
4. **La configuration est centralisée** via le Config Server (`config-server:8888`)
5. **Le service s'enregistre sur Eureka** pour la découverte de services

