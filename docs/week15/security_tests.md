# WEBDEV2 Week 15 Security Test Matrix

**Project:** Clinic Desk  
**Branch:** `week15`  
**Database:** MySQL 8.4  
**Application:** Spring Boot

Only requests actually observed in the current verification session are marked as verified. A successful manager login does not verify READER access.

| # | Scenario | Identity / Role | Expected | Actual |
|---|---|---|---|---|
| 1 | Anonymous protected API access | Anonymous | 401 | **PASS — 401** |
| 2 | Valid MANAGER login | clinic-manager / MANAGER | 200 | **PASS — 200** |
| 3 | Authenticated identity | MANAGER | 200 | **PASS — 200** |
| 4 | Invalid credentials | clinic-manager, incorrect password | 401 | **PASS — 401** |
| 5 | CSRF token retrieval | Anonymous | 200 with token | **PASS — 200** |
| 6 | Valid READER login | clinic-reader / READER | 200 | **FAIL — 401** |
| 7 | READER protected read | READER | 200 | **BLOCKED — login failed** |
| 8 | READER mutation denied | READER + valid CSRF | 403 | Not verified |
| 9 | MANAGER write operation | MANAGER + valid CSRF | 2xx | Not verified |
| 10 | Missing/invalid CSRF | Authenticated user | 403 | Not verified |
| 11 | Logout invalidates session | Authenticated user | 204, then 401 | Not verified |

## Observed request details

- `GET /api/pets` without authentication returned HTTP 401 with a JSON error.
- `GET /api/auth/csrf` returned HTTP 200 and the configured header name `X-CSRF-TOKEN`.
- `POST /api/auth/login` using the configured MANAGER test account returned HTTP 200 and `ROLE_MANAGER`.
- `GET /api/auth/me` after MANAGER login returned HTTP 200 and the authenticated identity.
- An incorrect MANAGER password returned HTTP 401.
- `POST /api/auth/login` using the configured READER test account returned HTTP 401. The READER role and enabled flag were present in the database, but the password/provisioning mismatch was not resolved during this verification. READER authorization tests therefore remain blocked.

## Security and evidence handling

Do not commit passwords, session cookies, CSRF token values, database credentials, or real personal data. Capture sanitized screenshots only after rerunning each scenario. Never represent a pending or failed test as passed.

Suggested evidence:
- `evidence/01-anonymous-401.png`
- `evidence/02-manager-login.png`
- `evidence/03-manager-auth-me.png`
- `evidence/04-invalid-login-401.png`
- `evidence/05-csrf-token-retrieval.png`
- `evidence/06-reader-login-result.png`
- Additional screenshots only after the corresponding tests genuinely pass.
