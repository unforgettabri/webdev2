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

- [ ] Run `./mvnw clean test` on the actual `week16` branch and record counts.
- [ ] Execute MySQL integration tests against a dedicated disposable MySQL database.
- [ ] Capture real commit and rollback pre/post SQL state.
- [ ] Execute all eight browser acceptance scenarios.
- [ ] Verify READER login, read access, write denial and session expiry.
- [ ] Capture genuine screenshots for browser and terminal/database evidence.
- [ ] Check small viewport and keyboard navigation.
- [ ] Re-run regression tests after any defect repair.

## Configuration files

- `.env.example` contains variable names and placeholders, not credentials.
- `src/test/resources/application-test.properties` uses isolated in-memory H2 for fast tests.
- MySQL integration test uses explicit `MYSQL_IT_*` variables and a dedicated database name guard.
- Do not commit `.env`, passwords, session cookies, CSRF tokens or personal data.

## Evidence directory

See `evidence/README.md` for the required capture list and naming convention. No synthetic screenshots are included.

## Release decision

**Status: test-source and documentation checkpoint; not yet a verified feature-complete release.** The branch must pass the execution and evidence gates above before final submission.
