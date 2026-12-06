
# WEBDEV2 Week 15 Checkpoint Report

**Project:** Clinic Desk  
**Repository:** https://github.com/unforgettabri/webdev2  
**Branch:** `week15`

## 1. Local Provisioning and Application Startup

Clinic Desk uses environment variables to configure its database connection and provision fictional application accounts.

The following environment variables are supported:

| Variable | Purpose |
|---|---|
| `DB_URL` | MySQL database connection URL |
| `DB_USERNAME` | Database username |
| `DB_PASSWORD` | Database password |
| `APP_READER_USERNAME` | Initial READER account username |
| `APP_READER_PASSWORD` | Initial READER account password |
| `APP_MANAGER_USERNAME` | Initial MANAGER account username |
| `APP_MANAGER_PASSWORD` | Initial MANAGER account password |

Passwords used for account provisioning must contain at least 12 characters.

The account provisioner creates an account only when the configured username does not already exist. Passwords are encoded using BCrypt before being stored.

### Startup Procedure

Start the MySQL container:

```bash
docker compose up -d db
```

Load the local environment variables:

```bash
set -a
source .env
set +a
```

If the database password is not already loaded:

```bash
read -rsp "Enter clinic_app database password: " DB_PASSWORD
echo
export DB_PASSWORD
```

Configure the READER account:

```bash
export APP_READER_USERNAME=clinic-reader

read -rsp "Set reader password (12+ characters): " APP_READER_PASSWORD
echo
export APP_READER_PASSWORD
```

Start the Spring Boot application:

```bash
mvn spring-boot:run
```

Do not commit `.env` files, passwords, session cookies, or authentication tokens.

## 2. Requirements and Evidence Map

| Requirement | Implementation | Evidence |
|---|---|---|
| Authentication | `AuthApiController.java` | Successful login response |
| Password hashing | `SecurityConfiguration.java` using BCrypt | Stored password hash |
| User account management | `SecurityUser.java`, `SecurityUserRepository.java` | Database user records |
| Account provisioning | `SecurityAccountProvisioner.java` | Application startup |
| Session authentication | `SecurityContextRepository` | Successful `/api/auth/me` request |
| Role-based authorization | `@PreAuthorize` in API controllers | READER mutation denied |
| CSRF protection | `HttpSessionCsrfTokenRepository` | CSRF token retrieval and protected requests |
| Secure session cookies | `application.properties` | Cookie configuration |
| API error handling | `SecurityConfiguration.java` | JSON 401 and 403 responses |

## 3. API Changes

The following authentication endpoints were introduced:

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/auth/csrf` | Retrieves the CSRF header name and token |
| POST | `/api/auth/login` | Authenticates a user |
| GET | `/api/auth/me` | Retrieves the current authenticated user's information |
| POST | `/api/auth/logout` | Ends the authenticated session |

Existing clinic API endpoints are protected by Spring Security.

### Pet Endpoints

- READER: permitted to view pet records.
- MANAGER: permitted to view, create, update, and delete pet records.

### Owner Endpoints

- READER: permitted to view owner records.
- MANAGER: permitted to view, create, update, and delete owner records.

State-changing requests require a valid CSRF token.

## 4. Defects Fixed and Implementation Notes

During implementation, several issues were addressed:

1. **Missing account creation timestamp:** The `created_at` field was added to the `SecurityUser` entity using Hibernate's `@CreationTimestamp`.
2. **Missing email field:** The required email column was added to the user entity, with a generated local email value for provisioned usernames that do not contain an email address.
3. **Database authentication:** The application startup configuration was corrected to load and export the database credentials before launching Spring Boot.
4. **Account provisioning:** The READER account was recreated through the application's environment-based provisioning process.
5. **Authorization verification:** A valid READER session was tested against protected read and delete endpoints.

The READER account successfully accessed both pet and owner records but received HTTP 403 when attempting a restricted delete operation.

## 5. Security Test Summary

The following behaviors were verified:

- Successful READER login.
- Successful retrieval of the authenticated user's identity.
- Successful READER access to `/api/pets`.
- Successful READER access to `/api/owners`.
- Rejection of a READER delete request with HTTP 403.

Additional scenarios, including MANAGER write access, invalid credentials, missing CSRF tokens, anonymous access, and logout invalidation, should be documented after execution.

## 6. INFOMAN1 Cross-Reference

The Week 15 security implementation also demonstrates the principle of least privilege, which is relevant to database access control in INFOMAN1.

Application roles and database privileges are separate security layers:

- Application authorization controls which authenticated users can perform operations.
- Database privileges control which operations the application database account can execute.
- Credentials should be kept outside committed source code.
- Access should be granted only when required.

Both application-level and database-level access controls contribute to a more secure system.

## 7. Change Log

1. Added Spring Security authentication using server-side HTTP sessions.
2. Implemented BCrypt password hashing.
3. Added READER and MANAGER application roles.
4. Added environment-based account provisioning.
5. Implemented CSRF token retrieval and request validation.
6. Protected pet and owner API operations using method-level authorization.
7. Added JSON responses for unauthorized and forbidden API requests.
8. Added secure session cookie configuration.
9. Created Week 15 security documentation and test records.