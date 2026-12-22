package com.example.guesthouse.dto;
import java.time.LocalDate;
import java.time.LocalTime;
public record AvailabilityResponse(Long roomTypeId, String roomType, LocalDate night, LocalTime checkInTime, int totalRooms, int bookedRooms, int remainingRooms) {}
