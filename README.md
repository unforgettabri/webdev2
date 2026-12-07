# Clinic Desk — Veterinary Clinic Management System

Spring Boot + MySQL clinic application with a vanilla HTML/CSS/JavaScript browser interface.

## Stack
Java 17 · Spring Boot · Spring MVC · Spring Data JPA · Jakarta Validation · MySQL 8.4 · Vanilla HTML/CSS/JS.

## Local setup
1. Copy `.env.example` to `.env` and replace the placeholder values.
2. Start MySQL: `docker compose up -d db`.
3. Configure the dedicated runtime database account using `docs/week15/provision-db-user.sql`. Do not use MySQL root for the application connection.
4. Export `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` into the shell running Spring Boot. Also configure `APP_READER_USERNAME`, `APP_READER_PASSWORD`, `APP_MANAGER_USERNAME`, and `APP_MANAGER_PASSWORD`.
5. Run `./mvnw spring-boot:run` (Windows: `.mvnw.cmd spring-boot:run`).
6. Open `http://localhost:8080/`; sign in at `/login.html`.

Spring Boot serves the static browser interface and API from one origin. For HTTPS deployment set `SESSION_COOKIE_SECURE=true`.

## Tests
Run `./mvnw clean test` (Windows: `.mvnw.cmd clean test`). Record the actual test results; do not treat older Week 9 tests as Week 15 security coverage.

## Week 15 verification
Follow `docs/week15/security_tests.md` and save sanitized evidence under `docs/week15/evidence/`. The account provisioner creates missing fictional test accounts with BCrypt hashes; it does not overwrite existing accounts or reset their passwords.

Do not commit `.env`, passwords, session cookies, CSRF tokens, database credentials, or real patient data. If any credential or session cookie was previously committed or exposed, rotate/invalidate it.
