package com.rihlavolt.userservice.service.impl;

import com.rihlavolt.userservice.dto.CreateVehicleRequest;
import com.rihlavolt.userservice.dto.UpdateVehicleRequest;
import com.rihlavolt.userservice.dto.VehicleDTO;
import com.rihlavolt.userservice.enums.VehicleType;
import com.rihlavolt.userservice.exception.ResourceAlreadyExistsException;
import com.rihlavolt.userservice.exception.ResourceNotFoundException;
import com.rihlavolt.userservice.model.Vehicle;
import com.rihlavolt.userservice.repository.VehicleRepository;
import com.rihlavolt.userservice.service.VehicleService;
import com.rihlavolt.userservice.util.VehicleMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class VehicleServiceImpl implements VehicleService {

    private final VehicleRepository vehicleRepository;

    @Override
    @Transactional
    public VehicleDTO createVehicle(CreateVehicleRequest request) {
        log.info("Creating vehicle with license plate: {}", request.getLicensePlate());

        if (vehicleRepository.existsByLicensePlate(request.getLicensePlate())) {
            throw new ResourceAlreadyExistsException("Vehicle with license plate " + request.getLicensePlate() + " already exists");
        }

        Vehicle vehicle = Vehicle.builder()
                .driverId(request.getDriverId())
                .vehicleType(request.getVehicleType())
                .brand(request.getBrand())
                .model(request.getModel())
                .color(request.getColor())
                .licensePlate(request.getLicensePlate())
                .year(request.getYear())
                .seatingCapacity(request.getSeatingCapacity())
                .insuranceNumber(request.getInsuranceNumber())
                .insuranceExpiryDate(request.getInsuranceExpiryDate())
                .registrationNumber(request.getRegistrationNumber())
                .imageUrl(request.getImageUrl())
                .description(request.getDescription())
                .build();

        Vehicle savedVehicle = vehicleRepository.save(vehicle);
        log.info("Vehicle created successfully with ID: {}", savedVehicle.getId());

        return VehicleMapper.toDTO(savedVehicle);
    }

    @Override
    public VehicleDTO getVehicleById(String id) {
        log.info("Fetching vehicle by ID: {}", id);
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with ID: " + id));
        return VehicleMapper.toDTO(vehicle);
    }

    @Override
    public VehicleDTO getVehicleByLicensePlate(String licensePlate) {
        log.info("Fetching vehicle by license plate: {}", licensePlate);
        Vehicle vehicle = vehicleRepository.findByLicensePlate(licensePlate)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with license plate: " + licensePlate));
        return VehicleMapper.toDTO(vehicle);
    }

    @Override
    public List<VehicleDTO> getAllVehicles() {
        log.info("Fetching all vehicles");
        return vehicleRepository.findAll().stream()
                .map(VehicleMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<VehicleDTO> getVehiclesByDriverId(String driverId) {
        log.info("Fetching vehicles for driver ID: {}", driverId);
        return vehicleRepository.findByDriverId(driverId).stream()
                .map(VehicleMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<VehicleDTO> getVehiclesByType(VehicleType vehicleType) {
        log.info("Fetching vehicles by type: {}", vehicleType);
        return vehicleRepository.findByVehicleType(vehicleType).stream()
                .map(VehicleMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<VehicleDTO> getActiveVehicles() {
        log.info("Fetching all active vehicles");
        return vehicleRepository.findByActive(true).stream()
                .map(VehicleMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<VehicleDTO> getVerifiedVehicles() {
        log.info("Fetching all verified vehicles");
        return vehicleRepository.findByVerified(true).stream()
                .map(VehicleMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public VehicleDTO updateVehicle(String id, UpdateVehicleRequest request) {
        log.info("Updating vehicle with ID: {}", id);

        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with ID: " + id));

        // Check if license plate is being changed and if it already exists
        if (request.getLicensePlate() != null && 
            !request.getLicensePlate().equals(vehicle.getLicensePlate()) &&
            vehicleRepository.existsByLicensePlate(request.getLicensePlate())) {
            throw new ResourceAlreadyExistsException("Vehicle with license plate " + request.getLicensePlate() + " already exists");
        }

        // Update fields only if they are not null
        if (request.getVehicleType() != null) {
            vehicle.setVehicleType(request.getVehicleType());
        }
        if (request.getBrand() != null) {
            vehicle.setBrand(request.getBrand());
        }
        if (request.getModel() != null) {
            vehicle.setModel(request.getModel());
        }
        if (request.getColor() != null) {
            vehicle.setColor(request.getColor());
        }
        if (request.getLicensePlate() != null) {
            vehicle.setLicensePlate(request.getLicensePlate());
        }
        if (request.getYear() != null) {
            vehicle.setYear(request.getYear());
        }
        if (request.getSeatingCapacity() != null) {
            vehicle.setSeatingCapacity(request.getSeatingCapacity());
        }
        if (request.getInsuranceNumber() != null) {
            vehicle.setInsuranceNumber(request.getInsuranceNumber());
        }
        if (request.getInsuranceExpiryDate() != null) {
            vehicle.setInsuranceExpiryDate(request.getInsuranceExpiryDate());
        }
        if (request.getRegistrationNumber() != null) {
            vehicle.setRegistrationNumber(request.getRegistrationNumber());
        }
        if (request.getImageUrl() != null) {
            vehicle.setImageUrl(request.getImageUrl());
        }
        if (request.getDescription() != null) {
            vehicle.setDescription(request.getDescription());
        }

        Vehicle updatedVehicle = vehicleRepository.save(vehicle);
        log.info("Vehicle updated successfully with ID: {}", updatedVehicle.getId());

        return VehicleMapper.toDTO(updatedVehicle);
    }

    @Override
    @Transactional
    public void deleteVehicle(String id) {
        log.info("Deleting vehicle with ID: {}", id);

        if (!vehicleRepository.existsById(id)) {
            throw new ResourceNotFoundException("Vehicle not found with ID: " + id);
        }

        vehicleRepository.deleteById(id);
        log.info("Vehicle deleted successfully with ID: {}", id);
    }

    @Override
    @Transactional
    public VehicleDTO activateVehicle(String id) {
        log.info("Activating vehicle with ID: {}", id);

        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with ID: " + id));

        vehicle.setActive(true);
        Vehicle updatedVehicle = vehicleRepository.save(vehicle);

        log.info("Vehicle activated successfully with ID: {}", id);
        return VehicleMapper.toDTO(updatedVehicle);
    }

    @Override
    @Transactional
    public VehicleDTO deactivateVehicle(String id) {
        log.info("Deactivating vehicle with ID: {}", id);

        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with ID: " + id));

        vehicle.setActive(false);
        Vehicle updatedVehicle = vehicleRepository.save(vehicle);

        log.info("Vehicle deactivated successfully with ID: {}", id);
        return VehicleMapper.toDTO(updatedVehicle);
    }

    @Override
    @Transactional
    public VehicleDTO verifyVehicle(String id) {
        log.info("Verifying vehicle with ID: {}", id);

        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with ID: " + id));

        vehicle.setVerified(true);
        Vehicle updatedVehicle = vehicleRepository.save(vehicle);

        log.info("Vehicle verified successfully with ID: {}", id);
        return VehicleMapper.toDTO(updatedVehicle);
    }

    @Override
    @Transactional
    public VehicleDTO unverifyVehicle(String id) {
        log.info("Unverifying vehicle with ID: {}", id);

        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with ID: " + id));

        vehicle.setVerified(false);
        Vehicle updatedVehicle = vehicleRepository.save(vehicle);

        log.info("Vehicle unverified successfully with ID: {}", id);
        return VehicleMapper.toDTO(updatedVehicle);
    }

    @Override
    @Transactional
    public VehicleDTO updateRating(String id, Double rating) {
        log.info("Updating rating for vehicle with ID: {}", id);

        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with ID: " + id));

        vehicle.setRating(rating);
        Vehicle updatedVehicle = vehicleRepository.save(vehicle);

        log.info("Vehicle rating updated successfully with ID: {}", id);
        return VehicleMapper.toDTO(updatedVehicle);
    }

    @Override
    @Transactional
    public VehicleDTO incrementTotalRides(String id) {
        log.info("Incrementing total rides for vehicle with ID: {}", id);

        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with ID: " + id));

        vehicle.setTotalRides(vehicle.getTotalRides() + 1);
        Vehicle updatedVehicle = vehicleRepository.save(vehicle);

        log.info("Vehicle total rides incremented successfully with ID: {}", id);
        return VehicleMapper.toDTO(updatedVehicle);
    }

    @Override
    public boolean existsByLicensePlate(String licensePlate) {
        return vehicleRepository.existsByLicensePlate(licensePlate);
    }

    @Override
    public boolean driverHasVehicle(String driverId) {
        return vehicleRepository.existsByDriverId(driverId);
    }
}
