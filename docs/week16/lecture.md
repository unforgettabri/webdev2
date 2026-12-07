# WEBDEV2 Week 16 — Test Strategy and Engineering Decisions

**Project:** Clinic Desk — Veterinary Clinic Management System  
**Branch:** `week16`  
**Release-candidate focus:** feature integration, repeatable tests, transaction correctness, authentication and authorization

## 1. Test strategy by layer

The application has different failure boundaries, so one test style cannot establish every requirement.

| Layer | What it proves in Clinic Desk | What it cannot prove alone |
|---|---|---|
| Service unit test | Business decisions such as duplicate pet-name rejection, relationship assignment and deletion policy | SQL constraints, real persistence, HTTP binding or Spring Security filters |
| API/security test | HTTP status and JSON, validation, endpoint authorization, CSRF-aware requests and not-found behavior | MySQL-specific locking, triggers, engine behavior or cross-transaction durability |
| Database integration test | JPA mappings, MySQL constraints, SQL execution and transaction commit/rollback | Browser usability, keyboard access or responsive layout |
| Browser acceptance test | A person can complete a workflow through the real interface, including loading, errors and persistence after reload | Internal correctness of every SQL statement or every branch of service logic |

Mocks are appropriate for fast business-rule isolation, but a mocked repository cannot prove that a foreign key exists or that a transaction rolls back. H2 is useful for repeatable API tests and fast mapping checks, but MySQL-specific behavior must be verified against the same MySQL family used by the application. The MySQL test class is deliberately opt-in and refuses to run unless its target database has the dedicated `webdev2_week16_it_*` name.

## 2. Transaction boundary and false-positive risk

Appointment booking performs two related writes: it inserts an appointment and increments the veterinarian's appointment count. The service calls `saveAndFlush` for the appointment before flushing the veterinarian update. Both writes are inside the production `@Transactional` service method.

A common false-positive risk is annotating the test method with `@Transactional`. The test framework can wrap the service call in an outer transaction and roll it back at test completion. A test may then observe an empty table even if it never proved that the service's own transaction rolled back after a later write failed.

The MySQL integration test therefore has **no test-level `@Transactional` annotation**. It calls the Spring-managed service proxy, forces a MySQL trigger failure during the second write, waits for the proxied call to fail, and then queries both tables using independent auto-commit JDBC reads. The before/after counts must match. The successful case checks that both the appointment row and veterinarian count increment are committed.

## 3. Security test validity

API security tests load the real Spring Boot application and configured filter chain. They do not disable filters. The role-denial request supplies a valid CSRF token using Spring Security's test request post-processor, so a 403 demonstrates the READER role boundary rather than a missing-CSRF rejection. The five scenarios cover anonymous denial, READER write denial, MANAGER read success, validation failure and a missing-resource response.

## 4. Diagnosed defect and regression interpretation

Week 15 verification exposed a reproducible configuration risk: the READER account could not authenticate when `APP_READER_USERNAME` and `APP_READER_PASSWORD` were absent from the application process. The account provisioner intentionally does not create an account when both values are absent; a database row by itself does not establish that the supplied login password matches its BCrypt hash.

The correct repair is configuration, not weakening authentication: configure a dedicated READER username and a 12-character-or-longer password in the local environment, restart the application, then verify a real login and role boundary. The provisioner also does not overwrite an existing account, so a stale password must be reconciled deliberately rather than assuming restart will reset it. The Week 16 test source adds a valid-CSRF READER denial test, but its execution result must be taken from the actual Maven run.

No unrelated UI change is used to mask an API/security failure. Duplicate-name conflicts should remain a backend 409 response; validation errors should remain 400; missing records should remain 404.

## 5. Configuration and logging decisions

- Development credentials belong in an ignored local `.env` file; `.env.example` lists variable names and placeholder values only.
- Unit/API tests use the isolated H2 test profile and never inherit the personal development database URL.
- MySQL integration tests require explicit `MYSQL_IT_*` values and a dedicated disposable database name. The test refuses a nonmatching database name.
- Production/release deployments should set `SESSION_COOKIE_SECURE=true` behind HTTPS. Local HTTP development may keep it false.
- SQL bind logging remains disabled. Passwords, session cookies, CSRF tokens, Authorization headers and personal request bodies must never be logged.
- API clients receive stable, generic error messages; internal stack traces and database exception details stay in server-side diagnostics.
- A useful developer log should identify request/operation and exception category without exposing credentials or personal data.

## 6. Release decision

The source suite and browser checklist are included, but this document does not claim that tests were executed merely because source files exist. The actual Maven output and MySQL results belong in `test_report.md`. Browser scenarios remain pending until exercised against the running release candidate and captured as genuine evidence.
