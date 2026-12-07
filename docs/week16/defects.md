# Week 16 Defect Log

A defect is marked **verified** only after reproduction and retest against the running branch. Static observations and unresolved Week 15 issues are not presented as completed fixes.

## DEF-01 — READER account credential/configuration mismatch

- **Reproduction recorded in Week 15:** the application process had an empty `APP_READER_USERNAME` and no configured `APP_READER_PASSWORD`; READER login returned 401. The database row being enabled did not prove that the submitted password matched its stored BCrypt hash.
- **Expected:** a correctly configured READER account can authenticate and receive READER authority.
- **Actual:** the attempted READER login returned 401.
- **Root cause:** the provisioner returns without creating an account when both environment values are absent. It also creates only missing accounts; it does not reset an existing account's password.
- **Responsible layer:** environment/release configuration and account provisioning, not frontend presentation.
- **Repair decision:** configure the READER credentials in the application process and reconcile an existing account's password deliberately using a secure administrative process. Do not hardcode credentials or silently overwrite account passwords on every startup.
- **Changed file/commit:** no Week 16 production-code change is claimed for this issue; configuration repair and actual READER retest remain pending.
- **Retest:** pending valid login, READER list access, and valid-CSRF READER write denial.

## Risk review (not counted as defects)

| Risk | Why it matters | Verification |
|---|---|---|
| Duplicate pet name | Concurrent requests can race beyond the pre-check; database uniqueness must be the final guard if uniqueness is a schema requirement | API conflict and MySQL constraint review |
| Appointment multi-write | Appointment insert and veterinarian count update must commit/rollback together | Dedicated MySQL trigger integration tests |
| Session expiry | UI should redirect to login on protected API 401 | Browser UAT-07 |
| Delete policy | Referenced pets/owners must not be removed in violation of history/foreign keys | API + MySQL + browser UAT-05 |

No additional defect is invented to satisfy a numeric target. Newly discovered defects must be added with reproduction, expected/actual result, root cause, responsible file/commit and retest result.
