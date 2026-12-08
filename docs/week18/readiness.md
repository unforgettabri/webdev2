# Week 18 Release-Readiness Audit (Ongoing Assessment 6)

**Repository:** `https://github.com/unforgettabri/webdev2`  
**Branch:** `finals`  
**Audit Date:** 2026-12-09

---

## 1. Requirement-to-Document & Video Timestamp Map
| Requirement / Deliverable | Repository Artifact | Video Timestamp |
|---|---|---|
| Project & release identity, env vars (no secrets) | [`docs/week18/submission.md`](./submission.md), [`.env.example`](../../.env.example) | `[00:00]` |
| Full-stack architecture & request trace | [`docs/week18/lecture.md`](./lecture.md), [`API.md`](../../API.md) | `[00:45]` |
| Authenticated browser workflow (2-resource CRUD, filter/pagination, reload) | [`docs/week16/test_matrix.md`](../week16/test_matrix.md), [`docs/week17/user_guide.md`](../week17/user_guide.md) | `[02:00]` |
| Negative & security cases (400/401/403/404/409, CSRF, logout) | [`ClinicApiSecurityTest.java`](../../src/test/java/com/example/tasktracker/week16/ClinicApiSecurityTest.java), [`SecurityConfiguration.java`](../../src/main/java/com/example/tasktracker/week9/capstone/security/SecurityConfiguration.java) | `[03:30]` |
| Atomic multi-record business workflow & rollback proof | [`AppointmentApiService.java`](../../src/main/java/com/example/tasktracker/week9/capstone/api/AppointmentApiService.java), [`MySqlAppointmentTransactionIT.java`](../../src/test/java/com/example/tasktracker/week16/MySqlAppointmentTransactionIT.java) | `[04:45]` |
| Automated tests, packaged release & restart persistence | [`docs/week18/test_report.md`](./test_report.md), [`docs/week17/setup.md`](../week17/setup.md), [`docs/week17/uat.md`](../week17/uat.md) | `[05:45]` |
| Individual defense, tradeoffs & root-cause diagnoses | [`docs/week18/lecture.md`](./lecture.md), [`docs/week16/defects.md`](../week16/defects.md) | `[06:30]` |

---

## 2. Individual Ownership & Known Limitations
- **Contributor Declaration:** Individual work by `unforgettabri` across frontend (`src/main/resources/static/`), Spring Boot REST API & security (`src/main/java/com/example/tasktracker/week9/capstone/`), MySQL schema (`docs/week17/schema.sql`), automated tests (`src/test/`), and release documentation (`docs/week16/`–`docs/week18/`).
- **Known Limitations:**
  - Local packaged-JAR release (`http://localhost:8080`, MySQL 8.0.46) used instead of paid remote hosting.
  - `GET /` redirects to legacy `/tasks` (`TaskController`); Clinic Desk is accessed at `/login.html` and `/index.html`.
  - HTTP sessions are in-memory and invalidate upon server restart (MySQL data persists).

---

## 3. Repository & Playback Verification Checklist
- [x] `finals` branch created cleanly from `week17`; `week15`, `week16`, `week17` remain unchanged.
- [x] Public repository (`https://github.com/unforgettabri/webdev2/tree/finals`) accessible without personal credentials.
- [x] `.env` and `target/` are excluded from Git; `.env.example` contains placeholders only.
- [x] `docs/week17/schema.sql`, `setup.md`, `user_guide.md`, `API.md`, and `docs/week18/*` match the submitted code.
- [x] `.\mvnw.cmd clean verify` (13/13) and `MySqlAppointmentTransactionIT` (2/2) passed on `finals`.
- [ ] **Unlisted YouTube walkthrough recorded, URL added to `docs/week18/submission.md`, and signed-out playback/audio verified.**
