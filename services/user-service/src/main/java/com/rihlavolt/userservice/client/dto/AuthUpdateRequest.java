package com.rihlavolt.userservice.client.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthUpdateRequest {
    private String email;
    private String firstName;
    private String lastName;
    private String role;
}
