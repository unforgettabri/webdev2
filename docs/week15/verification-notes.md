# Week 15 Verification Notes

## Build

Command:

```bash
./mvnw clean test
```

Latest observed result:

```text
Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

The tests executed were:
- `Week9RelationshipTest` — 4 tests
- `TasktrackerApplicationTests` — 1 test

These tests do not exercise the Week 15 login, session, CSRF, or role authorization flows.

## Observed manual checks

| Request | Result |
|---|---|
| Anonymous `GET /api/pets` | 401 |
| `GET /api/auth/csrf` | 200 |
| Valid MANAGER login | 200 |
| MANAGER `GET /api/auth/me` | 200 |
| Invalid MANAGER password | 401 |
| READER login | 401 |

## Current blocker

The latest shell check showed that both `APP_READER_USERNAME` and `APP_READER_PASSWORD` were unset in that shell. The account provisioner reads these environment variables when the application starts and creates an account only when the configured username does not already exist. It does not reset an existing account password.

No conclusion should be drawn about the stored READER password until the runtime configuration and existing database account have been checked.

## Evidence integrity

No screenshots are supplied by this report. Capture original screenshots from the running application and sanitize them before committing. Never expose passwords, `JSESSIONID`, CSRF token values, database credentials, or real personal information.
