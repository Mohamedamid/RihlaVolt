package com.rihlavolt.userservice.dto;

import com.rihlavolt.userservice.enums.UserRole;
import com.rihlavolt.userservice.enums.ReliabilityScore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDTO {

    private String id;
    private String username;
    private String email;

    @JsonProperty("firstName")
    private String firstName;

    @JsonProperty("lastName")
    private String lastName;

    private UserRole role;
    private ReliabilityScore reliabilityScore;
    private String keycloakId;
    private boolean active;

    @JsonProperty("emailVerified")
    private boolean emailVerified;

    @JsonProperty("createdAt")
    private LocalDateTime createdAt;

    @JsonProperty("updatedAt")
    private LocalDateTime updatedAt;
}

