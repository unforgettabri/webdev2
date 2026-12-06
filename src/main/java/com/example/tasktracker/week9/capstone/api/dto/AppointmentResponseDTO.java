package com.example.tasktracker.week9.capstone.api.dto;

import java.time.LocalDate;

public record AppointmentResponseDTO(
    Long id, LocalDate appointmentDate, String reasonForVisit,
    Long petId, String petName, Long veterinarianId, String veterinarianName
) {}
