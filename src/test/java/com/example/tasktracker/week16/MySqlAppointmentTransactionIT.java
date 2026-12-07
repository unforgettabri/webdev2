package com.example.tasktracker.week16;

import com.example.tasktracker.week9.capstone.*;
import com.example.tasktracker.week9.capstone.api.AppointmentApiService;
import com.example.tasktracker.week9.capstone.api.dto.AppointmentBookingRequest;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Opt-in integration tests against a dedicated disposable MySQL database.
 * No @Transactional test boundary is used: the proxied service owns the commit/rollback.
 */
@SpringBootTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@EnabledIfSystemProperty(named = "week16.mysql.it", matches = "true")
class MySqlAppointmentTransactionIT {
    private static final String DATABASE = System.getenv("MYSQL_IT_DATABASE");
    private static final String URL = System.getenv("MYSQL_IT_URL");
    private static final String USER = System.getenv("MYSQL_IT_USERNAME");
    private static final String PASSWORD = System.getenv("MYSQL_IT_PASSWORD");

    @DynamicPropertySource
    static void mysqlProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> URL);
        registry.add("spring.datasource.username", () -> USER);
        registry.add("spring.datasource.password", () -> PASSWORD);
        registry.add("spring.datasource.driver-class-name", () -> "com.mysql.cj.jdbc.Driver");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "update");
    }

    @Autowired AppointmentApiService service;
    @Autowired JdbcTemplate jdbc;
    @Autowired OwnerRepository owners;
    @Autowired ClinicPetRepository pets;
    @Autowired VeterinarianRepository veterinarians;

    @BeforeAll
    void requireDedicatedDatabase() {
        assertNotNull(URL, "MYSQL_IT_URL must be configured");
        assertNotNull(DATABASE, "MYSQL_IT_DATABASE must be configured");
        assertTrue(DATABASE.matches("webdev2_week16_it_[a-zA-Z0-9_]+"),
            "Refusing to run destructive integration setup outside a dedicated webdev2_week16_it_* database");
        assertTrue(URL.contains("/" + DATABASE), "MYSQL_IT_URL must target MYSQL_IT_DATABASE");
        assertTrue(URL.startsWith("jdbc:mysql:"), "MySQL JDBC URL is required");
    }

    @BeforeEach
    void clearTestRows() {
        jdbc.execute("DELETE FROM clinic_appointments");
        jdbc.execute("DELETE FROM clinic_pets");
        jdbc.execute("DELETE FROM clinic_owners");
        jdbc.execute("DELETE FROM clinic_veterinarians");
    }

    @Test
    void commitsAppointmentAndVeterinarianCountTogether() {
        Fixture f = fixture();
        int beforeAppointments = count("clinic_appointments");
        int beforeCount = vetCount(f.vetId);

        service.book(new AppointmentBookingRequest(f.petId, f.vetId, LocalDate.now(), "Week 16 commit proof"));

        assertEquals(beforeAppointments + 1, count("clinic_appointments"));
        assertEquals(beforeCount + 1, vetCount(f.vetId));
    }

    @Test
    void rollsBackAppointmentWhenSecondWriteFailsAfterFirstFlush() {
        Fixture f = fixture();
        int beforeAppointments = count("clinic_appointments");
        int beforeCount = vetCount(f.vetId);
        jdbc.execute("""
            CREATE TRIGGER week16_force_vet_update_failure
            BEFORE UPDATE ON clinic_veterinarians
            FOR EACH ROW
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'intentional Week 16 rollback verification'
            """);
        try {
            assertThrows(RuntimeException.class, () ->
                service.book(new AppointmentBookingRequest(f.petId, f.vetId, LocalDate.now(), "Week 16 rollback proof")));
        } finally {
            jdbc.execute("DROP TRIGGER IF EXISTS week16_force_vet_update_failure");
        }
        // These reads execute after the service proxy has completed its failed transaction.
        assertEquals(beforeAppointments, count("clinic_appointments"));
        assertEquals(beforeCount, vetCount(f.vetId));
    }

    private Fixture fixture() {
        Owner owner = owners.saveAndFlush(new Owner("Week16", "Integration", "09120000000"));
        ClinicPet pet = new ClinicPet("Week16 Test Pet", "Dog", 2);
        pet.setOwner(owner);
        pet = pets.saveAndFlush(pet);
        Veterinarian vet = veterinarians.saveAndFlush(new Veterinarian("Taylor", "MySQL", "Integration"));
        return new Fixture(pet.getId(), vet.getId());
    }
    private int count(String table) {
        if (!table.equals("clinic_appointments") && !table.equals("clinic_pets")
                && !table.equals("clinic_owners") && !table.equals("clinic_veterinarians"))
            throw new IllegalArgumentException("Unapproved table");
        return jdbc.queryForObject("SELECT COUNT(*) FROM " + table, Integer.class);
    }
    private int vetCount(Long id) {
        return jdbc.queryForObject("SELECT appointment_count FROM clinic_veterinarians WHERE vet_id = ?", Integer.class, id);
    }
    private record Fixture(Long petId, Long vetId) {}
}
