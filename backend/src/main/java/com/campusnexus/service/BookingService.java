package com.campusnexus.service;

import com.campusnexus.dto.BookingCreateRequest;
import com.campusnexus.entity.*;
import com.campusnexus.exception.ApiException;
import com.campusnexus.repository.AppUserRepository;
import com.campusnexus.repository.BookingRepository;
import com.campusnexus.repository.ResourceRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class BookingService {
    private final BookingRepository bookingRepository;
    private final ResourceRepository resourceRepository;
    private final AppUserRepository userRepository;
    private final NotificationService notificationService;

    public BookingService(BookingRepository bookingRepository, ResourceRepository resourceRepository, AppUserRepository userRepository, NotificationService notificationService) {
        this.bookingRepository = bookingRepository;
        this.resourceRepository = resourceRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    public Booking create(String username, BookingCreateRequest req) {
        if (!req.getStartTime().isBefore(req.getEndTime())) throw new ApiException("startTime must be before endTime");
        var user = userRepository.findByUsername(username).orElseThrow(() -> new ApiException("User not found"));
        var resource = resourceRepository.findById(req.getResourceId()).orElseThrow(() -> new ApiException("Resource not found"));
        ensureNoConflict(resource.getId(), req.getDate(), req.getStartTime(), req.getEndTime());
        Booking b = new Booking();
        b.setRequester(user);
        b.setResource(resource);
        b.setDate(req.getDate());
        b.setStartTime(req.getStartTime());
        b.setEndTime(req.getEndTime());
        b.setPurpose(req.getPurpose());
        b.setExpectedAttendees(req.getExpectedAttendees());
        b.setStatus(BookingStatus.PENDING);
        return bookingRepository.save(b);
    }

    public List<Booking> myBookings(String username) {
        return bookingRepository.findAll().stream().filter(b -> b.getRequester().getUsername().equals(username)).toList();
    }

    public Booking cancel(Long id, String username) {
        Booking b = bookingRepository.findById(id).orElseThrow(() -> new ApiException("Booking not found"));
        if (!b.getRequester().getUsername().equals(username)) throw new ApiException("Forbidden booking access");
        if (b.getStatus() != BookingStatus.APPROVED) throw new ApiException("Only APPROVED bookings can be cancelled");
        b.setStatus(BookingStatus.CANCELLED);
        notificationService.send(username, "Booking #" + b.getId() + " cancelled");
        return bookingRepository.save(b);
    }

    public Booking approve(Long id, String adminUsername) {
        Booking b = bookingRepository.findById(id).orElseThrow(() -> new ApiException("Booking not found"));
        if (b.getStatus() != BookingStatus.PENDING) throw new ApiException("Only PENDING can be approved");
        ensureNoConflictExcluding(b.getId(), b.getResource().getId(), b.getDate(), b.getStartTime(), b.getEndTime());
        b.setStatus(BookingStatus.APPROVED);
        b.setQrToken(UUID.randomUUID().toString());
        notificationService.send(b.getRequester().getUsername(), "Booking #" + b.getId() + " approved");
        return bookingRepository.save(b);
    }

    public Booking reject(Long id, String reason) {
        Booking b = bookingRepository.findById(id).orElseThrow(() -> new ApiException("Booking not found"));
        if (b.getStatus() != BookingStatus.PENDING) throw new ApiException("Only PENDING can be rejected");
        b.setStatus(BookingStatus.REJECTED);
        b.setRejectionReason(reason);
        notificationService.send(b.getRequester().getUsername(), "Booking #" + b.getId() + " rejected: " + reason);
        return bookingRepository.save(b);
    }

    public Booking verifyQr(String token, String adminUsername) {
        Booking b = bookingRepository.findByQrToken(token).orElseThrow(() -> new ApiException("Booking not found for token"));
        if (b.getStatus() != BookingStatus.APPROVED) throw new ApiException("Booking not approved");
        if (b.getCheckedInAt() != null) throw new ApiException("Already checked in");
        if (!b.getDate().equals(LocalDate.now())) throw new ApiException("Check-in only allowed on booking date");
        b.setCheckedInAt(LocalDateTime.now());
        b.setCheckedInBy(adminUsername);
        notificationService.send(b.getRequester().getUsername(), "Booking #" + b.getId() + " checked in");
        return bookingRepository.save(b);
    }

    public List<Booking> all() { return bookingRepository.findAll(); }

    private void ensureNoConflict(Long resourceId, LocalDate date, java.time.LocalTime start, java.time.LocalTime end) {
        ensureNoConflictExcluding(null, resourceId, date, start, end);
    }

    private void ensureNoConflictExcluding(Long bookingId, Long resourceId, LocalDate date, java.time.LocalTime start, java.time.LocalTime end) {
        boolean conflict = bookingRepository.findOverlaps(resourceId, date, start, end, List.of(BookingStatus.PENDING, BookingStatus.APPROVED))
                .stream().anyMatch(b -> !b.getId().equals(bookingId));
        if (conflict) throw new ApiException("Booking conflict detected for this resource/time");
    }
}
