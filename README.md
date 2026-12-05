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

## Security
Do not commit `.env`, passwords, tokens, or real patient data. Database credentials are environment-based and Hibernate bind-value logging is disabled. If a previously committed password was real or reused, rotate it.
