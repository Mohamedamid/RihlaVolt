# How to Add a New Service (e.g. user-service)

This guide shows how to add a microservice that:
- Fetches its config from **Config Server**
- Registers with **Eureka**
- Has its own **independent PostgreSQL database container**

---

## 1. Maven Dependencies (`pom.xml`)

Add these to your service's `pom.xml` dependencies:

```xml
<!-- Config Server Client -->
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-config</artifactId>
</dependency>

<!-- Eureka Client -->
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-netflix-eureka-client</artifactId>
</dependency>

<!-- PostgreSQL -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <scope>runtime</scope>
</dependency>

<!-- Actuator (health checks) -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
```

And add Spring Cloud BOM in `<dependencyManagement>`:

```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.springframework.cloud</groupId>
            <artifactId>spring-cloud-dependencies</artifactId>
            <version>2025.1.0</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

---

## 2. Local Properties (`src/main/resources/application.properties`)

```properties
spring.application.name=user-service
spring.config.import=optional:configserver:http://config-server:8888/
```

> `spring.application.name` must match the config file name in config-repo.

---

## 3. Config Repo Properties (`infrastructure/config-repo/user-service.properties`)

```properties
server.port=8081

# Database - Points to independent user-service database container
spring.datasource.url=jdbc:postgresql://user-service-db:5432/user_service_db
spring.datasource.username=${POSTGRES_USER:rihlavolt_user}
spring.datasource.password=${POSTGRES_PASSWORD:password}
spring.jpa.hibernate.ddl-auto=update
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect

# Eureka
eureka.client.service-url.defaultZone=http://eureka-server:8761/eureka/
eureka.instance.prefer-ip-address=true

