package com.example.guesthouse.dto;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalTime;
public record CreateNightInventoryRequest(@NotNull @Positive Long roomTypeId, @NotNull @FutureOrPresent LocalDate night, @NotNull LocalTime checkInTime, @Positive int totalRooms) {}
