package com.rihlavolt.rideservice.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Ride {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String driverId; // Extracted from Keycloak token

    private String departureCity;
    private String arrivalCity;

    private LocalDateTime departureTime;

    private Integer availableSeats;

    // Autonomie restante (ev requirement)
    private Double remainingBatteryRange;

    private BigDecimal price;

}
