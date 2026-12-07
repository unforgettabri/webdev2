package com.example.tasktracker.week16;

import com.example.tasktracker.week9.capstone.*;
import com.example.tasktracker.week9.capstone.api.ClinicPetApiService;
import com.example.tasktracker.week9.capstone.api.dto.CreatePetRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClinicPetApiServiceTest {
    @Mock ClinicPetRepository pets;
    @Mock OwnerRepository owners;
    @Mock AppointmentRepository appointments;
    @Mock VaccinationRecordRepository vaccinations;
    @InjectMocks ClinicPetApiService service;

    private Owner owner;

    @BeforeEach
    void setUp() {
        owner = new Owner("Ari", "Santos", "09123456789");
    }

    @Test
    void createsPetWithTrimmedValuesAndExistingOwner() {
        when(pets.existsByNameIgnoreCase(" Mochi ")).thenReturn(false);
        when(owners.findById(7L)).thenReturn(Optional.of(owner));
        when(pets.save(any(ClinicPet.class))).thenAnswer(call -> call.getArgument(0));

        var result = service.create(new CreatePetRequest(" Mochi ", " Dog ", 3, 7L));

        assertEquals("Mochi", result.name());
        assertEquals("Dog", result.species());
        assertEquals(3, result.age());
        verify(pets).save(argThat(p -> p.getOwner() == owner && p.getName().equals("Mochi")));
    }

    @Test
    void rejectsDuplicatePetNameBeforeSaving() {
        when(pets.existsByNameIgnoreCase("Mochi")).thenReturn(true);

        assertThrows(ResponseStatusException.class,
            () -> service.create(new CreatePetRequest("Mochi", "Dog", 3, 7L)));

        verify(pets, never()).save(any());
        verifyNoInteractions(owners);
    }

    @Test
    void preventsDeletingPetWithAppointmentHistory() {
        ClinicPet pet = mock(ClinicPet.class);
        when(pets.findById(12L)).thenReturn(Optional.of(pet));
        when(appointments.existsByPet_Id(12L)).thenReturn(true);

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
            () -> service.delete(12L));

        assertEquals(409, error.getStatusCode().value());
        verify(pets, never()).delete(any(ClinicPet.class));
    }
}
