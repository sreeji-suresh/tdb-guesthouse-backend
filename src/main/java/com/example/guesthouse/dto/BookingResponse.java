package com.example.guesthouse.dto;
import java.time.LocalDate;
import java.time.LocalDateTime;
public record BookingResponse(Long bookingId, Long roomTypeId, String roomType, LocalDate night, String devoteeName, String phoneNumber, int numberOfRooms, int remainingRooms, LocalDateTime bookedAt) {}