# Actuator
management.endpoints.web.exposure.include=health,info
```

> Note: The database host is now `user-service-db` (the service's own database container).

---

## 4. Dockerfile (`services/user-service/Dockerfile`)

```dockerfile
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
RUN apk add --no-cache curl
COPY target/*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java","-jar","app.jar"]
```

---

## 5. Docker Compose (`docker-compose.yml`)

Each service now has its own PostgreSQL container. Update `docker-compose.yml`:

### 5.1 Add independent database container for user-service

```yaml
  user-service-db:
    image: postgres:15
    container_name: volt-user-service-db
    environment:
      POSTGRES_USER: ${POSTGRES_USER:rihlavolt_user}
      POSTGRES_PASSWORD: ${POSTGRES_PASSWORD:password}
      POSTGRES_DB: user_service_db
    ports:
      - "5434:5432"
    volumes:
      - user-service-db-data:/var/lib/postgresql/data
    networks:
      - rihlavolt-net
    restart: unless-stopped
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U ${POSTGRES_USER:rihlavolt_user}"]
      interval: 10s
      timeout: 5s
      retries: 10
```

### 5.2 Add the user-service application container

```yaml
  user-service:
    build: ./services/user-service
    container_name: volt-user-service
    ports:
      - "8081:8081"
    environment:
      POSTGRES_USER: ${POSTGRES_USER:rihlavolt_user}
      POSTGRES_PASSWORD: ${POSTGRES_PASSWORD:password}
    depends_on:
      config-server:
        condition: service_healthy
      eureka-server:
        condition: service_healthy
      user-service-db:
        condition: service_healthy
    networks:
      - rihlavolt-net
    restart: unless-stopped
```

### 5.3 Update docker-compose volumes section

Add the new database volume at the end of `docker-compose.yml`:

```yaml
volumes:
  postgres-data:
  user-service-db-data:
  # Add more service-db-data volumes as needed for each new service
```

---

## 6. Template for Additional Services

For each new service (e.g., `order-service`, `product-service`):

### Database Container
```yaml
  <service-name>-db:
    image: postgres:15
    container_name: volt-<service-name>-db
    environment:
      POSTGRES_USER: ${POSTGRES_USER:rihlavolt_user}
      POSTGRES_PASSWORD: ${POSTGRES_PASSWORD:password}
      POSTGRES_DB: <service-name>_db
    ports:
      - "<unique-port>:5432"  # Use unique port (5435, 5436, etc.)
    volumes:
      - <service-name>-db-data:/var/lib/postgresql/data
    networks:
      - rihlavolt-net
    restart: unless-stopped
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U ${POSTGRES_USER:rihlavolt_user}"]
      interval: 10s
      timeout: 5s
      retries: 10
```

### Application Container
```yaml
  <service-name>:
    build: ./services/<service-name>
    container_name: volt-<service-name>
    ports:
      - "<unique-port>:8000"  # Use unique application port
    environment:
      POSTGRES_USER: ${POSTGRES_USER:rihlavolt_user}
      POSTGRES_PASSWORD: ${POSTGRES_PASSWORD:password}
    depends_on:
      config-server:
        condition: service_healthy
      eureka-server:
        condition: service_healthy
      <service-name>-db:
        condition: service_healthy
    networks:
      - rihlavolt-net
    restart: unless-stopped
```

### Config File
Create `infrastructure/config-repo/<service-name>.properties`:
```properties
server.port=<unique-port>

# Database - Points to service's own database container
spring.datasource.url=jdbc:postgresql://<service-name>-db:5432/<service-name>_db
spring.datasource.username=${POSTGRES_USER:rihlavolt_user}
spring.datasource.password=${POSTGRES_PASSWORD:password}
spring.jpa.hibernate.ddl-auto=update
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect

# Eureka
eureka.client.service-url.defaultZone=http://eureka-server:8761/eureka/
eureka.instance.prefer-ip-address=true

# Actuator
management.endpoints.web.exposure.include=health,info
```

---

## 7. Build & Run

```bash
# Build the JAR
mvn clean package -DskipTests -f services/user-service/pom.xml

# Start everything
docker-compose up --build -d

# View logs
docker-compose logs -f user-service
docker-compose logs -f user-service-db
```

---

## 8. Verify

1. Check Eureka Dashboard: `http://localhost:8761`
   → `USER-SERVICE` should appear in registered instances.

2. Check Config Server: `http://localhost:8888/user-service/default`
   → Should return the properties from config-repo.

3. Check service health: `http://localhost:8081/actuator/health`

4. Check database connection:
   ```bash
   # Connect to user-service database
   docker exec -it volt-user-service-db psql -U rihlavolt_user -d user_service_db
   # List tables: \dt
   ```

---

## 9. Benefits of Independent Database Containers

| Benefit | Description |
|---------|-------------|
| **Isolation** | Each service's data is completely isolated; no shared schema risks |
| **Scalability** | Services can have different database configurations/resources |
| **Resilience** | Database failure of one service doesn't affect others |
| **Backup & Recovery** | Independent backup strategies per service |
| **Performance** | No resource contention between services' databases |
| **Multi-tenancy** | Easy to scale services independently |

---

## 10. Checklist for Each New Service

| Step | What to do |
|------|-----------|
| 1 | Add `spring-cloud-starter-config` + `eureka-client` to `pom.xml` |
| 2 | Set `spring.application.name` and `spring.config.import` in local `application.properties` |
| 3 | Create `<service-name>.properties` in `infrastructure/config-repo/` |
| 4 | Create `Dockerfile` in `services/<service-name>/` |
| 5 | **Add independent `<service-name>-db` PostgreSQL container to `docker-compose.yml`** |
| 6 | **Add `<service-name>-db-data` volume to docker-compose volumes section** |
| 7 | Add service application container to `docker-compose.yml` |
| 8 | Build JAR, then `docker-compose up --build -d` |
| 9 | Verify service registers in Eureka and database connectivity works |

---

## Example Port Mapping Reference

When adding multiple services, use this port scheme:

| Service | App Port | DB Port | Database Name |
|---------|----------|---------|---------------|
| user-service | 8081 | 5434 | user_service_db |
| order-service | 8082 | 5435 | order_service_db |
| product-service | 8083 | 5436 | product_service_db |
| payment-service | 8084 | 5437 | payment_service_db |
| config-server | 8888 | - | - |
| eureka-server | 8761 | - | - |