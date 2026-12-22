package com.example.guesthouse.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
public record CreateRoomTypeRequest(@NotBlank @Size(max=80) String name, @Size(max=300) String description) {}
