# Week 18 Final Test & Release Report

**Project:** Clinic Desk (`unforgettabri/webdev2`)  
**Branch:** `finals` (created from `week17`, preserving `week15`–`week17` untouched)  
**Date:** 2026-12-09  
**Environment:** Windows, Java `17.0.21.1`, Maven Wrapper (`3.10.0`), Spring Boot `4.1.1`, MySQL `8.0.46`

---

## 1. Automated Verification on `finals`
| Suite | Command | Executed | Passed | Failed | Errors | Skipped |
|---|---|---:|---:|---:|---:|---:|
| Default unit + MockMvc + JPA suite | `.\mvnw.cmd --batch-mode --no-transfer-progress clean verify` | 13 | 13 | 0 | 0 | 0 |
| MySQL commit/rollback IT (`webdev2_week16_it_local`) | `.\mvnw.cmd --batch-mode --no-transfer-progress "-Dtest=MySqlAppointmentTransactionIT" "-Dweek16.mysql.it=true" test` | 2 | 2 | 0 | 0 | 0 |

- **Packaged artifact:** `target/tasktracker-0.0.1-SNAPSHOT.jar`
- **Service tests (3):** `ClinicPetApiServiceTest` (trimmed create, duplicate-name conflict, appointment-history delete protection).
- **API/Security tests (5):** `ClinicApiSecurityTest` (anonymous `401`, `READER` + valid CSRF `403`, `MANAGER` `200`, invalid payload `400`, missing pet `404`).
- **MySQL transaction ITs (2):** `MySqlAppointmentTransactionIT` (multi-record commit + `BEFORE UPDATE` trigger-forced post-write rollback verified via post-transaction `JdbcTemplate` reads).

---

## 2. Packaged Release & Acceptance Summary
- **Packaged startup & DB health:** Verified `java -jar target/tasktracker-0.0.1-SNAPSHOT.jar --spring.profiles.active=release` against `webdev2_week17_release` as least-privilege user `clinic_release` (`SELECT, INSERT, UPDATE, DELETE` only; `ddl-auto=validate`). `GET /api/health` returned `200 {"status":"UP","database":"UP"}`.
- **Browser UAT & security:**
  - Week 16 (`docs/week16/test_matrix.md`): 8/8 browser UAT scenarios (`UAT-01`..`UAT-08`) + cross-cutting checks passed (`docs/week16/evidence/`).
  - Week 17 (`docs/week17/uat.md`): 6/6 packaged-release UAT scenarios passed, including `READER` CSRF `POST /api/pets` `403`, appointment booking + `appointmentCount` persistence, and JAR restart persistence (`docs/week17/evidence/`).

---

## 3. Remaining Limitations & Pending User Action
- **Local rehearsal vs. remote hosting:** Tested via packaged local release (`http://localhost:8080`) with MySQL 8.0.46; no paid cloud hosting was provisioned.
- **Root `/` route:** `GET /` redirects to legacy `/tasks` (`TaskController`), while Clinic Desk starts at `/login.html` and `/index.html`.
- **Walkthrough video:** Unlisted YouTube recording and signed-out playback verification are pending user recording before Moodle submission.
