package com.rihlavolt.authservice.controller;

import com.rihlavolt.authservice.dto.LoginRequest;
import com.rihlavolt.authservice.dto.RegisterRequest;
import com.rihlavolt.authservice.dto.RegisterResponse;
import com.rihlavolt.authservice.dto.TokenResponse;
import com.rihlavolt.authservice.dto.UpdateUserRequest;
import com.rihlavolt.authservice.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        TokenResponse token = authService.login(request);
        return ResponseEntity.ok(token);
    }    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
        RegisterResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // PUT /api/auth/users/{userId}
    @PutMapping("/users/{userId}")
    public ResponseEntity<Void> updateUser(
            @PathVariable String userId,
            @Valid @RequestBody UpdateUserRequest request) {
        authService.updateUser(userId, request);
        return ResponseEntity.noContent().build();
    }

    // DELETE /api/auth/users/{userId}
    @DeleteMapping("/users/{userId}")
    public ResponseEntity<Void> deleteUser(@PathVariable String userId) {
        authService.deleteUser(userId);
        return ResponseEntity.noContent().build();
    }
}
