# Clinic Desk — Veterinary Clinic Management System

Spring Boot + MySQL clinic application. Week 13 adds a vanilla HTML/CSS/JavaScript browser interface to the existing Pet REST API.

## Stack
Java 17 · Spring Boot · Spring MVC · Spring Data JPA · Jakarta Validation · MySQL 8.4 · Vanilla HTML/CSS/JS.

## Local setup
1. Copy `.env.example` to `.env` and replace the placeholder password.
2. Start MySQL: `docker compose up -d db`.
3. Set the same DB values in the terminal running Spring:
   - PowerShell: `$env:DB_URL="jdbc:mysql://localhost:3306/webdev2_lab7"; $env:DB_USERNAME="root"; $env:DB_PASSWORD="your-local-password"`
   - Bash: `export DB_URL=jdbc:mysql://localhost:3306/webdev2_lab7 DB_USERNAME=root DB_PASSWORD=your-local-password`
4. Run `./mvnw spring-boot:run` (Windows: `.mvnw.cmd spring-boot:run`).
5. Open `http://localhost:8080/`; API: `http://localhost:8080/api/pets`.

Spring Boot serves `src/main/resources/static`, so browser and API share one origin; no separate CORS configuration is required.

## Tests
Run `./mvnw test` (Windows: `.mvnw.cmd test`). Compare browser records with `GET /api/pets/{id}` and the MySQL `clinic_pets` table.

## Week 15 security setup
1. Create a dedicated MySQL runtime account using the reviewed statements in `docs/week15/provision-db-user.sql`. Do not use root for the application connection.
2. Copy `.env.example` to a local environment file and set DB_USERNAME / DB_PASSWORD plus APP_READER_USERNAME / APP_READER_PASSWORD and APP_MANAGER_USERNAME / APP_MANAGER_PASSWORD. The app's startup provisioner creates missing fictional test accounts with BCrypt hashes; existing accounts are not overwritten.
3. Export those variables into the shell before starting Spring Boot. PowerShell example:
   `$env:DB_USERNAME="clinic_app"; $env:DB_PASSWORD="your-local-db-password"; $env:APP_READER_USERNAME="clinic-reader"; $env:APP_READER_PASSWORD="your-reader-password"; $env:APP_MANAGER_USERNAME="clinic-manager"; $env:APP_MANAGER_PASSWORD="your-manager-password"`
4. Start with `./mvnw spring-boot:run`, open `/login.html`, and sign in. For HTTPS deployment set `SESSION_COOKIE_SECURE=true`.
5. Execute the matrix in `docs/week15/security_tests.md` and save sanitized evidence under `docs/week15/evidence/`.

Do not commit `.env`, passwords, session cookies, CSRF tokens, or real patient data. Database credentials are environment-based and Hibernate bind-value logging is disabled. If a previously committed password was real or reused, rotate it.
