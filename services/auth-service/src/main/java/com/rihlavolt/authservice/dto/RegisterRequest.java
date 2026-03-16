package com.rihlavolt.authservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * RegisterRequest
 *
 * Request body for {@code POST /api/auth/register}.
 *
 * <p>All fields except {@code role} are mandatory.
 * {@code role} defaults to {@code PASSENGER} if omitted.</p>
 *
 * <p>Validation is enforced by Jakarta Bean Validation annotations and
 * reported by {@code GlobalExceptionHandler} as a 400 with field details.</p>
 */
@Data
public class RegisterRequest {

    /** Unique Keycloak username (3–50 characters). */
    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    private String username;

    /** User's email address – must be unique in the Keycloak realm. */
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    /** Plain-text password (minimum 6 characters). Stored as a hashed credential in Keycloak. */
    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    /** User's first name stored in Keycloak's user profile. */
    @NotBlank(message = "First name is required")
    private String firstName;

    /** User's last name stored in Keycloak's user profile. */
    @NotBlank(message = "Last name is required")
    private String lastName;

    /**
     * Realm role to assign to the new user.
     * Accepted values: {@code PASSENGER}, {@code DRIVER}, {@code ADMIN}.
     * Defaults to {@code PASSENGER} when omitted.
     */
    @Pattern(regexp = "PASSENGER|DRIVER|ADMIN", message = "Role must be PASSENGER, DRIVER, or ADMIN")
    private String role = "PASSENGER";
}
