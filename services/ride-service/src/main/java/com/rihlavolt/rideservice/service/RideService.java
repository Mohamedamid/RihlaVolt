package com.rihlavolt.rideservice.service;

import com.rihlavolt.rideservice.dto.BookingCreatedEvent;
import com.rihlavolt.rideservice.dto.RideCompletedEvent;
import com.rihlavolt.rideservice.model.Ride;
import com.rihlavolt.rideservice.repository.RideRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class RideService {

    private final RideRepository rideRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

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
    public void completeRide(Long rideId) {
        Ride ride = getRideById(rideId);
        log.info("Completing ride {} for driver {}", rideId, ride.getDriverId());

        RideCompletedEvent event = new RideCompletedEvent(rideId, ride.getDriverId());
        kafkaTemplate.send("ride-completed-event", event);
    }

    @KafkaListener(topics = "booking-created-event", groupId = "ride-service-group")
    @Transactional
    public void handleBookingCreatedEvent(BookingCreatedEvent event) {
        log.info("Received booking-created-event for ride ID: {}", event.getRideId());

        Ride ride = getRideById(event.getRideId());
        if (ride.getAvailableSeats() >= event.getRequestedSeats()) {
            ride.setAvailableSeats(ride.getAvailableSeats() - event.getRequestedSeats());
            rideRepository.save(ride);
            log.info("Successfully reduced available seats for ride {}. Remaining seats: {}", ride.getId(),
                    ride.getAvailableSeats());
        } else {
            log.error("Insufficient seats for ride {} when handling booking event {}", ride.getId(),
                    event.getBookingId());
            // In a real scenario, publish a booking-failed-event to compensate
        }
    }
}
