package com.rihlavolt.userservice.dto;

import com.rihlavolt.userservice.enums.VehicleType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateVehicleRequest {

    private VehicleType vehicleType;
    private String brand;
    private String model;
    private String color;
    private String licensePlate;

    @Min(value = 1900, message = "Year must be greater than 1900")
    @Max(value = 2100, message = "Year must be less than 2100")
    private Integer year;

    @Min(value = 1, message = "Seating capacity must be at least 1")
    @Max(value = 50, message = "Seating capacity must be less than or equal to 50")
    private Integer seatingCapacity;

    private String insuranceNumber;
    private LocalDateTime insuranceExpiryDate;
    private String registrationNumber;
    private String imageUrl;
    private String description;
}
