package com.campusnexus.controller;

import com.campusnexus.dto.BookingCreateRequest;
import com.campusnexus.entity.Booking;
import com.campusnexus.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user/bookings")
@CrossOrigin
public class UserBookingController {
    private final BookingService bookingService;

    public UserBookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    public Booking create(@Valid @RequestBody BookingCreateRequest request, Authentication auth) {
        return bookingService.create(auth.getName(), request);
    }

    @GetMapping
    public List<Booking> myBookings(Authentication auth) {
        return bookingService.myBookings(auth.getName());
    }

    @PatchMapping("/{id}/cancel")
    public Booking cancel(@PathVariable Long id, Authentication auth) {
        return bookingService.cancel(id, auth.getName());
    }

    @GetMapping("/{id}/qr")
    public String qr(@PathVariable Long id, Authentication auth) {
        Booking b = bookingService.myBookings(auth.getName()).stream().filter(x -> x.getId().equals(id)).findFirst().orElseThrow();
        return b.getStatus().name().equals("APPROVED") ? b.getQrToken() : "QR not available";
    }
}
