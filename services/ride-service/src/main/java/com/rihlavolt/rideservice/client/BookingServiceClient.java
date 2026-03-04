package com.rihlavolt.rideservice.client;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Collections;
import java.util.List;

@FeignClient(name = "booking-service")
public interface BookingServiceClient {

    @GetMapping("/api/bookings/ride/{rideId}")
    @CircuitBreaker(name = "bookingService", fallbackMethod = "fallbackGetBookingsForRide")
    @Retry(name = "bookingService")
    List<Object> getBookingsForRide(@PathVariable("rideId") Long rideId);

    // Fallback method when booking-service is down
    default List<Object> fallbackGetBookingsForRide(Long rideId, Throwable throwable) {
        // Return an empty list or cached data to prevent cascading failures
        return Collections.emptyList();
    }
}
