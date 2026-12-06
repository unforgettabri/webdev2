package com.example.tasktracker.week9.capstone.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record OwnerRequest(
    @NotBlank(message = "First name is required")
    @Size(max = 80, message = "First name must not exceed 80 characters")
    String firstName,
    @NotBlank(message = "Last name is required")
    @Size(max = 80, message = "Last name must not exceed 80 characters")
    String lastName,
    @Size(max = 30, message = "Phone number must not exceed 30 characters")
    String phoneNumber
) {}
