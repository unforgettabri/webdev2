# WEBDEV2 Week 15 Submission Report

**Project:** Clinic Desk — Veterinary Clinic Management System  
**Branch:** `week15`  
**Repository:** https://github.com/unforgettabri/webdev2  
**Topic:** Authentication and Authorization

## 1. Overview

Week 15 implements session-based authentication and role-based authorization for the Clinic Desk application. The application distinguishes between two roles:

- **READER** — may view clinic records.
- **MANAGER** — may view and manage clinic records.

Authentication is handled by Spring Security. Protected API routes require a signed-in user, while method-level authorization limits write operations to MANAGER accounts.

## 2. Implemented security controls

| Control | Implementation |
|---|---|
| Authentication | JSON login endpoint at `POST /api/auth/login` |
| Current session identity | `GET /api/auth/me` |
| Password storage | BCrypt password encoder |
| Session persistence | Server-side HTTP session and `JSESSIONID` |
| Authorization | READER/MANAGER authorities and method-level `@PreAuthorize` checks |
| CSRF protection | Session-backed token repository; `X-CSRF-TOKEN` header |
| Logout | `POST /api/auth/logout`; session invalidation |
| API error responses | JSON 401 and 403 responses |
| Session cookie settings | HttpOnly, SameSite Strict, configurable Secure flag |
| Database configuration | Environment-provided database credentials and restricted runtime account |

## 3. Automated build verification

The following command was run on the `week15` branch:

```bash
./mvnw clean test
```

**Observed result:** BUILD SUCCESS  
**Tests run:** 5  
**Failures:** 0  
**Errors:** 0  
**Skipped:** 0

Scope note: the five passing tests are the existing application-context and Week 9 relationship tests. They confirm the project compiles and the existing test suite passes, but they are not Week 15 authentication/authorization integration tests.

## 4. Manual security verification status

| Scenario | Observed result |
|---|---|
| Anonymous request to `GET /api/pets` | HTTP 401 |
| CSRF token retrieval | HTTP 200 |
| Valid MANAGER login | HTTP 200; MANAGER role returned |
| MANAGER current-user endpoint | HTTP 200 |
| Invalid MANAGER password | HTTP 401 |
| READER login | HTTP 401; unresolved configuration/credential issue |

READER read access, READER write denial, MANAGER write access, CSRF rejection, and logout invalidation have not been verified. The READER environment variables were absent in the terminal used during the latest troubleshooting, so a valid READER login could not be established.

## 5. Security notes

- Do not store plaintext passwords in source control.
- Do not commit `.env` files, passwords, session cookies, or CSRF token values.
- Use a dedicated runtime database account rather than MySQL root.
- The runtime database account is intended to have SELECT, INSERT, UPDATE, and DELETE permissions only.
- Capture evidence only from actual application behavior. Do not use mockups or fabricated screenshots as test evidence.

## 6. Submission limitations

The implementation and documentation are present in the repository, and the Maven build passed. However, the complete manual security test set and genuine screenshots have not been completed. In particular, the READER account setup must be corrected before the remaining role-boundary tests can be honestly marked as passed.

## 7. Key project files

- `src/main/java/com/example/tasktracker/week9/capstone/security/SecurityConfiguration.java`
- `src/main/java/com/example/tasktracker/week9/capstone/security/AuthApiController.java`
- `src/main/java/com/example/tasktracker/week9/capstone/security/SecurityUser.java`
- `src/main/java/com/example/tasktracker/week9/capstone/security/ClinicUserDetailsService.java`
- `src/main/java/com/example/tasktracker/week9/capstone/security/SecurityAccountProvisioner.java`
- `docs/week15/lecture.md`
- `docs/week15/security_tests.md`
- `docs/week15/checkpoint.md`
- `docs/week15/evidence/README.md`
