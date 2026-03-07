package com.rihlavolt.userservice.controller;

import com.rihlavolt.userservice.dto.CreateVehicleRequest;
import com.rihlavolt.userservice.dto.UpdateVehicleRequest;
import com.rihlavolt.userservice.dto.VehicleDTO;
import com.rihlavolt.userservice.enums.VehicleType;
import com.rihlavolt.userservice.service.VehicleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
@RequiredArgsConstructor
@Slf4j
public class VehicleController {

    private final VehicleService vehicleService;

    @PostMapping
    public ResponseEntity<VehicleDTO> createVehicle(@Valid @RequestBody CreateVehicleRequest request) {
        log.info("REST request to create vehicle for driver: {}", request.getDriverId());
        VehicleDTO vehicleDTO = vehicleService.createVehicle(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(vehicleDTO);
    }

    @GetMapping("/{id}")
    public ResponseEntity<VehicleDTO> getVehicleById(@PathVariable String id) {
        log.info("REST request to get vehicle by ID: {}", id);
        VehicleDTO vehicleDTO = vehicleService.getVehicleById(id);
        return ResponseEntity.ok(vehicleDTO);
    }

    @GetMapping("/license-plate/{licensePlate}")
    public ResponseEntity<VehicleDTO> getVehicleByLicensePlate(@PathVariable String licensePlate) {
        log.info("REST request to get vehicle by license plate: {}", licensePlate);
        VehicleDTO vehicleDTO = vehicleService.getVehicleByLicensePlate(licensePlate);
        return ResponseEntity.ok(vehicleDTO);
    }

    @GetMapping
    public ResponseEntity<List<VehicleDTO>> getAllVehicles() {
        log.info("REST request to get all vehicles");
        List<VehicleDTO> vehicles = vehicleService.getAllVehicles();
        return ResponseEntity.ok(vehicles);
    }

    @GetMapping("/driver/{driverId}")
    public ResponseEntity<List<VehicleDTO>> getVehiclesByDriverId(@PathVariable String driverId) {
        log.info("REST request to get vehicles for driver: {}", driverId);
        List<VehicleDTO> vehicles = vehicleService.getVehiclesByDriverId(driverId);
        return ResponseEntity.ok(vehicles);
    }

    @GetMapping("/type/{vehicleType}")
    public ResponseEntity<List<VehicleDTO>> getVehiclesByType(@PathVariable VehicleType vehicleType) {
        log.info("REST request to get vehicles by type: {}", vehicleType);
        List<VehicleDTO> vehicles = vehicleService.getVehiclesByType(vehicleType);
        return ResponseEntity.ok(vehicles);
    }

    @GetMapping("/active")
    public ResponseEntity<List<VehicleDTO>> getActiveVehicles() {
        log.info("REST request to get all active vehicles");
        List<VehicleDTO> vehicles = vehicleService.getActiveVehicles();
        return ResponseEntity.ok(vehicles);
    }

    @GetMapping("/verified")
    public ResponseEntity<List<VehicleDTO>> getVerifiedVehicles() {
        log.info("REST request to get all verified vehicles");
        List<VehicleDTO> vehicles = vehicleService.getVerifiedVehicles();
        return ResponseEntity.ok(vehicles);
    }

    @PutMapping("/{id}")
    public ResponseEntity<VehicleDTO> updateVehicle(
            @PathVariable String id,
            @Valid @RequestBody UpdateVehicleRequest request) {
        log.info("REST request to update vehicle with ID: {}", id);
        VehicleDTO vehicleDTO = vehicleService.updateVehicle(id, request);
        return ResponseEntity.ok(vehicleDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVehicle(@PathVariable String id) {
        log.info("REST request to delete vehicle with ID: {}", id);
        vehicleService.deleteVehicle(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<VehicleDTO> activateVehicle(@PathVariable String id) {
        log.info("REST request to activate vehicle with ID: {}", id);
        VehicleDTO vehicleDTO = vehicleService.activateVehicle(id);
        return ResponseEntity.ok(vehicleDTO);
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<VehicleDTO> deactivateVehicle(@PathVariable String id) {
        log.info("REST request to deactivate vehicle with ID: {}", id);
        VehicleDTO vehicleDTO = vehicleService.deactivateVehicle(id);
        return ResponseEntity.ok(vehicleDTO);
    }

    @PatchMapping("/{id}/verify")
    public ResponseEntity<VehicleDTO> verifyVehicle(@PathVariable String id) {
        log.info("REST request to verify vehicle with ID: {}", id);
        VehicleDTO vehicleDTO = vehicleService.verifyVehicle(id);
        return ResponseEntity.ok(vehicleDTO);
    }

    @PatchMapping("/{id}/unverify")
    public ResponseEntity<VehicleDTO> unverifyVehicle(@PathVariable String id) {
        log.info("REST request to unverify vehicle with ID: {}", id);
        VehicleDTO vehicleDTO = vehicleService.unverifyVehicle(id);
        return ResponseEntity.ok(vehicleDTO);
    }

    @PatchMapping("/{id}/rating")
    public ResponseEntity<VehicleDTO> updateRating(
            @PathVariable String id,
            @RequestParam Double rating) {
        log.info("REST request to update rating for vehicle with ID: {}", id);
        VehicleDTO vehicleDTO = vehicleService.updateRating(id, rating);
        return ResponseEntity.ok(vehicleDTO);
    }

    @PatchMapping("/{id}/increment-rides")
    public ResponseEntity<VehicleDTO> incrementTotalRides(@PathVariable String id) {
        log.info("REST request to increment total rides for vehicle with ID: {}", id);
        VehicleDTO vehicleDTO = vehicleService.incrementTotalRides(id);
        return ResponseEntity.ok(vehicleDTO);
    }

    @GetMapping("/exists/license-plate/{licensePlate}")
    public ResponseEntity<Boolean> existsByLicensePlate(@PathVariable String licensePlate) {
        log.info("REST request to check if vehicle exists with license plate: {}", licensePlate);
        boolean exists = vehicleService.existsByLicensePlate(licensePlate);
        return ResponseEntity.ok(exists);
    }

    @GetMapping("/driver/{driverId}/has-vehicle")
    public ResponseEntity<Boolean> driverHasVehicle(@PathVariable String driverId) {
        log.info("REST request to check if driver has vehicle: {}", driverId);
        boolean hasVehicle = vehicleService.driverHasVehicle(driverId);
        return ResponseEntity.ok(hasVehicle);
    }
}
