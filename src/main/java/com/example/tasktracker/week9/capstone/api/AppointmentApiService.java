package com.example.tasktracker.week9.capstone.api;

import com.example.tasktracker.week9.capstone.*;
import com.example.tasktracker.week9.capstone.api.dto.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
@Transactional
public class AppointmentApiService {
    private final AppointmentRepository appointments;
    private final ClinicPetRepository pets;
    private final VeterinarianRepository veterinarians;

    public AppointmentApiService(AppointmentRepository appointments, ClinicPetRepository pets,
                                 VeterinarianRepository veterinarians) {
        this.appointments = appointments; this.pets = pets; this.veterinarians = veterinarians;
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponseDTO> getAll() {
        return appointments.findAll().stream().map(this::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public List<VeterinarianOption> getVeterinarians() {
        return veterinarians.findAll().stream()
            .map(v -> new VeterinarianOption(v.getId(), v.getFirstName(), v.getLastName(), v.getSpecialization(), v.getAppointmentCount()))
            .toList();
    }

    public AppointmentResponseDTO book(AppointmentBookingRequest request) {
        ClinicPet pet = pets.findById(request.petId()).orElseThrow(
            () -> new ResourceNotFoundException("Pet not found with ID: " + request.petId()));
        Veterinarian vet = veterinarians.findByIdForUpdate(request.veterinarianId()).orElseThrow(
            () -> new ResourceNotFoundException("Veterinarian not found with ID: " + request.veterinarianId()));

        Appointment appointment = new Appointment(request.appointmentDate(), clean(request.reasonForVisit()), vet);
        appointment.setPet(pet);

        // Flush the first write before updating the related veterinarian row.
        // Both writes remain inside this transaction; a failure in the second write rolls back the appointment.
        Appointment saved = appointments.saveAndFlush(appointment);
        vet.setAppointmentCount(vet.getAppointmentCount() + 1);
        veterinarians.saveAndFlush(vet);
        return toDTO(saved);
    }

    private AppointmentResponseDTO toDTO(Appointment a) {
        return new AppointmentResponseDTO(a.getId(), a.getAppointmentDate(), a.getReasonForVisit(),
            a.getPet().getId(), a.getPet().getName(), a.getVeterinarian().getId(),
            a.getVeterinarian().getFirstName() + " " + a.getVeterinarian().getLastName());
    }
    private String clean(String value) { return value == null || value.isBlank() ? null : value.trim(); }

    public record VeterinarianOption(Long id, String firstName, String lastName, String specialization, int appointmentCount) {}
}
