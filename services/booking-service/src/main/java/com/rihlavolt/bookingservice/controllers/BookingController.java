package com.rihlavolt.bookingservice.controllers;

import com.rihlavolt.bookingservice.entities.Booking;
import com.rihlavolt.bookingservice.entities.BookingStatus;
import com.rihlavolt.bookingservice.services.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {
    private final BookingService bookingService;

    @PostMapping
    public Booking create(@RequestBody Booking booking) {
        return bookingService.createBooking(booking);
    }

    @GetMapping("/passenger/{id}")
    public List<Booking> getByPassenger(@PathVariable Long id) {
        return bookingService.getByPassenger(id);
    }

    @PutMapping("/{id}/status")
    public Booking update(@PathVariable Long id, @RequestParam BookingStatus status) {
        return bookingService.updateStatus(id, status);
    }
}