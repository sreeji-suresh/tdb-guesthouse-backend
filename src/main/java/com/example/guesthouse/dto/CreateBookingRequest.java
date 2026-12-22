package com.example.guesthouse.dto;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
public record CreateBookingRequest(@NotNull @Positive Long roomTypeId, @NotNull @FutureOrPresent LocalDate night,
        @NotBlank @Size(max=120) String devoteeName,
        @NotBlank @Pattern(regexp="^[+]?[0-9]{7,15}$", message="Phone number must contain 7 to 15 digits and may start with +") String phoneNumber,
        @Min(1) int numberOfRooms) {}
