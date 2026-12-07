# WEBDEV2 Week 15 Checkpoint Report

**Project:** Clinic Desk  
**Repository:** https://github.com/unforgettabri/webdev2  
**Branch:** `week15`

## 1. Implementation

Clinic Desk uses Spring Security with server-side HTTP sessions, BCrypt password hashing, READER and MANAGER authorities, environment-based account provisioning, CSRF protection, and role checks on clinic API operations.

Account provisioning reads `APP_READER_USERNAME/PASSWORD` and `APP_MANAGER_USERNAME/PASSWORD`. It creates a user only when the configured username does not already exist; it does not reset an existing account's password. Provisioned passwords must be at least 12 characters and are encoded with BCrypt.

Database and application credentials must be supplied through local environment variables. Do not commit `.env`, passwords, cookies, CSRF tokens, or authentication data.

## 2. Verified results

The following were directly observed during the current manual verification:

| Test | Observed result |
|---|---|
| Anonymous `GET /api/pets` | HTTP 401 |
| `GET /api/auth/csrf` | HTTP 200 |
| Valid MANAGER login | HTTP 200; `ROLE_MANAGER` present |
| MANAGER `GET /api/auth/me` | HTTP 200 |
| Invalid MANAGER password | HTTP 401 |
| Valid READER login | HTTP 401 — unresolved |

The READER account exists and is enabled in the database, but the supplied credentials did not authenticate. READER read/write authorization has therefore not been verified. MANAGER write authorization, CSRF rejection, and logout invalidation also remain unverified.

## 3. Requirements and implementation map

| Requirement | Implementation |
|---|---|
| Authentication endpoints | `AuthApiController.java` |
| BCrypt password hashing | `SecurityConfiguration.java` |
| User account persistence | `SecurityUser.java`, `SecurityUserRepository.java` |
| Environment-based provisioning | `SecurityAccountProvisioner.java` |
| Session authentication | `SecurityContextRepository` |
| Role-based authorization | Method security on API controllers |
| CSRF protection | `HttpSessionCsrfTokenRepository` |
| Session cookie settings | `application.properties` |
| JSON API authentication errors | `SecurityConfiguration.java` |

## 4. Remaining work before submission

1. Resolve the READER credential/provisioning mismatch and verify READER login.
2. Verify READER reads succeed and restricted mutations return 403 with a valid CSRF token.
3. Verify MANAGER writes succeed with a valid CSRF token.
4. Verify missing/invalid CSRF tokens are rejected.
5. Verify logout invalidates the session.
6. Add or run automated Week 15 security tests.
7. Capture sanitized, genuine evidence for the completed scenarios.
8. Run `./mvnw clean test` and record the actual result.

## 5. Database least privilege

The runtime application account should receive only the DML permissions needed by the application. Schema creation and alteration should be performed separately by a database administrator or deployment account, not by the normal runtime account.
