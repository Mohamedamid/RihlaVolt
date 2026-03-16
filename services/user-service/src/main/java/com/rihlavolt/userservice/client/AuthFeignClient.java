package com.rihlavolt.userservice.client;

import com.rihlavolt.userservice.client.dto.AuthRegisterRequest;
import com.rihlavolt.userservice.client.dto.AuthRegisterResponse;
import com.rihlavolt.userservice.client.dto.AuthUpdateRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
        name = "auth-service",
        url = "${auth.service.base-url:http://auth-service:8081}",
        path = "/api/auth"
)
public interface AuthFeignClient {

    @PostMapping("/register")
    AuthRegisterResponse register(@RequestBody AuthRegisterRequest request);

    @PutMapping("/users/{keycloakId}")
    void updateUser(@PathVariable("keycloakId") String keycloakId, @RequestBody AuthUpdateRequest request);

    @DeleteMapping("/users/{keycloakId}")
    void deleteUser(@PathVariable("keycloakId") String keycloakId);
}
