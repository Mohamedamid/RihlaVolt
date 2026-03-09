package com.rihlavolt.userservice.dto;

import com.rihlavolt.userservice.enums.VehicleType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VehicleDTO {

    private String id;
    private String driverId;
    private VehicleType vehicleType;
    private String brand;
    private String model;
    private String color;
    private String licensePlate;
    private Integer year;
    private Integer seatingCapacity;
    private String insuranceNumber;
    private LocalDateTime insuranceExpiryDate;
    private String registrationNumber;
    private boolean verified;
    private boolean active;
    private String imageUrl;
    private String description;
    private Double rating;
    private Integer totalRides;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
