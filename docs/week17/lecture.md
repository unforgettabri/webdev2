# Week 17 Lecture Notes — Deployment, Configuration & Release Analysis

## 1. Deployment Topology & Origin/Cookie Decisions
Clinic Desk packages the Spring Boot backend and vanilla HTML/CSS/JS frontend (`src/main/resources/static/`) into a single executable JAR (`target/tasktracker-0.0.1-SNAPSHOT.jar`). Serving static assets and `/api/**` from the same origin avoids cross-origin CORS complexity and lets session cookies (`JSESSIONID`) and CSRF tokens (`X-CSRF-TOKEN`) work cleanly without wildcard CORS rules.

Session cookies use `HttpOnly=true` and `SameSite=Strict`, with `SESSION_COOKIE_SECURE` configurable (`false` on local HTTP rehearsal, `true` behind HTTPS). In `application-release.properties`, `server.forward-headers-strategy` defaults to `none` (`FORWARD_HEADERS_STRATEGY`) so arbitrary `X-Forwarded-*` headers are not blindly trusted unless explicitly configured behind a trusted TLS-terminating reverse proxy.

## 2. Configuration & Database Release Strategy
- **Schema ownership vs. runtime:** Instead of relying on `spring.jpa.hibernate.ddl-auto=update` in production, a maintainer installs the reviewed DDL (`docs/week17/schema.sql`) ahead of startup. The `release` profile sets `spring.jpa.hibernate.ddl-auto=validate` and runs with a least-privilege MySQL user (`clinic_release`) granted only `SELECT, INSERT, UPDATE, DELETE` (no `ALTER`, `DROP`, or `CREATE`).
- **Secret handling:** `.env.example` documents variable names and placeholders only; actual credentials live in `.env` (gitignored) or deployment secret stores. `SecurityAccountProvisioner` requires explicit `APP_READER_*` and `APP_MANAGER_*` values with >= 12-character passwords.
- **Health check:** `GET /api/health` executes `SELECT 1` via `JdbcTemplate` and returns `200 {"status":"UP","database":"UP"}` (or `503` `DOWN`) without exposing actuator internals, stack traces, or credentials.

## 3. Release UAT Finding
During the clean-database rehearsal, importing the initial `mysqldump --compact` export of `docs/week17/schema.sql` into a fresh `webdev2_week17_release` database failed with MySQL `ERROR 1824` (`Failed to open the referenced table 'clinic_veterinarians'`) because tables were dumped alphabetically without `SET FOREIGN_KEY_CHECKS=0`. Prepending `SET FOREIGN_KEY_CHECKS=0;` and appending `SET FOREIGN_KEY_CHECKS=1;` resolved the clean import, after which `ddl-auto=validate` and all 6 release UAT scenarios passed.

## 4. Recovery & Limitations
- **Rehearsal scope:** Remote cloud hosting was not provisioned; a full local packaged-JAR rehearsal (`java -jar ... --spring.profiles.active=release`) was executed against a clean disposable MySQL 8.0 database (`webdev2_week17_release`).
- **Recovery procedure:** Logical backups are taken with `mysqldump` and restored into a clean target database before restarting the JAR. Because HTTP sessions are stored in server memory, a JAR restart invalidates active sessions (`401` -> `/login.html` redirect) while persisted MySQL records remain intact (verified in Scenario 6).
- **Known route limitation:** Unauthenticated `GET /` redirects to legacy `/tasks` (`TaskController`), while Clinic Desk's entry point is `/login.html` / `/index.html`.
