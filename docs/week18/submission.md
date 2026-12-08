# Week 18 Final Submission — Clinic Desk

## 1. Release Identity & Links
- **Repository:** `https://github.com/unforgettabri/webdev2`
- **Submitted Branch:** `finals` (`https://github.com/unforgettabri/webdev2/tree/finals`)
- **Application Entry Points:** `/login.html` (sign-in), `/index.html` (dashboard), `/api/health` (health check)
- **Unlisted Walkthrough Video URL:** `[INSERT YOUTUBE UNLISTED URL AFTER RECORDING]`
- **Contributor Declaration:** Individual submission by repository owner (`unforgettabri`) — full-stack implementation, automated tests, MySQL integration verification, packaged release rehearsal, and documentation.

## 2. Final Documentation Index
- **Setup & Deployment Guide:** [`docs/week17/setup.md`](../week17/setup.md) (schema DDL: [`docs/week17/schema.sql`](../week17/schema.sql), env template: [`.env.example`](../../.env.example))
- **REST API Reference:** [`API.md`](../../API.md)
- **User Guide:** [`docs/week17/user_guide.md`](../week17/user_guide.md)
- **Architecture & Defense Notes:** [`docs/week18/lecture.md`](./lecture.md)
- **Final Test Report:** [`docs/week18/test_report.md`](./test_report.md)
- **Ongoing Assessment 6 (Readiness Audit):** [`docs/week18/readiness.md`](./readiness.md)

## 3. Walkthrough Video Timestamp Index
*(Update exact `MM:SS` timestamps after recording against the `finals` branch.)*

| Timestamp | Section | Coverage |
|---|---|---|
| `[00:00]` | 1. Project & Release Identity | Problem statement, `finals` branch, local packaged release topology, `.env.example` variable names (no secrets) |
| `[00:45]` | 2. Architecture Trace | Vanilla JS (`app.js`) → `ClinicPetApiController` / DTO → `ClinicPetApiService` → JPA Repository → MySQL → `GlobalExceptionHandler` |
| `[02:00]` | 3. Authenticated Browser Workflow | `/login.html` as `MANAGER`, Pets & Owners CRUD, relationship selection, species filter/empty state, reload persistence |
| `[03:30]` | 4. Negative & Security Cases | Validation (`400`), missing (`404`), duplicate/delete conflict (`409`), anonymous (`401`), `READER` UI + direct API `403`, missing vs. valid `X-CSRF-TOKEN`, logout |
| `[04:45]` | 5. Business Integrity | `AppointmentApiService.book` atomic commit (`appointmentCount` increment) + `MySqlAppointmentTransactionIT` post-write trigger rollback |
| `[05:45]` | 6. Testing & Release | `mvnw clean verify` (13/13), `MySqlAppointmentTransactionIT` (2/2), packaged `java -jar --spring.profiles.active=release` startup & restart persistence |
| `[06:30]` | 7. Individual Defense | Own contribution, same-origin + `ddl-auto=validate` tradeoff, `DEF-01` / `schema.sql` root-cause diagnosis, known limitations |
