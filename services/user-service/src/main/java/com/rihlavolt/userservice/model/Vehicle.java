package com.rihlavolt.userservice.model;

import com.rihlavolt.userservice.enums.VehicleType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "vehicles")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String driverId; // Reference to the driver (User ID)

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VehicleType vehicleType;

    @Column(nullable = false)
    private String brand; 
    @Column(nullable = false)
    private String model; 

    @Column(nullable = false)
    private String color;

    @Column(nullable = false, unique = true)
    private String licensePlate; 

    @Column(nullable = false)
    private Integer year; 

    @Column(nullable = false)
    @Builder.Default
    private Integer seatingCapacity = 4; 

    @Column(nullable = true)
    private String insuranceNumber; 

    @Column(nullable = true)
    private LocalDateTime insuranceExpiryDate; 
    @Column(nullable = true)
    private String registrationNumber; 

    @Column(nullable = false)
    @Builder.Default
    private boolean verified = false; 

    @Column(nullable = false)
    @Builder.Default
    private boolean active = true; 

    @Column(nullable = true)
    private String imageUrl; 

    @Column(nullable = true, length = 1000)
    private String description; 

    @Column(nullable = false)
    @Builder.Default
    private Double rating = 0.0; 

    @Column(nullable = false)
    @Builder.Default
    private Integer totalRides = 0; 

    @Column(nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
