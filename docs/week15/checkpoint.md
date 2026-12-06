# Week 15 Checkpoint

## Setup and fictional test accounts

Use a local environment file that is not committed:

- APP_READER_USERNAME and APP_READER_PASSWORD
- APP_MANAGER_USERNAME and APP_MANAGER_PASSWORD

Both passwords must be at least 12 characters. The startup provisioner creates a user only when that username does not already exist; it stores a BCrypt hash and never resets an existing password. Do not place credentials in Git, screenshots, or shared documentation.

Configure a dedicated MySQL application account with only the required privileges on the clinic schema (SELECT, INSERT, UPDATE, DELETE, and schema migration privileges only during local development). Do not use root for the application runtime.

## API contract

- GET /api/auth/csrf returns headerName and token.
- POST /api/auth/login accepts { "username": "...", "password": "..." } and returns username plus authorities; invalid credentials return 401.
- GET /api/auth/me returns the current username and roles.
- POST /api/auth/logout invalidates the session and returns 204.
- All existing /api/** clinic routes require an authenticated session.
- READER may read clinic resources; MANAGER may read and mutate.
- Mutating requests require the current X-CSRF-TOKEN value.

## Defects and verification

The eight required security scenarios are listed in security_tests.md and remain pending until executed against the running application. Preserve the existing Week 14 CRUD and appointment transaction behavior.

## INFOMAN1 access-control cross-reference

The same principle applies to database coursework: grant only the privileges required by a role, and enforce access at the database/application boundary rather than relying on a hidden interface control. MySQL grants are separate from application-level READER and MANAGER roles.
