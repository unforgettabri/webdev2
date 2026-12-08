# Week 16 Test Report

**Project:** Clinic Desk  
**Branch:** `week16`  
**Report date:** 2026-12-08  
**Release candidate:** Week 16 cumulative application based on Week 15

## 1. Execution summary

Automated tests were verified in both GitHub Actions (MySQL 8.4) and locally on Windows (Java 17.0.21.1, MySQL 8.0.46), and all eight browser acceptance scenarios were executed against the locally running Spring Boot + MySQL 8.0 application.

**CI Workflow:** https://github.com/unforgettabri/webdev2/actions/runs/47849067026 (commit `ef98f16aae347476e839e7875ffc2b6ef3d027aa`)  
**Local Commands (2026-12-08):**
- `.\mvnw.cmd --batch-mode --no-transfer-progress test` → **13 passed, 0 failures, 0 errors, 0 skipped**
- `.\mvnw.cmd --batch-mode --no-transfer-progress "-Dtest=MySqlAppointmentTransactionIT" "-Dweek16.mysql.it=true" test` → **2 passed, 0 failures, 0 errors, 0 skipped**
**Overall result:** PASS

| Category | Required | Executed | Passed | Failed | Errors |
|---|---:|---:|---:|---:|---:|
| Service/business-rule tests | 3 | 3 | 3 | 0 | 0 |
| API/security tests | 5 | 5 | 5 | 0 | 0 |
| Other default regression tests | — | 5 | 5 | 0 | 0 |
| MySQL commit/rollback integration | 2 | 2 | 2 | 0 | 0 |
| Browser acceptance cases | 8 | 8 | 8 | 0 | 0 |

## 2. MySQL integration result

The integration class passed against both the disposable CI database (`webdev2_week16_it_ci`, MySQL 8.4) and the local disposable database (`webdev2_week16_it_local`, MySQL 8.0.46). Note: on local MySQL 8.0 with binary logging enabled, `SET GLOBAL log_bin_trust_function_creators = 1` was required so the non-`SUPER` `week16_test` user could create the temporary rollback trigger.

| Test | Verification | Result |
|---|---|---|
| DB-01 | Appointment and veterinarian count commit together | PASS |
| DB-02 | Forced second-write failure after appointment flush; post-service JDBC state remains at pre-write values | PASS |

The test class is not test-transaction wrapped; the JDBC assertions occur after the service transaction returns or throws. Post-UAT local MySQL query on `webdev2_lab7` also confirmed `clinic_pets = 1`, `clinic_owners = 1`, `clinic_appointments = 2`, and `clinic_veterinarians.appointment_count = 1`.

## 3. Browser acceptance

All eight browser acceptance cases (`UAT-01` through `UAT-08`) and cross-cutting checks (loading, empty, error states, `390x844` small viewport, keyboard `Tab` order, and reload persistence) were executed against `http://localhost:8080` on 2026-12-08. Genuine screenshots are saved in `docs/week16/evidence/UAT-01-login.png` through `docs/week16/evidence/UAT-08-transaction.png`.

## 4. Defect & limitation status

- **DEF-01 (Verified):** With `APP_READER_USERNAME` and `APP_READER_PASSWORD` (12+ chars) configured in local `.env`, `clinic-reader` logged in (`200`), loaded read-only dashboard views with write forms hidden, returned `403` on CSRF-authenticated `POST /api/pets`, and redirected to `/login.html` on `401` after session invalidation.
- **Known behavior / limitation:** Unauthenticated `GET /` redirects to `/tasks` (`TaskController` from earlier weeks), whereas Clinic Desk's entry point is `/login.html` (and `/index.html`).

## 5. Release decision

**Automated verification: PASS.**  
**Browser acceptance & DEF-01 verification: PASS.**  
**Week 16 submission readiness: READY.**

