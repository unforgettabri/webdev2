package com.example.tasktracker.week16;

import com.example.tasktracker.week9.capstone.ClinicPetRepository;
import com.example.tasktracker.week9.capstone.OwnerRepository;
import com.example.tasktracker.week9.capstone.AppointmentRepository;
import com.example.tasktracker.week9.capstone.VeterinarianRepository;
import com.example.tasktracker.week9.capstone.VaccinationRecordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ClinicApiSecurityTest {
    @Autowired MockMvc mvc;
    @Autowired ClinicPetRepository pets;
    @Autowired OwnerRepository owners;
    @Autowired AppointmentRepository appointments;
    @Autowired VeterinarianRepository veterinarians;
    @Autowired VaccinationRecordRepository vaccinations;

    @BeforeEach
    void cleanDatabase() {
        appointments.deleteAll();
        vaccinations.deleteAll();
        pets.deleteAll();
        owners.deleteAll();
        veterinarians.deleteAll();
    }

    @Test
    void deniesAnonymousPetListRequest() throws Exception {
        mvc.perform(get("/api/pets"))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    @WithMockUser(username = "reader", roles = "READER")
    void deniesReaderPetCreationEvenWithValidCsrf() throws Exception {
        mvc.perform(post("/api/pets").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Mochi\",\"species\":\"Dog\",\"age\":3,\"ownerId\":1}"))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @WithMockUser(username = "manager", roles = "MANAGER")
    void allowsManagerToReadPetList() throws Exception {
        mvc.perform(get("/api/pets"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    @WithMockUser(username = "manager", roles = "MANAGER")
    void rejectsInvalidPetPayloadWithValidationResponse() throws Exception {
        mvc.perform(post("/api/pets").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\" \",\"species\":\"Dog\",\"age\":-1,\"ownerId\":1}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("Validation failed"))
            .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    @WithMockUser(username = "manager", roles = "MANAGER")
    void returnsNotFoundForMissingPet() throws Exception {
        mvc.perform(get("/api/pets/987654321"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404));
    }
}
