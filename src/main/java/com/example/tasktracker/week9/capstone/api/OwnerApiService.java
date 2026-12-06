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
public class OwnerApiService {
    private final OwnerRepository owners;
    private final ClinicPetRepository pets;
    private final AppointmentRepository appointments;
    private final VaccinationRecordRepository vaccinations;

    public OwnerApiService(OwnerRepository owners, ClinicPetRepository pets,
                           AppointmentRepository appointments, VaccinationRecordRepository vaccinations) {
        this.owners = owners; this.pets = pets; this.appointments = appointments; this.vaccinations = vaccinations;
    }

    @Transactional(readOnly = true)
    public List<OwnerResponseDTO> getAll() {
        return owners.findAll().stream().map(this::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public OwnerResponseDTO getById(Long id) { return toDTO(find(id)); }

    public OwnerResponseDTO create(OwnerRequest request) {
        return toDTO(owners.save(new Owner(request.firstName().trim(), request.lastName().trim(), clean(request.phoneNumber()))));
    }

    public OwnerResponseDTO replace(Long id, OwnerRequest request) {
        Owner owner = find(id);
        owner.setFirstName(request.firstName().trim());
        owner.setLastName(request.lastName().trim());
        owner.setPhoneNumber(clean(request.phoneNumber()));
        return toDTO(owners.save(owner));
    }

    public void delete(Long id) {
        Owner owner = find(id);
        if (!owner.getPets().isEmpty() || pets.existsByOwner_Id(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                "This owner has registered pets. Reassign or remove the pets before deleting the owner.");
        }
        owners.delete(owner);
    }

    private Owner find(Long id) {
        return owners.findById(id).orElseThrow(() -> new ResourceNotFoundException("Owner not found with ID: " + id));
    }
    private OwnerResponseDTO toDTO(Owner o) {
        return new OwnerResponseDTO(o.getId(), o.getFirstName(), o.getLastName(), o.getPhoneNumber());
    }
    private String clean(String value) { return value == null || value.isBlank() ? null : value.trim(); }
}
