# Clinic Desk REST API — Week 17 Release

Base URL: `/api` (served from the same origin as the static frontend). All responses use DTOs, never JPA entity graphs.

## Authentication & CSRF

- **Session mechanism:** Spring Security session cookie (`JSESSIONID`, `HttpOnly`, `SameSite=Strict`, `Secure` controlled by `SESSION_COOKIE_SECURE`).
- **CSRF protection:** `HttpSessionCsrfTokenRepository` expecting header `X-CSRF-TOKEN` on all state-changing requests (`POST`, `PUT`, `PATCH`, `DELETE`).
- **Role access:**
  - `GET /api/**` (Pets, Owners, Appointments, Veterinarians): authenticated `READER` or `MANAGER`
  - `POST`, `PUT`, `PATCH`, `DELETE` on `/api/pets/**`, `/api/owners/**`, `/api/appointments`: `MANAGER` only (`403` for `READER` even with valid CSRF)

| Method | Path | Auth / CSRF | Body | Success / Errors |
|---|---|---|---|---|
| GET | `/api/auth/csrf` | Public | — | `200` `{"headerName":"X-CSRF-TOKEN","token":"..."}` |
| POST | `/api/auth/login` | Public + CSRF | `{"username","password"}` | `200` `{"username","roles"}`; `401` invalid credentials |
| GET | `/api/auth/me` | Authenticated | — | `200` `{"username","roles"}`; `401` unauthenticated |
| POST | `/api/auth/logout` | Authenticated + CSRF | — | `204` empty body (invalidates session & `JSESSIONID`) |

## Health Check

| Method | Path | Auth | Success / Errors |
|---|---|---|---|
| GET | `/api/health` | Public | `200` `{"status":"UP","database":"UP"}`; `503` `{"status":"DOWN","database":"DOWN"}` |

## Pets (`/api/pets`)

| Method | Path | Role | Body / Query | Success |
|---|---|---|---|---|
| GET | `/api/pets` | `READER`, `MANAGER` | `page`, `size`, `sort`, `direction`, optional `species` | `200` Page of Pet DTOs |
| GET | `/api/pets/{id}` | `READER`, `MANAGER` | — | `200` Pet DTO |
| POST | `/api/pets` | `MANAGER` + CSRF | `name`, `species`, `age`, `ownerId` | `201` DTO + `Location` header |
| PUT | `/api/pets/{id}` | `MANAGER` + CSRF | Complete `name`, `species`, `age`, `ownerId` | `200` DTO |
| PATCH | `/api/pets/{id}` | `MANAGER` + CSRF | One or more of `name`, `species`, `age`, `ownerId` | `200` DTO |
| DELETE | `/api/pets/{id}` | `MANAGER` + CSRF | — | `204` empty body |

- **Pet DTO:** `{"id":1,"name":"Mochi","species":"Dog","age":3,"ownerId":1}`
- Duplicate pet name returns `409`; deleting a pet with appointments or vaccination records returns `409`.

## Owners (`/api/owners`)

| Method | Path | Role | Body | Success |
|---|---|---|---|---|
| GET | `/api/owners` | `READER`, `MANAGER` | — | `200` array of Owner DTOs |
| GET | `/api/owners/{id}` | `READER`, `MANAGER` | — | `200` Owner DTO |
| POST | `/api/owners` | `MANAGER` + CSRF | `firstName`, `lastName`, optional `phoneNumber` | `201` DTO + `Location` header |
| PUT | `/api/owners/{id}` | `MANAGER` + CSRF | Complete `firstName`, `lastName`, optional `phoneNumber` | `200` DTO |
| DELETE | `/api/owners/{id}` | `MANAGER` + CSRF | — | `204` empty body |

- **Owner DTO:** `{"id":1,"firstName":"Alex","lastName":"Santos","phoneNumber":"09123456789"}`
- Deleting an owner who still has registered pets returns `409`.

## Appointments & Veterinarians

| Method | Path | Role | Body | Success |
|---|---|---|---|---|
| GET | `/api/appointments` | `READER`, `MANAGER` | — | `200` array of Appointment DTOs |
| GET | `/api/veterinarians` | `READER`, `MANAGER` | — | `200` array of Veterinarian options with `appointmentCount` |
| POST | `/api/appointments` | `MANAGER` + CSRF | `petId`, `veterinarianId`, `appointmentDate`, optional `reasonForVisit` | `201` Appointment DTO |

Booking runs in a single `@Transactional` service method: it validates the pet, acquires a pessimistic write lock on the veterinarian row, inserts and flushes the appointment, then increments and flushes `appointment_count`. Failure at either write rolls back both.

## Error Contract

Handled API errors return `{"status":..., "message":..., "timestamp":..., "errors":...}` without stack traces:
- `400`: Bean Validation or invalid input (`errors` lists `field` and `message`)
- `401`: Unauthenticated request or invalid login
- `403`: Insufficient role (`READER` attempting write) or missing/invalid CSRF token
- `404`: Missing pet, owner, or veterinarian
- `409`: Duplicate pet name or protected delete conflict
- `500`: Generic unexpected error (`"An unexpected error occurred"`)
