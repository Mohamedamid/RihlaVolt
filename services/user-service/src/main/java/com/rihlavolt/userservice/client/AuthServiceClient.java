package com.rihlavolt.userservice.client;

import com.rihlavolt.userservice.client.dto.AuthRegisterRequest;
import com.rihlavolt.userservice.client.dto.AuthRegisterResponse;
import com.rihlavolt.userservice.client.dto.AuthUpdateRequest;
import com.rihlavolt.userservice.dto.CreateUserRequest;
import com.rihlavolt.userservice.dto.UpdateUserRequest;
import com.rihlavolt.userservice.enums.UserRole;
import com.rihlavolt.userservice.exception.AuthServiceIntegrationException;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class AuthServiceClient {

    private final AuthFeignClient authFeignClient;

    public String registerUserInKeycloak(CreateUserRequest request) {
        AuthRegisterRequest authRequest = AuthRegisterRequest.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(request.getPassword())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .role(request.getRole() != null ? request.getRole().name() : UserRole.PASSENGER.name())
                .build();

        try {
            AuthRegisterResponse body = authFeignClient.register(authRequest);
            if (body == null || body.getUserId() == null || body.getUserId().isBlank()) {
                throw new AuthServiceIntegrationException("Auth-service returned empty Keycloak user id");
            }

            return body.getUserId();
        } catch (FeignException ex) {
            log.error("Auth-service registration failed: status={}, body={}", ex.status(), ex.contentUTF8());
            throw new AuthServiceIntegrationException("Failed to create user in Keycloak via auth-service: " + ex.contentUTF8(), ex);
        } catch (Exception ex) {
            log.error("Auth-service is unavailable: {}", ex.getMessage());
            throw new AuthServiceIntegrationException("Auth-service is unavailable", ex);
        }
    }

    public void updateUserInKeycloak(String keycloakId, UpdateUserRequest request, UserRole role) {
        AuthUpdateRequest authRequest = AuthUpdateRequest.builder()
                .email(request.getEmail())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .role(role.name())
                .build();

        try {
            authFeignClient.updateUser(keycloakId, authRequest);
            log.info("User updated successfully in Keycloak with keycloakId: {}", keycloakId);
        } catch (FeignException ex) {
            log.error("Auth-service update failed: status={}, body={}", ex.status(), ex.contentUTF8());
            throw new AuthServiceIntegrationException("Failed to update user in Keycloak via auth-service: " + ex.contentUTF8(), ex);
        } catch (Exception ex) {
            log.error("Auth-service is unavailable: {}", ex.getMessage());
            throw new AuthServiceIntegrationException("Auth-service is unavailable", ex);
        }
    }

    public void deleteUserInKeycloak(String keycloakId) {
        try {
            authFeignClient.deleteUser(keycloakId);
            log.info("User deleted successfully from Keycloak with keycloakId: {}", keycloakId);
        } catch (FeignException ex) {
            log.error("Auth-service delete failed: status={}, body={}", ex.status(), ex.contentUTF8());
            throw new AuthServiceIntegrationException("Failed to delete user from Keycloak via auth-service: " + ex.contentUTF8(), ex);
        } catch (Exception ex) {
            log.error("Auth-service is unavailable: {}", ex.getMessage());
            throw new AuthServiceIntegrationException("Auth-service is unavailable", ex);
        }
    }
}
