package com.rihlavolt.rideservice.controller;

import com.rihlavolt.rideservice.model.Ride;
import com.rihlavolt.rideservice.service.RideService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/rides")
@RequiredArgsConstructor
public class RideController {

    private final RideService rideService;

    @PostMapping
    public ResponseEntity<Ride> createRide(@RequestBody Ride ride) {
        // Extract driver ID from JWT token
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof Jwt jwt) {
            String driverId = jwt.getSubject(); // User ID from Keycloak
            ride.setDriverId(driverId);
        }

        Ride createdRide = rideService.createRide(ride);
        return new ResponseEntity<>(createdRide, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Ride>> searchRides(
            @RequestParam(required = false) String departureCity,
            @RequestParam(required = false) String arrivalCity) {
        List<Ride> rides = rideService.searchRides(departureCity, arrivalCity);
        return ResponseEntity.ok(rides);
    }

    @GetMapping("/available")
    public ResponseEntity<List<Ride>> getAvailableRides(
            @RequestParam String departureCity,
            @RequestParam String arrivalCity,
            @RequestParam(required = false) LocalDateTime date,
            @RequestParam(defaultValue = "1") Integer seats) {
        if (date == null) {
            date = LocalDateTime.now();
        }
        List<Ride> rides = rideService.getAvailableRides(departureCity, arrivalCity, date, seats);
        return ResponseEntity.ok(rides);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Ride> getRideById(@PathVariable Long id) {
        Ride ride = rideService.getRideById(id);
        return ResponseEntity.ok(ride);
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<Ride> completeRide(@PathVariable Long id) {
        Ride ride = rideService.completeRide(id);
        return ResponseEntity.ok(ride);
    }

    @PutMapping("/{id}/seats")
    public ResponseEntity<Ride> reduceSeats(@PathVariable Long id,
                                            @RequestParam int requestedSeats) {
        Ride ride = rideService.reduceAvailableSeats(id, requestedSeats);
        return ResponseEntity.ok(ride);
    }
}
