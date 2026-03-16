package com.rihlavolt.bookingservice.clients;

import lombok.Data;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "ride-service", url = "http://volt-ride-service:8082")
public interface RideClient {
    @GetMapping("/api/rides/{id}")
    RideDTO getRideById(@PathVariable("id") Long id);

    @Data
    class RideDTO {
        private Long id;
        private int availableSeats;
    }
}