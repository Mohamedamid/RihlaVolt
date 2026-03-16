package com.rihlavolt.userservice.service;

import com.rihlavolt.userservice.dto.CreateVehicleRequest;
import com.rihlavolt.userservice.dto.UpdateVehicleRequest;
import com.rihlavolt.userservice.dto.VehicleDTO;
import com.rihlavolt.userservice.enums.VehicleType;

import java.util.List;

public interface VehicleService {

    VehicleDTO createVehicle(CreateVehicleRequest request);

    VehicleDTO getVehicleById(String id);

    VehicleDTO getVehicleByLicensePlate(String licensePlate);

    List<VehicleDTO> getAllVehicles();

    List<VehicleDTO> getVehiclesByDriverId(String driverId);

    List<VehicleDTO> getVehiclesByType(VehicleType vehicleType);

    List<VehicleDTO> getActiveVehicles();

    List<VehicleDTO> getVerifiedVehicles();

    VehicleDTO updateVehicle(String id, UpdateVehicleRequest request);

    void deleteVehicle(String id);

    VehicleDTO activateVehicle(String id);

    VehicleDTO deactivateVehicle(String id);

    VehicleDTO verifyVehicle(String id);

    VehicleDTO unverifyVehicle(String id);

    VehicleDTO updateRating(String id, Double rating);

    VehicleDTO incrementTotalRides(String id);

    boolean existsByLicensePlate(String licensePlate);

    boolean driverHasVehicle(String driverId);
}
