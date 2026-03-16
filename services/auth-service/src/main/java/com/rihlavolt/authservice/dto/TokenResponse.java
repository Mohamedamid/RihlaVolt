package com.rihlavolt.authservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * TokenResponse
 *
 * Maps the JSON body returned by Keycloak's token endpoint
 * ({@code /realms/{realm}/protocol/openid-connect/token}).
 *
 * <p>This object is returned directly to the client on a successful
 * {@code POST /api/auth/login} call.</p>
 *
 * <p>The {@code @JsonProperty} annotations handle the snake_case field names
 * that Keycloak uses ({@code access_token}, {@code expires_in}, etc.).</p>
 */
@Data
public class TokenResponse {

    /** JWT access token to be sent as {@code Authorization: Bearer <token>} on subsequent requests. */
    @JsonProperty("access_token")
    private String accessToken;

    /** Lifetime of the access token in seconds (default: 300 s = 5 min in Keycloak). */
    @JsonProperty("expires_in")
    private int expiresIn;

    /** JWT refresh token used to obtain a new access token without re-authentication. */
    @JsonProperty("refresh_token")
    private String refreshToken;

    /** Lifetime of the refresh token in seconds. */
    @JsonProperty("refresh_expires_in")
    private int refreshExpiresIn;

    /** Always {@code Bearer} for Keycloak JWTs. */
    @JsonProperty("token_type")
    private String tokenType;

    /** Keycloak session identifier. */
    @JsonProperty("session_state")
    private String sessionState;

    /** OAuth2 scopes granted to this token. */
    private String scope;
}
