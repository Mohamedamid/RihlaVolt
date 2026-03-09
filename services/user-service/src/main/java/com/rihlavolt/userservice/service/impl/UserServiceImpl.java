package com.rihlavolt.userservice.service.impl;

import com.rihlavolt.userservice.client.AuthServiceClient;
import com.rihlavolt.userservice.dto.CreateUserRequest;
import com.rihlavolt.userservice.dto.UpdateUserRequest;
import com.rihlavolt.userservice.dto.UserDTO;
import com.rihlavolt.userservice.exception.UserAlreadyExistsException;
import com.rihlavolt.userservice.exception.UserNotFoundException;
import com.rihlavolt.userservice.model.User;
import com.rihlavolt.userservice.enums.ReliabilityScore;
import com.rihlavolt.userservice.enums.UserRole;
import com.rihlavolt.userservice.repository.UserRepository;
import com.rihlavolt.userservice.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final AuthServiceClient authServiceClient;

    @Override
    public UserDTO createUser(CreateUserRequest request) {
        log.info("Creating new user with username: {}", request.getUsername());

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new UserAlreadyExistsException("Username already exists: " + request.getUsername());
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException("Email already exists: " + request.getEmail());
        }

        String keycloakUserId = authServiceClient.registerUserInKeycloak(request);

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
            .role(request.getRole() != null ? request.getRole() : UserRole.PASSENGER)
            .keycloakId(keycloakUserId)
                .active(true)
            .emailVerified(true)
                .build();

        User savedUser = userRepository.save(user);
        log.info("User created successfully with id: {}", savedUser.getId());

        return mapToDTO(savedUser);
    }

    @Override
    public UserDTO getUserById(String id) {
        log.info("Fetching user by id: {}", id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));
        return mapToDTO(user);
    }

    @Override
    public UserDTO getUserByUsername(String username) {
        log.info("Fetching user by username: {}", username);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("User not found with username: " + username));
        return mapToDTO(user);
    }

    @Override
    public UserDTO getUserByEmail(String email) {
        log.info("Fetching user by email: {}", email);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));
        return mapToDTO(user);
    }

    @Override
    public List<UserDTO> getAllUsers() {
        log.info("Fetching all users");
        return userRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<UserDTO> getUsersByRole(UserRole role) {
        log.info("Fetching users by role: {}", role);
        return userRepository.findByRole(role).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public UserDTO updateUser(String id, UpdateUserRequest request) {
        log.info("Updating user with id: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));

        if (request.getFirstName() != null) {
            user.setFirstName(request.getFirstName());
        }
        if (request.getLastName() != null) {
            user.setLastName(request.getLastName());
        }
        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new UserAlreadyExistsException("Email already exists: " + request.getEmail());
            }
            user.setEmail(request.getEmail());
        }

        User updatedUser = userRepository.save(user);

        if (user.getKeycloakId() != null && !user.getKeycloakId().isBlank()) {
            try {
                authServiceClient.updateUserInKeycloak(user.getKeycloakId(), request, user.getRole());
                log.info("User updated in Keycloak with keycloakId: {}", user.getKeycloakId());
            } catch (Exception ex) {
                log.error("Failed to update user in Keycloak: {}", ex.getMessage());
            }
        }

        log.info("User updated successfully with id: {}", id);

        return mapToDTO(updatedUser);
    }

    @Override
    @Transactional
    public void deleteUser(String id) {
        log.info("Deleting user with id: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));

        if (user.getKeycloakId() != null && !user.getKeycloakId().isBlank()) {
            try {
                authServiceClient.deleteUserInKeycloak(user.getKeycloakId());
                log.info("User deleted from Keycloak with keycloakId: {}", user.getKeycloakId());
            } catch (Exception ex) {
                log.error("Failed to delete user from Keycloak: {}", ex.getMessage());
            }
        }

        userRepository.deleteById(id);
        log.info("User deleted successfully with id: {}", id);
    }

    @Override
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    @Override
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    public UserDTO activateUser(String id) {
        log.info("Activating user with id: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));

        user.setActive(true);
        User updatedUser = userRepository.save(user);

        log.info("User activated successfully with id: {}", id);
        return mapToDTO(updatedUser);
    }

    @Override
    public UserDTO deactivateUser(String id) {
        log.info("Deactivating user with id: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));

        user.setActive(false);
        User updatedUser = userRepository.save(user);

        log.info("User deactivated successfully with id: {}", id);
        return mapToDTO(updatedUser);
    }

    @Override
    public UserDTO updateReliabilityScore(String id, ReliabilityScore reliabilityScore) {
        log.info("Updating reliability score for user id: {} to {}", id, reliabilityScore);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));

        user.setReliabilityScore(reliabilityScore);
        User updatedUser = userRepository.save(user);

        log.info("Reliability score updated successfully for user id: {}", id);
        return mapToDTO(updatedUser);
    }

    /**
     * Crée/met à jour un utilisateur depuis Keycloak
     * Appelé après création/mise à jour dans Keycloak
     */
    @Transactional
    public UserDTO syncUserFromKeycloak(String keycloakId, String username, String email,
                                        String firstName, String lastName, String role) {
        log.info("Syncing user from Keycloak with keycloakId: {}", keycloakId);

        User user = userRepository.findByKeycloakId(keycloakId)
                .orElse(User.builder()
                        .keycloakId(keycloakId)
                        .build());

        user.setUsername(username);
        user.setEmail(email);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setRole(UserRole.valueOf(role));
        user.setEmailVerified(true);
        user.setActive(true);

        User savedUser = userRepository.save(user);
        log.info("User synced successfully from Keycloak with id: {}", savedUser.getId());

        return mapToDTO(savedUser);
    }

    private UserDTO mapToDTO(User user) {
        return UserDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(user.getRole())
            .reliabilityScore(user.getReliabilityScore())
                .keycloakId(user.getKeycloakId())
                .active(user.isActive())
                .emailVerified(user.isEmailVerified())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}

