package com.rihlavolt.authservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * UpdateUserRequest
 *
 * Request body for {@code PUT /api/auth/users/{userId}}.
 *
 * All fields are optional — only non-null fields will be updated.
 */
@Data
public class UpdateUserRequest {

    /** New email address (optional). */
    @Email(message = "Email must be valid")
    private String email;

    /** New first name (optional). */
    @Size(min = 1, max = 50, message = "First name must be between 1 and 50 characters")
    private String firstName;

    /** New last name (optional). */
    @Size(min = 1, max = 50, message = "Last name must be between 1 and 50 characters")
    private String lastName;

    /** New password (optional, minimum 6 characters). */
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    /** New role (optional). Accepted: PASSENGER, DRIVER, ADMIN. */
    @Pattern(regexp = "PASSENGER|DRIVER|ADMIN", message = "Role must be PASSENGER, DRIVER, or ADMIN")
    private String role;
}
