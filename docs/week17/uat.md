# Week 17 Release UAT & Verification Report

**Branch:** `week17`  
**Date:** 2026-12-08  
**Target:** Local packaged release rehearsal (`java -jar target/tasktracker-0.0.1-SNAPSHOT.jar --spring.profiles.active=release`) connected to clean MySQL 8.0.46 database `webdev2_week17_release` as least-privilege user `clinic_release`.

## 1. Packaged Build & Smoke Verification
- **Build command:** `.\mvnw.cmd --batch-mode --no-transfer-progress clean verify`
  - **Result:** `BUILD SUCCESS` — 13/13 tests passed (0 failures, 0 errors, 0 skipped).
  - **Artifact:** `target/tasktracker-0.0.1-SNAPSHOT.jar`
- **Startup & health check:**
  - `GET http://localhost:8080/api/health` -> `200 {"status":"UP","database":"UP"}`
  - `GET http://localhost:8080/api/pets` (anonymous) -> `401 {"status":401,"message":"Sign in is required."}`
- **MySQL transaction IT:**
  - `.\mvnw.cmd --batch-mode --no-transfer-progress "-Dtest=MySqlAppointmentTransactionIT" "-Dweek16.mysql.it=true" test` -> **2/2 passed** (commit + trigger-forced post-write rollback on `webdev2_week16_it_local`).

## 2. Six Release UAT Scenarios

| # | Scenario | Observed Result | Evidence |
|---|---|---|---|
| 1 | **Anonymous protection & login** | Unauthenticated `/index.html` triggered `401` on `/api/auth/me` and redirected to `/login.html`. Signing in as `clinic-manager` redirected to `/index.html` showing `clinic-manager · MANAGER`. | `evidence/release-uat-crud-dashboard.png` |
| 2 | **Authorized CRUD** | Created owner `Clara Dizon` and linked pet `Pippin` (`Rabbit`, `1`); reloaded and confirmed persistence (`#petTotal=2`, `#ownerTotal=2`). Updated to `Pippin II` (`2`), reloaded and confirmed persistence. Deleted `Pippin II` (`204`) and `Clara Dizon` (`204`); totals returned to `1` / `1`. | `evidence/release-uat-crud-dashboard.png` |
| 3 | **Read-only denial** | Signed out (`Sign out` -> `/login.html`), verified logged-out `/index.html` redirect (`401`), signed in as `clinic-reader` -> `clinic-reader · READER` with write forms (`#petEditor`, `#ownerForm`, `#appointmentForm`) and Edit/Delete buttons hidden. Live `POST /api/pets` with READER session + `X-CSRF-TOKEN` returned `403` (`"You do not have permission to perform this action."`). | `evidence/release-uat-readonly.png` |
| 4 | **Report / filter / pagination** | Verified KPI totals (`1`, `1`, `1`) and `#petPageInfo` (`Showing page 1 of 1`). Filtering species `Cat` showed `No pet records found.` / `No pets match this filter.`; clearing restored `Mochi \| Dog \| 3 \| Alex Santos`. | `evidence/release-uat-crud-dashboard.png` |
| 5 | **Business transaction & rollback** | Booked appointment (`Mochi`, `Jamie Reyes`, `2026-12-22`, `Release rehearsal checkup`) -> `POST /api/appointments` succeeded; after reload `#appointmentTotal=2`, both appointments rendered, and `Jamie Reyes` updated from `0 bookings` to `1 bookings`. Failed rollback verified via `MySqlAppointmentTransactionIT` (`2/2` pass). | `evidence/release-uat-transaction.png` |
| 6 | **Logout / restart persistence** | Stopped and restarted `java -jar target/tasktracker-0.0.1-SNAPSHOT.jar --spring.profiles.active=release`. Clicking `#refresh` returned `401` and redirected to `/login.html`. Re-signing in as `clinic-manager` confirmed `#appointmentTotal=2`, `2026-12-22 \| Mochi \| Jamie Reyes \| Release rehearsal checkup`, and `Jamie Reyes — General Practice · 1 bookings` persisted in MySQL across restart. | `evidence/release-uat-restart-persistence.png` |
