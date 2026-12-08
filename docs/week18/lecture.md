# Week 18 Final Examination — Architecture, Security & Release Defense

**Project:** Clinic Desk (`unforgettabri/webdev2`, branch `finals`)  
**Stack:** Vanilla HTML/CSS/JavaScript → Spring Boot `4.1.1` REST API (Java 17) → MySQL `8.0`

---

## 1. Full-Stack Architecture & Request Trace
Clinic Desk serves static vanilla frontend assets (`src/main/resources/static/index.html`, `login.html`, `app.js`, `login.js`, `styles.css`) from the same Spring Boot origin as `/api/**`.

**End-to-End Request Trace (`POST /api/pets`):**
1. **Browser (`app.js`):** Fetches `/api/auth/csrf` to obtain `X-CSRF-TOKEN`, validates form fields client-side, and sends `POST /api/pets` with JSON body + `credentials: "same-origin"`.
2. **Security Filter Chain (`SecurityConfiguration.java`):** Validates the `JSESSIONID` session via `HttpSessionSecurityContextRepository` and verifies `X-CSRF-TOKEN` via `HttpSessionCsrfTokenRepository`.
3. **Controller & DTO (`ClinicPetApiController.java`, `CreatePetRequest.java`):** Enforces `@PreAuthorize("hasRole('MANAGER')")`, binds and Bean-validates (`@Valid`) the DTO, and delegates to the service.
4. **Service & Transaction (`ClinicPetApiService.java`):** Runs inside `@Transactional`, trims inputs, rejects duplicate names (`409 Conflict`), resolves `Owner`, persists `ClinicPet`, and maps to `PetResponseDTO` (never exposing JPA entity graphs).
5. **Repository & MySQL (`ClinicPetRepository.java`):** Executes parameterized SQL via Spring Data JPA / Hibernate against `clinic_pets` and `clinic_owners`.
6. **Centralized Errors (`GlobalExceptionHandler.java`):** Translates validation, missing-resource (`404`), conflict (`409`), and unexpected errors (`500`) into `ErrorResponse(status, message, timestamp, errors)` without stack traces.

---

## 2. Authentication, Authorization & Database Identity
- **Passwords:** Provisioned by `SecurityAccountProvisioner` using `BCryptPasswordEncoder` (`>= 12`-character minimum).
- **Session & CSRF:** Stateful `JSESSIONID` (`HttpOnly=true`, `SameSite=Strict`, `SESSION_COOKIE_SECURE` configurable for HTTPS) paired with `X-CSRF-TOKEN` header validation on mutating requests.
- **Role Enforcement:** Backend `@PreAuthorize` enforces `READER` (GET only) vs. `MANAGER` (CRUD + appointment booking). UI hides write forms for `READER`, and API tests/direct `curl` checks prove `POST /api/pets` returns `403` even with a valid CSRF token.
- **Restricted Runtime DB Identity:** The `release` profile (`application-release.properties`) uses `spring.jpa.hibernate.ddl-auto=validate` and connects as `clinic_release` (granted `SELECT, INSERT, UPDATE, DELETE` only — no `ALTER`, `DROP`, or `CREATE`).

---

## 3. Business Integrity & Transaction Boundary
`AppointmentApiService.book(AppointmentBookingRequest)` runs in a single `@Transactional` boundary:
1. Validates the pet exists (`404` if missing).
2. Acquires a pessimistic write lock on the veterinarian (`veterinarians.findByIdForUpdate`) to prevent concurrent lost updates on `appointment_count`.
3. Inserts and flushes the `clinic_appointments` row (`saveAndFlush`).
4. Increments `vet.appointmentCount` and flushes `clinic_veterinarians` (`saveAndFlush`).

If the second write fails after the first flush, Spring rolls back the entire transaction so no orphaned appointment remains.

---

## 4. Testing Strategy, Limitations & Root-Cause Diagnoses
- **Layer choices & limitations:**
  - `ClinicPetApiServiceTest` (Mockito, 3 tests): fast isolation of business rules, but cannot prove SQL constraints or transaction rollback.
  - `ClinicApiSecurityTest` (MockMvc, 5 tests): loads the real Spring Security filter chain and supplies `csrf()` on `READER` write-denial so `403` proves role enforcement rather than missing CSRF.
  - `MySqlAppointmentTransactionIT` (MySQL 8.x, 2 tests): omits test-level `@Transactional` so `JdbcTemplate` reads occur *after* the `AppointmentApiService` proxy commits or rolls back from a `BEFORE UPDATE` trigger failure (`SQLSTATE '45000'`).
  - Browser UAT (Week 16: 8/8; Week 17 packaged JAR: 6/6): verifies end-to-end UI, reload persistence, and JAR restart persistence.
- **Root-cause diagnoses:**
  - **DEF-01 (Week 15/16):** `READER` login returned `401` when `APP_READER_USERNAME`/`APP_READER_PASSWORD` were unset; fixed via explicit environment configuration and verified with `200` login + `403` write denial.
  - **Schema FK import (Week 17):** Initial `mysqldump --compact` of `docs/week17/schema.sql` failed with MySQL `ERROR 1824` on fresh DB import due to alphabetical table ordering; fixed by wrapping DDL with `SET FOREIGN_KEY_CHECKS=0/1`.
- **Release tradeoffs & known limitations:**
  - Same-origin static hosting avoids brittle CORS rules for session/CSRF cookies.
  - Local packaged-JAR rehearsal (`http://localhost:8080`) was executed in place of paid cloud hosting; `GET /` redirects to legacy `/tasks` (`TaskController`) while Clinic Desk is served at `/login.html` and `/index.html`.
