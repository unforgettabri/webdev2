
# WEBDEV2 Week 15 Lecture Notes — Authentication and Authorization

**Project:** Clinic Desk  
**Repository:** [unforgettabri/webdev2](https://github.com/unforgettabri/webdev2)  
**Branch:** `week15`

## 1. Permission Matrix and Role Boundary

Authentication verifies the identity of a user, while authorization determines which actions that user is allowed to perform.

Clinic Desk uses two application roles: `READER` and `MANAGER`.

| Action / Endpoint | Anonymous | READER | MANAGER |
|---|---|---|---|
| `GET /api/auth/csrf` | Allowed | Allowed | Allowed |
| `POST /api/auth/login` | Allowed | Allowed | Allowed |
| `GET /api/auth/me` | 401 | Allowed | Allowed |
| `GET /api/pets` | 401 | 200 | 200 |
| `GET /api/owners` | 401 | 200 | 200 |
| `GET /api/pets/{id}` | 401 | 200 | 200 |
| `GET /api/owners/{id}` | 401 | 200 | 200 |
| Create, update, or delete pets | 401 | 403 | Allowed |
| Create, update, or delete owners | 401 | 403 | Allowed |

The application uses Spring Security's `SecurityFilterChain` to require authentication for protected API routes. Method-level authorization through `@PreAuthorize` enforces the role requirements on individual controller methods.

A READER account can access clinic records but cannot perform write operations. A MANAGER account has permission to read and modify records.

Hiding buttons or forms in the user interface is not sufficient security by itself. The backend also checks permissions, preventing users from bypassing restrictions by manually sending API requests.

## 2. Session Authentication and Password Handling

Clinic Desk uses Spring Security's server-side HTTP session authentication.

The login endpoint is:

`POST /api/auth/login`

It accepts a JSON request containing a username and password. If the credentials are valid, Spring Security creates an authenticated SecurityContext and saves it in the HTTP session.

The session is maintained through the `JSESSIONID` cookie.

The application uses the following security measures:

- `HttpSessionSecurityContextRepository` stores authenticated user information in the session.
- `BCryptPasswordEncoder` hashes passwords before they are stored.
- Passwords are never returned through the authentication API.
- The current-user endpoint returns the authenticated username and roles.
- Logout invalidates the HTTP session and removes the session cookie.

The `SecurityUser` entity stores the username, email, password hash, role, enabled status, and account creation timestamp.

The application does not store plaintext passwords in the database.

## 3. CSRF, CORS, Session, and Database Configuration

Cross-Site Request Forgery (CSRF) protection is enabled through Spring Security.

Clinic Desk uses `HttpSessionCsrfTokenRepository` to store CSRF tokens in the session. The expected request header is:

`X-CSRF-TOKEN`

The frontend obtains a token through:

`GET /api/auth/csrf`

The returned token must accompany state-changing requests, including:

- POST
- PUT
- PATCH
- DELETE

A request without a valid CSRF token is rejected by Spring Security.

CORS and CSRF serve different purposes. CORS controls which browser origins may access resources, while CSRF protection helps prevent unauthorized requests made using an authenticated session. CORS does not replace authentication or authorization.

The application also configures session cookie protections through `application.properties`:

```properties
server.servlet.session.cookie.http-only=true
server.servlet.session.cookie.same-site=strict
server.servlet.session.cookie.secure=${SESSION_COOKIE_SECURE:false}
```

The MySQL connection uses the `clinic_app` database account and the `webdev2_lab7` database. Database credentials are supplied through environment variables instead of being hardcoded into application source files.

## 4. Security Configuration Walkthrough

The main security implementation is located in:

`src/main/java/com/example/tasktracker/week9/capstone/security/`

Important classes include:

| File | Responsibility |
|---|---|
| `SecurityConfiguration.java` | Defines the security filter chain, CSRF, session handling, and endpoint access rules |
| `AuthApiController.java` | Handles CSRF token retrieval, login, and current-user information |
| `SecurityUser.java` | Represents application user accounts |
| `SecurityUserRepository.java` | Retrieves stored user accounts |
| `ClinicUserDetailsService.java` | Loads user details for Spring Security authentication |
| `SecurityAccountProvisioner.java` | Creates configured READER and MANAGER accounts |
 
The `PasswordEncoder` bean uses BCrypt for password hashing.

The `AuthenticationManager` verifies login credentials. After successful authentication, the controller creates a SecurityContext and saves it through the session-based repository.

The security filter chain:

1. Permits public authentication resources, including the CSRF endpoint and login endpoint.
2. Requires authentication for protected `/api/**` routes.
3. Enforces CSRF protection for state-changing requests.
4. Returns JSON `401 Unauthorized` responses for unauthenticated API requests.
5. Returns JSON `403 Forbidden` responses when access is denied.
6. Invalidates the session during logout.

Method-level authorization distinguishes READER access from MANAGER access.

This creates separate security boundaries for authentication, authorization, session management, and database access.