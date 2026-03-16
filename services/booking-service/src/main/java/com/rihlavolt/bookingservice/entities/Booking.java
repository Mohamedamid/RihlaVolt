package com.rihlavolt.bookingservice.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "bookings")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long rideId;
    private Long passengerId;

    @Enumerated(EnumType.STRING)
    private BookingStatus status;
}