# 👥 User Service - Documentation Complète
## 📚 Table des matières
1. [Aperçu](#aperçu)
2. [Architecture](#architecture)
3. [Installation](#installation)
4. [Configuration](#configuration)
5. [API Endpoints](#api-endpoints)
6. [DTOs](#dtos)
7. [Gestion des Erreurs](#gestion-des-erreurs)
8. [Exemples d'utilisation](#exemples-dutilisation)
9. [Tests](#tests)
10. [Déploiement](#déploiement)
---
## 🎯 Aperçu
Le **User Service** est un microservice Spring Boot responsable de la gestion des utilisateurs pour la plateforme RihlaVolt. Il fournit une API REST complète pour les opérations CRUD, l'authentification, et la gestion des rôles.
### Caractéristiques principales
- ✅ CRUD complet des utilisateurs
- ✅ Gestion des rôles (PASSENGER, DRIVER, ADMIN)
- ✅ Activation/Désactivation d'utilisateurs
- ✅ Hashage sécurisé des mots de passe (BCrypt)
- ✅ Service discovery avec Eureka
- ✅ Configuration centralisée
- ✅ Logging détaillé
- ✅ Gestion d'erreurs complète
---
## 🏗️ Architecture
### Stack Technique
```
Spring Boot 4.0.3
├── Spring Data JPA
├── Spring Security
├── Spring Cloud Eureka
├── Spring Cloud Config Client
├── PostgreSQL 15
├── JWT (JJWT)
└── Lombok
```
### Structure des dossiers
```
user-service/
├── src/main/java/com/rihlavolt/userservice/
│   ├── model/                    # Entités JPA
│   │   ├── User.java
│   │   └── UserRole.java
│   ├── dto/                      # Data Transfer Objects
│   │   ├── UserDTO.java
│   │   ├── CreateUserRequest.java
│   │   └── UpdateUserRequest.java
│   ├── repository/               # Accès base de données
│   │   └── UserRepository.java
│   ├── service/                  # Logique métier
│   │   ├── UserService.java
│   │   └── impl/
│   │       └── UserServiceImpl.java
│   ├── controller/               # Endpoints REST
│   │   └── UserController.java
│   ├── exception/                # Gestion erreurs
│   │   ├── UserNotFoundException.java
│   │   ├── UserAlreadyExistsException.java
│   │   └── ErrorResponse.java
│   ├── config/                   # Configuration
│   │   ├── GlobalExceptionHandler.java
│   │   ├── CorsConfig.java
│   │   └── SecurityConfig.java
│   └── UserServiceApplication.java
├── src/main/resources/
│   └── application.properties
├── pom.xml
└── Dockerfile
```
---
## 🚀 Installation
### Prérequis
- Java 17+
- Maven 3.8+
- PostgreSQL 15
- Docker & Docker Compose
### Étapes d'installation
#### 1. Cloner le repository
```bash
git clone https://github.com/rihlavolt/rihlavolt.git
cd RihlaVolt
```
#### 2. Build le projet
```bash
cd services/user-service
mvn clean package -DskipTests
```
#### 3. Démarrer avec Docker Compose
```bash
cd ../..
docker-compose up -d user-service user-service-db
```
#### 4. Vérifier le statut
```bash
curl http://localhost:8084/actuator/health
```
Réponse attendue:
```json
{
  "status": "UP"
}
```
---
## ⚙️ Configuration
### application.properties
```properties
spring.application.name=user-service
spring.config.import=optional:configserver:http://config-server:8888/
logging.level.root=INFO
logging.level.com.rihlavolt=DEBUG
jwt.secret=mySecretKeyForJWTTokenGenerationAndValidationPurpose123456789
jwt.expiration=300000
```
### user-service.properties (Config Server)
```properties
server.port=8084
spring.datasource.url=jdbc:postgresql://user-service-db:5432/user_service_db
spring.datasource.username=${POSTGRES_USER}
spring.datasource.password=${POSTGRES_PASSWORD}
spring.jpa.hibernate.ddl-auto=update
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
eureka.client.service-url.defaultZone=http://eureka-server:8761/eureka/
eureka.instance.prefer-ip-address=true
management.endpoints.web.exposure.include=health,info
```
### Variables d'environnement
```bash
POSTGRES_USER=rihlavolt_user
POSTGRES_PASSWORD=secure_password
```
---
## 🌐 API Endpoints
### 👥 Gestion des Utilisateurs
#### 1. Créer un utilisateur
**POST** `/api/users`
**Headers:**
```
Content-Type: application/json
```
**Body:**
```json
{
  "username": "passenger1",
  "email": "passenger@example.com",
  "firstName": "Jean",
  "lastName": "Dupont",
  "password": "SecurePass123!",
  "role": "PASSENGER"
}
```
**Response (201 Created):**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "username": "passenger1",
  "email": "passenger@example.com",
  "firstName": "Jean",
  "lastName": "Dupont",
  "role": "PASSENGER",
  "active": true,
  "emailVerified": false,
  "createdAt": "2026-03-05T12:00:00",
  "updatedAt": "2026-03-05T12:00:00"
}
```
---
#### 2. Récupérer tous les utilisateurs
**GET** `/api/users`
**Response (200 OK):**
```json
[
  {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "username": "passenger1",
    "email": "passenger@example.com",
    ...
  },
  {
    "id": "660e8400-e29b-41d4-a716-446655440001",
    "username": "driver1",
    ...
  }
]
```
---
#### 3. Récupérer un utilisateur par ID
**GET** `/api/users/{id}`
**URL Parameters:**
- `id` (string, required): UUID de l'utilisateur
**Response (200 OK):**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "username": "passenger1",
  ...
}
```
---
#### 4. Récupérer par username
**GET** `/api/users/username/{username}`
**URL Parameters:**
- `username` (string, required): Nom d'utilisateur
**Response (200 OK):**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "username": "passenger1",
  ...
}
```
---
#### 5. Récupérer par email
**GET** `/api/users/email/{email}`
**URL Parameters:**
- `email` (string, required): Adresse email
**Response (200 OK):**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "email": "passenger@example.com",
  ...
}
```
---
#### 6. Récupérer par rôle
**GET** `/api/users/role/{role}`
**URL Parameters:**
- `role` (string, required): `PASSENGER`, `DRIVER` ou `ADMIN`
**Response (200 OK):**
```json
[
  {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "role": "PASSENGER",
    ...
  }
]
```
---
#### 7. Mettre à jour un utilisateur
**PUT** `/api/users/{id}`
**Headers:**
```
Content-Type: application/json
```
**Body:**
```json
{
  "firstName": "Jean-Pierre",
  "lastName": "Dupont",
  "role": "DRIVER"
}
```
**Response (200 OK):**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "firstName": "Jean-Pierre",
  "role": "DRIVER",
  ...
}
```
---
#### 8. Supprimer un utilisateur
**DELETE** `/api/users/{id}`
**Response (204 No Content)**
---
#### 9. Activer un utilisateur
**POST** `/api/users/{id}/activate`
**Response (200 OK):**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "active": true,
  ...
}
```
---
#### 10. Désactiver un utilisateur
**POST** `/api/users/{id}/deactivate`
**Response (200 OK):**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "active": false,
  ...
}
```
---
#### 11. Vérifier si username existe
**GET** `/api/users/exists/username/{username}`
**Response (200 OK):**
```json
true
```
---
#### 12. Vérifier si email existe
**GET** `/api/users/exists/email/{email}`
**Response (200 OK):**
```json
false
```
---
### 🏥 Health & Info
#### Health Check
**GET** `/actuator/health`
**Response (200 OK):**
```json
{
  "status": "UP"
}
```
#### Service Info
**GET** `/actuator/info`
**Response (200 OK):**
```json
{
  "app": {
    "name": "user-service",
    "version": "0.0.1-SNAPSHOT"
  }
}
```
---
## 📦 DTOs
### CreateUserRequest
```java
{
  "username": "string",              // Unique, required
  "email": "string",                 // Unique, required, valid email
  "firstName": "string",             // Required
  "lastName": "string",              // Required
  "password": "string",              // Required, hashé en BCrypt
  "role": "PASSENGER|DRIVER|ADMIN"   // Optional, default: PASSENGER
}
```
### UpdateUserRequest
```java
{
  "firstName": "string",             // Optional
  "lastName": "string",              // Optional
  "email": "string",                 // Optional, unique
  "password": "string",              // Optional
  "role": "PASSENGER|DRIVER|ADMIN"   // Optional
}
```
### UserDTO
```java
{
  "id": "uuid",                      // Unique identifier
  "username": "string",              // Unique
  "email": "string",                 // Unique
  "firstName": "string",
  "lastName": "string",
  "role": "PASSENGER|DRIVER|ADMIN",
  "active": "boolean",
  "emailVerified": "boolean",
  "createdAt": "ISO 8601",
  "updatedAt": "ISO 8601"
}
```
---
## ⚠️ Gestion des Erreurs
### Codes HTTP
| Code | Description |
|------|-------------|
| 200 | OK - Requête réussie |
| 201 | Created - Ressource créée |
| 204 | No Content - Suppression réussie |
| 400 | Bad Request - Données invalides |
| 404 | Not Found - Ressource introuvable |
| 409 | Conflict - Ressource déjà existante |
| 500 | Internal Server Error - Erreur serveur |
### Format d'erreur
```json
{
  "status": 404,
  "message": "User not found with id: xxx",
  "error": "User not found",
  "timestamp": "2026-03-05T12:00:00",
  "path": "/api/users/xxx"
}
```
### Erreurs courantes
#### UserNotFoundException (404)
```json
{
  "status": 404,
  "message": "User not found with id: 550e8400-e29b-41d4-a716-446655440000",
  "error": "User not found"
}
```
#### UserAlreadyExistsException (409)
```json
{
  "status": 409,
  "message": "Username already exists: passenger1",
  "error": "User already exists"
}
```
#### Email Already Exists (409)
```json
{
  "status": 409,
  "message": "Email already exists: passenger@example.com",
  "error": "User already exists"
}
```
---
## 💡 Exemples d'utilisation
### Exemple 1: Créer et récupérer un utilisateur
```bash
# Créer un utilisateur
curl -X POST http://localhost:8084/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "username": "passenger1",
    "email": "passenger@example.com",
    "firstName": "Jean",
    "lastName": "Dupont",
    "password": "SecurePass123!",
    "role": "PASSENGER"
  }' | jq '.id' -r > user_id.txt
# Récupérer l'utilisateur
USER_ID=$(cat user_id.txt)
curl http://localhost:8084/api/users/$USER_ID | jq .
```
### Exemple 2: Mettre à jour et vérifier
```bash
# Mettre à jour
curl -X PUT http://localhost:8084/api/users/$USER_ID \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Jean-Pierre",
    "role": "DRIVER"
  }'
# Vérifier la mise à jour
curl http://localhost:8084/api/users/$USER_ID | jq .
```
### Exemple 3: Tester les erreurs
```bash
# Username déjà existant
curl -X POST http://localhost:8084/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "username": "passenger1",  # Déjà existe
    "email": "newuser@example.com",
    "firstName": "Test",
    "lastName": "User",
    "password": "Pass123!",
    "role": "PASSENGER"
  }' | jq .
# Réponse: 409 Conflict
```
---
## 🧪 Tests
### Utiliser Postman
1. **Importer la collection**
   - Ouvrir Postman
   - Click "Import"
   - Sélectionner: `User-Service-API-Tests.postman_collection.json`
2. **Exécuter les tests**
   - Cliquer sur chaque endpoint
   - Modifier les paramètres si nécessaire
   - Cliquer "Send"
### Utiliser cURL
```bash
# Health check
curl http://localhost:8084/actuator/health
# Lister tous les utilisateurs
curl http://localhost:8084/api/users
# Créer un utilisateur
curl -X POST http://localhost:8084/api/users \
  -H "Content-Type: application/json" \
  -d '{"username":"test","email":"test@test.com","firstName":"Test","lastName":"User","password":"Pass123!","role":"PASSENGER"}'
```
### Utiliser Maven
```bash
# Compiler
mvn clean compile
# Tester
mvn test
# Build JAR
mvn clean package
```
---
## 🐳 Déploiement
### Docker Compose
```bash
# Démarrer tous les services
docker-compose up -d
# Démarrer seulement user-service
docker-compose up -d user-service
# Voir les logs
docker-compose logs -f user-service
# Arrêter
docker-compose down
```
### Kubernetes
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: user-service
spec:
  replicas: 1
  selector:
    matchLabels:
      app: user-service
  template:
    metadata:
      labels:
        app: user-service
    spec:
      containers:
      - name: user-service
        image: user-service:latest
        ports:
        - containerPort: 8084
        env:
        - name: POSTGRES_HOST
          value: user-service-db
        - name: POSTGRES_PORT
          value: "5432"
```
---
## 📊 Statut du Service
### Vérifier la santé
```bash
curl http://localhost:8084/actuator/health | jq .
# Réponse:
# {
#   "status": "UP"
# }
```
### Vérifier l'enregistrement Eureka
```bash
curl http://localhost:8761/eureka/apps/USER-SERVICE | jq .
```
---
## 🔒 Sécurité
### Mots de passe
- Hashés avec BCrypt
- Jamais stockés en clair
- Salt aléatoire généré pour chaque mot de passe
### CORS
- Configuré pour toutes les origines
- Méthodes autorisées: GET, POST, PUT, DELETE
### Validation
- Tous les inputs validés
- Formats email vérifiés
- Longueurs de champs contrôlées
---
## 📝 Logging
### Niveaux
```
ROOT: INFO
com.rihlavolt: DEBUG
```
### Voir les logs
```bash
docker-compose logs -f user-service
```
---
## 🐛 Troubleshooting
### Port déjà utilisé
```bash
lsof -i :8084
kill -9 <PID>
```
### Base de données déconnectée
```bash
docker-compose restart user-service-db
```
### Service pas enregistré dans Eureka
```bash
curl http://localhost:8761
# Vérifier que le service apparaît
```
---
## 📞 Support
Pour plus d'informations:
- Voir la collection Postman: `User-Service-API-Tests.postman_collection.json`
- Voir la documentation API: `DOCUMENTATION.md`
- Voir le code source: `src/main/java/com/rihlavolt/userservice/`
---
**Dernière mise à jour: 2026-03-05**
