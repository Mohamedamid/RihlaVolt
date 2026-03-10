package com.rihlavolt.userservice.repository;

import com.rihlavolt.userservice.model.Vehicle;
import com.rihlavolt.userservice.enums.VehicleType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, String> {

    Optional<Vehicle> findByLicensePlate(String licensePlate);

    List<Vehicle> findByDriverId(String driverId);

    List<Vehicle> findByVehicleType(VehicleType vehicleType);

    List<Vehicle> findByActive(boolean active);

    List<Vehicle> findByVerified(boolean verified);

    List<Vehicle> findByDriverIdAndActive(String driverId, boolean active);

    boolean existsByLicensePlate(String licensePlate);

    boolean existsByDriverId(String driverId);
}
