package com.rihlavolt.rideservice.service;

import com.rihlavolt.rideservice.dto.BookingCreatedEvent;
import com.rihlavolt.rideservice.model.Ride;
import com.rihlavolt.rideservice.repository.RideRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RideServiceTest {

    @Mock
    private RideRepository rideRepository;

    @Mock
    private KafkaTemplate<String, Object> kafkaTemplate;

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
    void testHandleBookingCreatedEvent_success() {
        when(rideRepository.findById(1L)).thenReturn(Optional.of(testRide));
        BookingCreatedEvent event = new BookingCreatedEvent(100L, 1L, 2);

        rideService.handleBookingCreatedEvent(event);

        assertEquals(1, testRide.getAvailableSeats());
        verify(rideRepository, times(1)).save(testRide);
    }

    @Test
    void testCompleteRide() {
        when(rideRepository.findById(1L)).thenReturn(Optional.of(testRide));

        rideService.completeRide(1L);

        verify(kafkaTemplate, times(1)).send(eq("ride-completed-event"), any());
    }
}
