package com.example.tasktracker.week9.capstone.api;

import com.example.tasktracker.week9.capstone.api.dto.*;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.List;

@RestController
@RequestMapping("/api")
public class AppointmentApiController {
    private final AppointmentApiService service;
    public AppointmentApiController(AppointmentApiService service) { this.service = service; }

    @PreAuthorize("hasAnyRole('READER','MANAGER')")
    @GetMapping("/appointments") public List<AppointmentResponseDTO> getAll() { return service.getAll(); }
    @PreAuthorize("hasAnyRole('READER','MANAGER')")
    @GetMapping("/veterinarians") public List<AppointmentApiService.VeterinarianOption> getVeterinarians() {
        return service.getVeterinarians();
    }
    @PreAuthorize("hasRole('MANAGER')")
    @PostMapping("/appointments")
    public ResponseEntity<AppointmentResponseDTO> book(@Valid @RequestBody AppointmentBookingRequest request) {
        return ResponseEntity.status(201).body(service.book(request));
    }
}
