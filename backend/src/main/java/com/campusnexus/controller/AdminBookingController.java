package com.campusnexus.controller;

import com.campusnexus.dto.BookingActionRequest;
import com.campusnexus.dto.QrVerifyRequest;
import com.campusnexus.entity.Booking;
import com.campusnexus.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/bookings")
@CrossOrigin
public class AdminBookingController {
    private final BookingService bookingService;

    public AdminBookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping
    public List<Booking> all() {
        return bookingService.all();
    }

    @PatchMapping("/{id}/approve")
    public Booking approve(@PathVariable Long id, Authentication auth) {
        return bookingService.approve(id, auth.getName());
    }

    @PatchMapping("/{id}/reject")
    public Booking reject(@PathVariable Long id, @Valid @RequestBody BookingActionRequest request) {
        return bookingService.reject(id, request.getReason());
    }

    @PostMapping("/verify")
    public Booking verify(@Valid @RequestBody QrVerifyRequest request, Authentication auth) {
        return bookingService.verifyQr(request.getToken(), auth.getName());
    }
}
