# Clinic Desk Week 17 — Deployment & Setup Guide

## 1. Prerequisites
- **Java:** JDK 17 (`java -version`)
- **Build tool:** Included Maven Wrapper (`./mvnw` on Linux/macOS, `.\mvnw.cmd` on Windows)
- **Database:** MySQL 8.x (`mysql` CLI available for maintainer schema installation)

## 2. Environment Configuration
Copy `.env.example` to `.env` (never commit `.env` or real secrets):

| Variable | Purpose | Example / Default |
|---|---|---|
| `DB_URL` | Release MySQL JDBC URL | `jdbc:mysql://localhost:3306/webdev2_week17_release` |
| `DB_USERNAME` | Least-privilege runtime DB user | `clinic_release` |
| `DB_PASSWORD` | Runtime DB user password | *(set locally / secret store)* |
| `APP_READER_USERNAME` | Provisioned `READER` username | `clinic-reader` |
| `APP_READER_PASSWORD` | `READER` password (>= 12 chars) | *(set locally / secret store)* |
| `APP_MANAGER_USERNAME` | Provisioned `MANAGER` username | `clinic-manager` |
| `APP_MANAGER_PASSWORD` | `MANAGER` password (>= 12 chars) | *(set locally / secret store)* |
| `SPRING_PROFILES_ACTIVE` | Active Spring profile | `release` |
| `SESSION_COOKIE_SECURE` | `true` behind HTTPS, `false` on local HTTP | `false` |
| `FORWARD_HEADERS_STRATEGY` | Proxy header handling (`none` or `framework`) | `none` |

## 3. Schema Installation & Least-Privilege Runtime User (Maintainer Step)
Schema changes are owned and applied by a maintainer **before** starting the application. The runtime user must **not** have `ALTER`, `DROP`, or `CREATE` privileges.

1. As MySQL `root` / DBA, create the release database and least-privilege user:
   ```sql
   CREATE DATABASE IF NOT EXISTS webdev2_week17_release;
   CREATE USER IF NOT EXISTS 'clinic_release'@'localhost' IDENTIFIED BY '<strong-password>';
   GRANT SELECT, INSERT, UPDATE, DELETE ON webdev2_week17_release.* TO 'clinic_release'@'localhost';
   FLUSH PRIVILEGES;
   ```
2. Import the reviewed schema in order:
   ```bash
   mysql -u root -p webdev2_week17_release < docs/week17/schema.sql
   ```
3. On startup, `application-release.properties` sets `spring.jpa.hibernate.ddl-auto=validate` so Hibernate verifies the schema without modifying DDL.

## 4. Build & Packaged Startup
1. Build and run unit/API tests:
   - Linux/macOS: `./mvnw clean verify`
   - Windows PowerShell: `.\mvnw.cmd --batch-mode --no-transfer-progress clean verify`
   - Generated artifact: `target/tasktracker-0.0.1-SNAPSHOT.jar`
2. Load environment variables (do not print secrets) and start the packaged JAR with the `release` profile:
   ```powershell
   Get-Content .env | ForEach-Object {
     if ($_ -match '^\s*([^#=]+?)=(.*)$') {
       [Environment]::SetEnvironmentVariable($matches[1].Trim(), $matches[2].Trim(), 'Process')
     }
   }
   java -jar target\tasktracker-0.0.1-SNAPSHOT.jar --spring.profiles.active=release
   ```

## 5. Account Provisioning & Smoke Verification
- `SecurityAccountProvisioner` runs at startup, provisioning `APP_READER_*` (`READER`) and `APP_MANAGER_*` (`MANAGER`) if missing and enforcing >= 12-character passwords.
- Verify startup and DB connectivity:
  - `GET http://localhost:8080/api/health` -> `200 {"status":"UP","database":"UP"}`
  - `GET http://localhost:8080/api/pets` (anonymous) -> `401 {"status":401,"message":"Sign in is required."}`
  - Open `http://localhost:8080/login.html` in a browser.

## 6. Troubleshooting
- **Schema validation failure on startup:** Ensure `docs/week17/schema.sql` was imported into the target database before starting `--spring.profiles.active=release`.
- **Provisioner startup error:** Both `APP_*_USERNAME` and `APP_*_PASSWORD` must be set together with passwords of at least 12 characters.
- **MySQL trigger integration test `Error 1419`:** On MySQL 8.0 with binary logging enabled, a DBA must run `SET GLOBAL log_bin_trust_function_creators = 1;` so the non-`SUPER` test user can create the temporary rollback trigger.
