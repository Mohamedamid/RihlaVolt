package com.rihlavolt.authservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * RegisterResponse
 *
 * Response body returned by {@code POST /api/auth/register} on success (HTTP 201).
 *
 * <p>Example:</p>
 * <pre>
 * {
 *   "message": "User registered successfully",
 *   "userId":  "3fa85f64-5717-4562-b3fc-2c963f66afa6"
 * }
 * </pre>
 */
@Data
@AllArgsConstructor
public class RegisterResponse {

    /** Human-readable confirmation message. */
    private String message;

    /** Keycloak-assigned UUID of the newly created user. */
    private String userId;
}
