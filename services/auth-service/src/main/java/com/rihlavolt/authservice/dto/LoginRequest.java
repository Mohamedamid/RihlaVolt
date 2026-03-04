package com.rihlavolt.authservice.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * LoginRequest
 *
 * Request body for {@code POST /api/auth/login}.
 *
 * <p>Both fields are mandatory. On validation failure the
 * {@code GlobalExceptionHandler} returns a 400 with per-field messages.</p>
 */
@Data
public class LoginRequest {

    /** Keycloak username of the existing account. */
    @NotBlank(message = "Username is required")
    private String username;

    /** Plain-text password (sent over HTTPS only). */
    @NotBlank(message = "Password is required")
    private String password;
}
