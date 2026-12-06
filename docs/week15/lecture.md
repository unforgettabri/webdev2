# Week 15 — Authentication and Authorization

## Security boundary

Authentication establishes the staff identity; authorization decides which operations that identity may perform. The browser hides controls that the current role cannot use, but Spring Security and method-level checks enforce the same policy for direct API requests.

## Permission matrix

| Capability | READER | MANAGER |
|---|---:|---:|
| View pets, owners, veterinarians, appointments | Allow | Allow |
| Create, update, or delete pets and owners | Deny | Allow |
| Book appointments | Deny | Allow |
| View current signed-in identity | Allow | Allow |

This application has shared clinic records rather than per-user records, so the current milestone uses role checks instead of assigning individual record ownership.

## Session and password design

The application uses Spring Security server-side HTTP sessions. Successful login stores the authenticated SecurityContext in the HTTP session; the browser receives the session cookie, which is HttpOnly by the servlet container. Logout is a CSRF-protected POST that invalidates the session. Passwords are encoded with BCrypt through Spring's PasswordEncoder; only the hash is stored. No password or session identifier is returned by an API.

Fictional local accounts are provisioned from environment variables at startup. Set APP_READER_USERNAME / APP_READER_PASSWORD and APP_MANAGER_USERNAME / APP_MANAGER_PASSWORD locally; passwords must be at least 12 characters. Existing usernames are not overwritten. Never commit a .env file or real credentials.

## CSRF, CORS, and cookies

CSRF protection remains enabled using Spring Security's HttpSessionCsrfTokenRepository and the X-CSRF-TOKEN request header. The browser obtains a token from GET /api/auth/csrf and sends it with POST, PUT, PATCH, and DELETE requests. Fetch uses same-origin credentials. Login obtains a token before authentication and requests a fresh token after login. Logout also requires a valid token.

CORS is not authentication. The interface and API are served from the same origin, so this application does not need permissive cross-origin credential settings. For HTTPS deployment set SESSION_COOKIE_SECURE=true (or the servlet secure-cookie setting in the deployment environment); SameSite is configured as Strict.

## Configuration walkthrough

- PasswordEncoder provides BCrypt hashing.
- ClinicUserDetailsService loads the stored username, hash, enabled state, and role authority.
- AuthenticationManager validates login credentials.
- SecurityContextRepository persists authenticated identity in the HTTP session.
- SecurityFilterChain permits the login page, static assets, CSRF bootstrap, and login endpoint; all other /api/** routes require authentication.
- Method security with @PreAuthorize distinguishes READER read access from MANAGER mutation access.
- API authentication and authorization failures return JSON 401 and 403 responses rather than redirecting fetch requests to an HTML login page.

The database connection user is separate from application roles. Configure a least-privilege MySQL account for the application; database grants do not replace application authorization.
