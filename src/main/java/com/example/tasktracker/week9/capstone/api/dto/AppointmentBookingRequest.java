package com.example.tasktracker.week9.capstone.api.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record AppointmentBookingRequest(
    @NotNull(message = "Pet is required")
    @Positive(message = "Pet ID must be positive")
    Long petId,
    @NotNull(message = "Veterinarian is required")
    @Positive(message = "Veterinarian ID must be positive")
    Long veterinarianId,
    @NotNull(message = "Appointment date is required")
    @FutureOrPresent(message = "Appointment date cannot be in the past")
    LocalDate appointmentDate,
    @Size(max = 255, message = "Reason must not exceed 255 characters")
    String reasonForVisit
) {}
