package com.example.guesthouse.controller;
import com.example.guesthouse.dto.BookingResponse;
import com.example.guesthouse.dto.CreateBookingRequest;
import com.example.guesthouse.service.GuesthouseService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/bookings")
public class BookingController {
    private final GuesthouseService service;
    public BookingController(GuesthouseService service) {
        this.service = service;
    }
    @PostMapping
    public ResponseEntity<BookingResponse> create(@Valid @RequestBody CreateBookingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createBooking(request));
    }
    @GetMapping("/{bookingId}")
    public BookingResponse get(@PathVariable Long bookingId) {
        return service.getBooking(bookingId); }
}
