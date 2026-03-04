package com.rihlavolt.rideservice.repository;

import com.rihlavolt.rideservice.model.Ride;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface RideRepository extends JpaRepository<Ride, Long> {

    List<Ride> findByDepartureCityAndArrivalCityAndDepartureTimeAfterAndAvailableSeatsGreaterThan(
            String departureCity,
            String arrivalCity,
            LocalDateTime time,
            Integer seats);

    List<Ride> findByDepartureCityIgnoreCaseOrArrivalCityIgnoreCase(String depCity, String arrCity);
}
