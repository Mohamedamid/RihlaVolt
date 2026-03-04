package com.rihlavolt.authservice.service;

import com.rihlavolt.authservice.dto.LoginRequest;
import com.rihlavolt.authservice.dto.RegisterRequest;
import com.rihlavolt.authservice.dto.RegisterResponse;
import com.rihlavolt.authservice.dto.TokenResponse;
import com.rihlavolt.authservice.dto.UpdateUserRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final WebClient webClient;

    @Value("${keycloak.realm}")
    private String realm;

    @Value("${keycloak.admin.client-id}")
    private String adminClientId;

    @Value("${keycloak.admin.client-secret}")
    private String adminClientSecret;

    @Value("${keycloak.client-id}")
    private String clientId;

    public TokenResponse login(LoginRequest request) {
        log.info("Login attempt for user: {}", request.getUsername());

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "password");
        form.add("client_id", clientId);
        form.add("username", request.getUsername());
        form.add("password", request.getPassword());

        return webClient.post()
                .uri("/realms/{realm}/protocol/openid-connect/token", realm)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(BodyInserters.fromFormData(form))
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, response ->
                        response.bodyToMono(String.class).flatMap(body -> {
                            log.error("Login failed for {}: {}", request.getUsername(), body);
                            return Mono.error(new ResponseStatusException(response.statusCode(),
                                    "Invalid credentials"));
                        }))
                .bodyToMono(TokenResponse.class)
                .block();
    }

    public RegisterResponse register(RegisterRequest request) {
        log.info("Registering new user: {} with role: {}", request.getUsername(), request.getRole());

        String adminToken = getAdminToken();
        String userId = createKeycloakUser(adminToken, request);
        assignRole(adminToken, userId, request.getRole());

        log.info("User {} created successfully with id: {}", request.getUsername(), userId);
        return new RegisterResponse("User registered successfully", userId);
    }

    private String getAdminToken() {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "client_credentials");
        form.add("client_id", adminClientId);
        form.add("client_secret", adminClientSecret);

        TokenResponse token = webClient.post()
                .uri("/realms/{realm}/protocol/openid-connect/token", realm)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(BodyInserters.fromFormData(form))
                .retrieve()
                .onStatus(HttpStatusCode::isError, response ->
                        response.bodyToMono(String.class).flatMap(body -> {
                            log.error("Failed to obtain admin token: {}", body);
                            return Mono.error(new ResponseStatusException(response.statusCode(),
                                    "Failed to obtain admin token"));
                        }))
                .bodyToMono(TokenResponse.class)
                .block();

        return token.getAccessToken();
    }

    private String createKeycloakUser(String adminToken, RegisterRequest request) {
        Map<String, Object> userRepresentation = Map.of(
                "username", request.getUsername(),
                "email", request.getEmail(),
                "firstName", request.getFirstName(),
                "lastName", request.getLastName(),
                "enabled", true,
                "emailVerified", true,
                "credentials", List.of(Map.of(
                        "type", "password",
                        "value", request.getPassword(),
                        "temporary", false
                ))
        );

        var response = webClient.post()
                .uri("/admin/realms/{realm}/users", realm)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(userRepresentation)
                .retrieve()
                .onStatus(status -> status.value() == 409, r ->
                        Mono.error(new ResponseStatusException(r.statusCode(),
                                "Username or email already exists")))
                .onStatus(HttpStatusCode::isError, r ->
                        r.bodyToMono(String.class).flatMap(body -> {
                            log.error("Failed to create user: {}", body);
                            return Mono.error(new ResponseStatusException(r.statusCode(),
                                    "Failed to create user: " + body));
                        }))
                .toBodilessEntity()
                .block();

        String location = response.getHeaders().getFirst(HttpHeaders.LOCATION);
        if (location == null) {
            throw new ResponseStatusException(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR,
                    "Could not determine new user ID from Keycloak response");
        }
        return location.substring(location.lastIndexOf('/') + 1);
    }

    private void assignRole(String adminToken, String userId, String roleName) {
        Map roleRep = webClient.get()
                .uri("/admin/realms/{realm}/roles/{role}", realm, roleName)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                .retrieve()
                .onStatus(HttpStatusCode::isError, r ->
                        r.bodyToMono(String.class).flatMap(body ->
                                Mono.error(new ResponseStatusException(r.statusCode(),
                                        "Role not found: " + roleName))))
                .bodyToMono(Map.class)
                .block();

        webClient.post()
                .uri("/admin/realms/{realm}/users/{userId}/role-mappings/realm", realm, userId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(List.of(roleRep))
                .retrieve()
                .onStatus(HttpStatusCode::isError, r ->
                        r.bodyToMono(String.class).flatMap(body ->
                                Mono.error(new ResponseStatusException(r.statusCode(),
                                        "Failed to assign role: " + body))))
                .toBodilessEntity()
                .block();        log.info("Role {} assigned to user {}", roleName, userId);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // UPDATE USER
    // ─────────────────────────────────────────────────────────────────────────

    public void updateUser(String userId, UpdateUserRequest request) {
        log.info("Updating user: {}", userId);
        String adminToken = getAdminToken();

        // Build a partial representation — only include non-null fields
        java.util.Map<String, Object> body = new java.util.HashMap<>();
        if (request.getEmail()     != null) body.put("email",     request.getEmail());
        if (request.getFirstName() != null) body.put("firstName", request.getFirstName());
        if (request.getLastName()  != null) body.put("lastName",  request.getLastName());
        if (request.getPassword()  != null) {
            body.put("credentials", List.of(Map.of(
                    "type",      "password",
                    "value",     request.getPassword(),
                    "temporary", false
            )));
        }

        webClient.put()
                .uri("/admin/realms/{realm}/users/{userId}", realm, userId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .retrieve()
                .onStatus(status -> status.value() == 404, r ->
                        Mono.error(new ResponseStatusException(
                                org.springframework.http.HttpStatus.NOT_FOUND, "User not found: " + userId)))
                .onStatus(HttpStatusCode::isError, r ->
                        r.bodyToMono(String.class).flatMap(b -> {
                            log.error("Failed to update user {}: {}", userId, b);
                            return Mono.error(new ResponseStatusException(r.statusCode(),
                                    "Failed to update user: " + b));
                        }))
                .toBodilessEntity()
                .block();

        // Update role if requested
        if (request.getRole() != null) {
            assignRole(adminToken, userId, request.getRole());
        }

        log.info("User {} updated successfully", userId);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // DELETE USER
    // ─────────────────────────────────────────────────────────────────────────

    public void deleteUser(String userId) {
        log.info("Deleting user: {}", userId);
        String adminToken = getAdminToken();

        webClient.delete()
                .uri("/admin/realms/{realm}/users/{userId}", realm, userId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                .retrieve()
                .onStatus(status -> status.value() == 404, r ->
                        Mono.error(new ResponseStatusException(
                                org.springframework.http.HttpStatus.NOT_FOUND, "User not found: " + userId)))
                .onStatus(HttpStatusCode::isError, r ->
                        r.bodyToMono(String.class).flatMap(b -> {
                            log.error("Failed to delete user {}: {}", userId, b);
                            return Mono.error(new ResponseStatusException(r.statusCode(),
                                    "Failed to delete user: " + b));
                        }))
                .toBodilessEntity()
                .block();

        log.info("User {} deleted successfully", userId);
    }
}
