package com.rihlavolt.rideservice.service;

import com.rihlavolt.rideservice.model.Ride;
import com.rihlavolt.rideservice.repository.RideRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RideServiceTest {

    @Mock
    private RideRepository rideRepository;

    @InjectMocks
    private RideService rideService;

    private Ride testRide;

    @BeforeEach
    void setUp() {
        testRide = Ride.builder()
                .id(1L)
                .driverId("driver-1")
                .departureCity("Paris")
                .arrivalCity("Lyon")
                .availableSeats(3)
                .departureTime(LocalDateTime.now().plusDays(1))
                .build();
    }

    @Test
    void testCreateRide() {
        when(rideRepository.save(any(Ride.class))).thenReturn(testRide);
        Ride result = rideService.createRide(testRide);
        assertEquals("Paris", result.getDepartureCity());
        verify(rideRepository, times(1)).save(testRide);
    }

    @Test
    void testReduceAvailableSeats_success() {
        when(rideRepository.findById(1L)).thenReturn(Optional.of(testRide));
        when(rideRepository.save(any(Ride.class))).thenReturn(testRide);

        Ride result = rideService.reduceAvailableSeats(1L, 2);

        assertEquals(1, result.getAvailableSeats());
        verify(rideRepository, times(1)).save(testRide);
    }

    @Test
    void testReduceAvailableSeats_insufficientSeats() {
        when(rideRepository.findById(1L)).thenReturn(Optional.of(testRide));

        assertThrows(RuntimeException.class, () -> rideService.reduceAvailableSeats(1L, 5));
    }

    @Test
    void testCompleteRide() {
        when(rideRepository.findById(1L)).thenReturn(Optional.of(testRide));

        Ride result = rideService.completeRide(1L);

        assertEquals("driver-1", result.getDriverId());
    }
}
