package com.rihlavolt.userservice.client;

import com.rihlavolt.userservice.client.dto.AuthRegisterRequest;
import com.rihlavolt.userservice.client.dto.AuthRegisterResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
        name = "auth-service",
        url = "${auth.service.base-url:http://auth-service:8081}",
        path = "/api/auth"
)
public interface AuthFeignClient {

    @PostMapping("/register")
    AuthRegisterResponse register(@RequestBody AuthRegisterRequest request);
}
