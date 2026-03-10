package com.rihlavolt.rideservice.service;

import com.rihlavolt.rideservice.model.Ride;
import com.rihlavolt.rideservice.repository.RideRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class RideService {

    private final RideRepository rideRepository;

    @Transactional
    public Ride createRide(Ride ride) {
        log.info("Creating new ride from {} to {}", ride.getDepartureCity(), ride.getArrivalCity());
        return rideRepository.save(ride);
    }

    public List<Ride> searchRides(String departureCity, String arrivalCity) {
        log.info("Searching rides from {} to {}", departureCity, arrivalCity);
        return rideRepository.findByDepartureCityIgnoreCaseOrArrivalCityIgnoreCase(departureCity, arrivalCity);
    }

    public List<Ride> getAvailableRides(String departureCity, String arrivalCity, LocalDateTime date, Integer seats) {
        log.info("Searching available rides from {} to {} with at least {} seats", departureCity, arrivalCity, seats);
        return rideRepository.findByDepartureCityAndArrivalCityAndDepartureTimeAfterAndAvailableSeatsGreaterThan(
                departureCity, arrivalCity, date, seats - 1);
    }

    public Ride getRideById(Long id) {
        return rideRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ride not found with id: " + id));
    }

    @Transactional
    public Ride completeRide(Long rideId) {
        Ride ride = getRideById(rideId);
        log.info("Completing ride {} for driver {}", rideId, ride.getDriverId());
        // Mark ride as completed (can add a status field later)
        return ride;
    }

    @Transactional
    public Ride reduceAvailableSeats(Long rideId, int requestedSeats) {
        Ride ride = getRideById(rideId);
        if (ride.getAvailableSeats() >= requestedSeats) {
            ride.setAvailableSeats(ride.getAvailableSeats() - requestedSeats);
            rideRepository.save(ride);
            log.info("Reduced available seats for ride {}. Remaining seats: {}", ride.getId(), ride.getAvailableSeats());
            return ride;
        }
        throw new RuntimeException("Insufficient seats for ride " + rideId);
    }
}
