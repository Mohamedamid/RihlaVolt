package com.rihlavolt.userservice.dto;

import com.rihlavolt.userservice.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateUserRequest {

    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private String password;
    private UserRole role;
}

