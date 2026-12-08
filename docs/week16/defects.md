# Week 16 Defect Log

A defect is marked **verified** only after reproduction and retest against the running branch. Static observations and unresolved Week 15 issues are not presented as completed fixes.

## DEF-01 — READER account credential/configuration mismatch

- **Reproduction recorded in Week 15:** the application process had an empty `APP_READER_USERNAME` and no configured `APP_READER_PASSWORD`; READER login returned 401. The database row being enabled did not prove that the submitted password matched its stored BCrypt hash.
- **Expected:** a correctly configured READER account can authenticate and receive READER authority.
- **Actual:** the attempted READER login returned 401.
- **Root cause:** the provisioner returns without creating an account when both environment values are absent. It also creates only missing accounts; it does not reset an existing account's password.
- **Responsible layer:** environment/release configuration and account provisioning, not frontend presentation.
- **Repair decision:** configure the READER credentials in the application process and reconcile an existing account's password deliberately using a secure administrative process. Do not hardcode credentials or silently overwrite account passwords on every startup.
- **Changed file/commit:** no Week 16 production-code change was required; configuration repair applied via local `.env` (`APP_READER_USERNAME` and 12+ char `APP_READER_PASSWORD`).
- **Retest (2026-12-08 — VERIFIED):**
  - Signed in as `clinic-reader` on `/login.html` → redirected to `/index.html` with `#signedInAs` showing `clinic-reader · READER` and write forms/actions hidden (`evidence/UAT-07-access-session.png`).
  - Verified live `POST /api/auth/login` (`200`) and CSRF-authenticated `POST /api/pets` with `X-CSRF-TOKEN` (`403` JSON: `"You do not have permission to perform this action."`).
  - Invalidated session and triggered `#refresh` → `401` redirected to `/login.html`.

## Observed behavior note (non-blocking)

- **Root `/` route:** Navigating to `http://localhost:8080/` redirects to `/tasks` (legacy `TaskController` mapping from earlier weeks) rather than `/login.html`. Clinic Desk's login and dashboard are served at `/login.html` and `/index.html`. Preserved as-is to avoid breaking Week 3/4 `/tasks` behavior.

## Risk review (not counted as defects)

| Risk | Why it matters | Verification |
|---|---|---|
| Duplicate pet name | Concurrent requests can race beyond the pre-check; database uniqueness must be the final guard if uniqueness is a schema requirement | API conflict and MySQL constraint review |
| Appointment multi-write | Appointment insert and veterinarian count update must commit/rollback together | Dedicated MySQL trigger integration tests |
| Session expiry | UI should redirect to login on protected API 401 | Browser UAT-07 |
| Delete policy | Referenced pets/owners must not be removed in violation of history/foreign keys | API + MySQL + browser UAT-05 |

No additional defect is invented to satisfy a numeric target. Newly discovered defects must be added with reproduction, expected/actual result, root cause, responsible file/commit and retest result.
