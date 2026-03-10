package com.rihlavolt.bookingservice.services;

import com.rihlavolt.bookingservice.clients.RideClient;
import com.rihlavolt.bookingservice.entities.*;
import com.rihlavolt.bookingservice.repositories.BookingRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;

@Service @Slf4j @RequiredArgsConstructor
public class BookingService {
    private final BookingRepository bookingRepository;
    private final RideClient rideClient;

    @CircuitBreaker(name = "rideService", fallbackMethod = "fallbackCreate")
    public Booking createBooking(Booking booking) {
        log.info("Checking availability for ride: {}", booking.getRideId());
        RideClient.RideDTO ride = rideClient.getRideById(booking.getRideId());

        if (ride != null && ride.getAvailableSeats() > 0) {
            booking.setStatus(BookingStatus.PENDING);
            return bookingRepository.save(booking);
        }
        throw new RuntimeException("No seats available");
    }

    public Booking fallbackCreate(Booking booking, Throwable t) {
        log.error("CRITICAL: Ride Service call failed. Reason: {}", t.getMessage());
        booking.setStatus(BookingStatus.CANCELED); // Hna k-iy-trigga le CANCELED dyalk
        return booking;
    }

    public List<Booking> getByPassenger(Long passengerId) {
        return bookingRepository.findByPassengerId(passengerId);
    }

    public Booking updateStatus(Long id, BookingStatus status) {
        Booking b = bookingRepository.findById(id).orElseThrow();
        b.setStatus(status);
        return bookingRepository.save(b);
    }
}