package com.rihlavolt.userservice.util;

import com.rihlavolt.userservice.dto.VehicleDTO;
import com.rihlavolt.userservice.model.Vehicle;

public class VehicleMapper {

    public static VehicleDTO toDTO(Vehicle vehicle) {
        if (vehicle == null) {
            return null;
        }

        return VehicleDTO.builder()
                .id(vehicle.getId())
                .driverId(vehicle.getDriverId())
                .vehicleType(vehicle.getVehicleType())
                .brand(vehicle.getBrand())
                .model(vehicle.getModel())
                .color(vehicle.getColor())
                .licensePlate(vehicle.getLicensePlate())
                .year(vehicle.getYear())
                .seatingCapacity(vehicle.getSeatingCapacity())
                .insuranceNumber(vehicle.getInsuranceNumber())
                .insuranceExpiryDate(vehicle.getInsuranceExpiryDate())
                .registrationNumber(vehicle.getRegistrationNumber())
                .verified(vehicle.isVerified())
                .active(vehicle.isActive())
                .imageUrl(vehicle.getImageUrl())
                .description(vehicle.getDescription())
                .rating(vehicle.getRating())
                .totalRides(vehicle.getTotalRides())
                .createdAt(vehicle.getCreatedAt())
                .updatedAt(vehicle.getUpdatedAt())
                .build();
    }

    public static Vehicle toEntity(VehicleDTO dto) {
        if (dto == null) {
            return null;
        }

        return Vehicle.builder()
                .id(dto.getId())
                .driverId(dto.getDriverId())
                .vehicleType(dto.getVehicleType())
                .brand(dto.getBrand())
                .model(dto.getModel())
                .color(dto.getColor())
                .licensePlate(dto.getLicensePlate())
                .year(dto.getYear())
                .seatingCapacity(dto.getSeatingCapacity())
                .insuranceNumber(dto.getInsuranceNumber())
                .insuranceExpiryDate(dto.getInsuranceExpiryDate())
                .registrationNumber(dto.getRegistrationNumber())
                .verified(dto.isVerified())
                .active(dto.isActive())
                .imageUrl(dto.getImageUrl())
                .description(dto.getDescription())
                .rating(dto.getRating())
                .totalRides(dto.getTotalRides())
                .createdAt(dto.getCreatedAt())
                .updatedAt(dto.getUpdatedAt())
                .build();
    }
}
