package com.example.tasktracker.week9.capstone.api;

import com.example.tasktracker.week9.capstone.*;
import com.example.tasktracker.week9.capstone.api.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
@Transactional
public class ClinicPetApiService {
    private final ClinicPetRepository petRepository;
    private final OwnerRepository ownerRepository;
    private final AppointmentRepository appointmentRepository;
    private final VaccinationRecordRepository vaccinationRepository;

    public ClinicPetApiService(ClinicPetRepository petRepository, OwnerRepository ownerRepository,
                               AppointmentRepository appointmentRepository, VaccinationRecordRepository vaccinationRepository) {
        this.petRepository = petRepository; this.ownerRepository = ownerRepository;
        this.appointmentRepository = appointmentRepository; this.vaccinationRepository = vaccinationRepository;
    }

    @Transactional(readOnly = true)
    public Page<PetResponseDTO> getAll(int page, int size, String sort, String direction, String species) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100);
        Sort.Direction sortDirection = direction.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by(sortDirection, sort));
        Page<ClinicPet> pets = (species == null || species.isBlank())
            ? petRepository.findAll(pageable) : petRepository.findBySpeciesIgnoreCase(species, pageable);
        return pets.map(this::toDTO);
    }

    @Transactional(readOnly = true) public PetResponseDTO getById(Long id) { return toDTO(findPet(id)); }

    public PetResponseDTO create(CreatePetRequest request) {
        checkDuplicateName(request.name(), null);
        Owner owner = findOwner(request.ownerId());
        ClinicPet pet = new ClinicPet(request.name().trim(), request.species().trim(), request.age());
        pet.setOwner(owner);
        return toDTO(petRepository.save(pet));
    }

    public PetResponseDTO replace(Long id, UpdatePetRequest request) {
        ClinicPet pet = findPet(id); validateUpdate(request, true); checkDuplicateName(request.name(), id);
        pet.setName(request.name().trim()); pet.setSpecies(request.species().trim());
        pet.setAge(request.age()); pet.setOwner(findOwner(request.ownerId()));
        return toDTO(petRepository.save(pet));
    }

    public PetResponseDTO patch(Long id, UpdatePetRequest request) {
        ClinicPet pet = findPet(id);
        if (request.name() == null && request.species() == null && request.age() == null && request.ownerId() == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "At least one field is required");
        validateUpdate(request, false);
        if (request.name() != null) { checkDuplicateName(request.name(), id); pet.setName(request.name().trim()); }
        if (request.species() != null) pet.setSpecies(request.species().trim());
        if (request.age() != null) pet.setAge(request.age());
        if (request.ownerId() != null) pet.setOwner(findOwner(request.ownerId()));
        return toDTO(petRepository.save(pet));
    }

    public void delete(Long id) {
        ClinicPet pet = findPet(id);
        if (appointmentRepository.existsByPet_Id(id) || vaccinationRepository.existsByPet_Id(id))
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                "This pet has appointment or vaccination history and cannot be deleted.");
        petRepository.delete(pet);
    }

    private ClinicPet findPet(Long id) {
        return petRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Pet not found with ID: " + id));
    }
    private Owner findOwner(Long id) {
        return ownerRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Owner not found with ID: " + id));
    }
    private void checkDuplicateName(String name, Long id) {
        boolean duplicate = id == null ? petRepository.existsByNameIgnoreCase(name)
            : petRepository.existsByNameIgnoreCaseAndIdNot(name, id);
        if (duplicate) throw new ResponseStatusException(HttpStatus.CONFLICT, "Pet name already exists");
    }
    private void validateUpdate(UpdatePetRequest r, boolean full) {
        if (full && (r.name() == null || r.name().isBlank() || r.species() == null || r.species().isBlank()
                || r.age() == null || r.ownerId() == null))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "All fields are required for PUT");
        if (r.name() != null && r.name().isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name cannot be blank");
        if (r.species() != null && r.species().isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Species cannot be blank");
        if (r.age() != null && r.age() < 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Age cannot be negative");
        if (r.ownerId() != null && r.ownerId() <= 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid owner ID");
    }
    private PetResponseDTO toDTO(ClinicPet p) { return new PetResponseDTO(p.getId(), p.getName(), p.getSpecies(), p.getAge(), p.getOwner().getId()); }
}
