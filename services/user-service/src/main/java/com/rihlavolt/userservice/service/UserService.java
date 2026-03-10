package com.rihlavolt.userservice.service;

import com.rihlavolt.userservice.dto.CreateUserRequest;
import com.rihlavolt.userservice.dto.UpdateUserRequest;
import com.rihlavolt.userservice.dto.UserDTO;
import com.rihlavolt.userservice.enums.ReliabilityScore;
import com.rihlavolt.userservice.enums.UserRole;

import java.util.List;

public interface UserService {

    UserDTO createUser(CreateUserRequest request);

    UserDTO getUserById(String id);

    UserDTO getUserByUsername(String username);

    UserDTO getUserByEmail(String email);

    List<UserDTO> getAllUsers();

    List<UserDTO> getUsersByRole(UserRole role);

    UserDTO updateUser(String id, UpdateUserRequest request);

    void deleteUser(String id);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    UserDTO activateUser(String id);

    UserDTO deactivateUser(String id);

    UserDTO updateReliabilityScore(String id, ReliabilityScore reliabilityScore);
}

