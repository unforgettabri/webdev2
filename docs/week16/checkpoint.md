# WEBDEV2 Week 16 Checkpoint

**Branch:** `week16`  
**Base:** `week15`  
**Project:** Clinic Desk

## Implemented in repository

- [x] Created `week16` from `week15`; previous branch remains unchanged.
- [x] Preserved cumulative Clinic Desk application source.
- [x] Added Mockito-based service test source (3 scenarios).
- [x] Added Spring Boot MockMvc API/security test source (5 scenarios).
- [x] Added opt-in MySQL transaction test source (commit + post-write rollback).
- [x] Added `lecture.md`, `test_matrix.md`, `test_report.md`, and `defects.md`.
- [x] Added environment and test-isolation rationale.
- [x] Test source does not disable the Spring Security filter chain.
- [x] API role-denial case supplies valid CSRF context.
- [x] MySQL transaction test avoids a test-level transaction and verifies state after service proxy completion.

## Not yet verified — do not mark complete

- [x] Run default Maven tests on `week16` via GitHub Actions: 13 passed, 0 failures/errors/skips (run 47849067026).
- [x] Execute MySQL integration tests against dedicated CI database `webdev2_week16_it_ci`: 2 passed, 0 failures/errors/skips.
- [x] Verify commit and post-write rollback through integration assertions after service transaction completion (CI run 47849067026).
- [x] Execute all eight browser acceptance scenarios (`UAT-01`..`UAT-08`, 2026-12-08).
- [x] Verify READER login, read access, write denial (`403` with `X-CSRF-TOKEN`) and session expiry (`401` redirect to `/login.html`).
- [x] Capture genuine screenshots for browser evidence (`docs/week16/evidence/UAT-01-login.png`..`UAT-08-transaction.png`) and record local MySQL/Maven outputs.
- [x] Check small viewport (`390x844`, zero horizontal overflow) and keyboard `Tab` navigation.
- [x] Verify local automated tests (`13/13` default + `2/2` `MySqlAppointmentTransactionIT` on MySQL 8.0.46).

## Configuration files

- `.env.example` contains variable names and placeholders, not credentials.
- `src/test/resources/application-test.properties` uses isolated in-memory H2 for fast tests.
- MySQL integration test uses explicit `MYSQL_IT_*` variables and a dedicated database name guard.
- Do not commit `.env`, passwords, session cookies, CSRF tokens or personal data.

## Evidence directory

Genuine browser UAT captures (`UAT-01-login.png` through `UAT-08-transaction.png`) are stored in `docs/week16/evidence/` alongside `evidence/README.md`.

## Release decision

**Status: READY FOR SUBMISSION.** Automated tests, real MySQL commit/rollback verification, DEF-01 READER/session verification, and all eight browser acceptance scenarios passed with recorded evidence.
