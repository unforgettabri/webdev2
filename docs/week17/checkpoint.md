# WEBDEV2 Week 17 Checkpoint & Release Notes

**Branch:** `week17` (branched from `week16`; prior branches unchanged)  
**Source:** `https://github.com/unforgettabri/webdev2/tree/week17`  
**Artifact:** `target/tasktracker-0.0.1-SNAPSHOT.jar` (Spring Boot `4.1.1`, Java `17`)  
**Schema Reference:** `docs/week17/schema.sql` (MySQL `8.0.46`, validated via `spring.jpa.hibernate.ddl-auto=validate`)  
**Rehearsal Environment:** Local packaged-release rehearsal (`http://localhost:8080`, `--spring.profiles.active=release`, database `webdev2_week17_release`, least-privilege user `clinic_release`). Remote cloud hosting was not provisioned.

## 1. Changes Since Week 16
- Added `src/main/resources/application-release.properties` (`ddl-auto=validate`, `open-in-view=false`, `FORWARD_HEADERS_STRATEGY`, reduced SQL logging, hidden error stack traces).
- Added `HealthApiController` (`GET /api/health`) and permitted it in `SecurityConfiguration` for safe startup + DB connectivity checks.
- Exported reviewed DDL to `docs/week17/schema.sql` with `SET FOREIGN_KEY_CHECKS=0/1` for clean fresh-database imports.
- Updated `.env.example` and `API.md` for Week 17 auth/CSRF/health/release configuration.
- Added `docs/week17/setup.md`, `user_guide.md`, `uat.md`, `lecture.md`, `checkpoint.md`, and `evidence/` captures.

## 2. Known Limitations & Recovery Strategy
- **Local rehearsal only:** No paid/remote hosting was used; all release checks ran against the packaged executable JAR and local MySQL 8.0.46.
- **Root `/` route:** `GET /` redirects to legacy `/tasks` (`TaskController`), while Clinic Desk starts at `/login.html` and `/index.html`.
- **Session persistence:** HTTP sessions are in-memory; server restart invalidates active sessions (`401` -> `/login.html`), while MySQL data persists.
- **Recovery:** Back up `webdev2_week17_release` with `mysqldump` and restore into a clean database before restarting the JAR.

## 3. Week 18 Final Recording Outline (Preparation)
**Target runtime:** ~5–7 minutes against the Week 18 release candidate using fabricated demo records (`Alex Santos`, `Mochi`, `Jamie Reyes`, plus one demo owner/pet).

| Timestamp | Segment | What to Show |
|---|---|---|
| `0:00 – 0:45` | **Build & Release Startup** | Show `git branch`, `.env.example`, `docs/week17/schema.sql`, and packaged `java -jar target/tasktracker-0.0.1-SNAPSHOT.jar --spring.profiles.active=release` + `GET /api/health` (`200 UP`). |
| `0:45 – 1:45` | **Security & Role Separation** | Unauthenticated `/index.html` -> `/login.html` redirect; `clinic-reader` login (`READER` badge, hidden write forms, `403` on write). |
| `1:45 – 3:15` | **Authorized CRUD & Filter** | `clinic-manager` login; filter/empty state (`Cat` -> no records); create Owner + linked Pet; edit & reload persistence; protected delete (`409` on `Mochi`) vs. allowed delete (`204`). |
| `3:15 – 4:30` | **Atomic Transaction & Rollback Proof** | Book appointment (`Mochi`, `Jamie Reyes`) showing `appointmentCount` increment after reload; show `MySqlAppointmentTransactionIT` rollback result. |
| `4:30 – 5:30` | **Restart Persistence & Handoff** | Sign out, restart JAR, log back in, and show persisted appointment & `Jamie Reyes` count; briefly note `setup.md`, `API.md`, and `user_guide.md`. |
