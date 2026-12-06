# Clinic Desk REST API — Week 14

Base URL: `/api`. All responses are DTOs, never JPA entity graphs.

## Pets

| Method | Path | Body / query | Success |
|---|---|---|---|
| GET | `/pets` | page, size, sort, direction, optional species | 200 Page |
| GET | `/pets/{id}` | — | 200 Pet DTO |
| POST | `/pets` | name, species, age, ownerId | 201 DTO + Location |
| PUT | `/pets/{id}` | Complete name, species, age, ownerId | 200 DTO |
| PATCH | `/pets/{id}` | One or more of those fields | 200 DTO |
| DELETE | `/pets/{id}` | — | 204 empty body |

Create DTO example: `{"name":"Mochi","species":"Dog","age":3,"ownerId":1}`.
Pet DTO: `{"id":1,"name":"Mochi","species":"Dog","age":3,"ownerId":1}`.
PUT is full replacement of the updatable fields; PATCH changes only supplied non-null fields.

## Owners

| Method | Path | Body | Success |
|---|---|---|---|
| GET | `/owners` | — | 200 array |
| GET | `/owners/{id}` | — | 200 Owner DTO |
| POST | `/owners` | firstName, lastName, phoneNumber | 201 DTO + Location |
| PUT | `/owners/{id}` | Complete owner representation | 200 DTO |
| DELETE | `/owners/{id}` | — | 204 empty body |

Owner DTO: `{"id":1,"firstName":"Alex","lastName":"Santos","phoneNumber":"09123456789"}`. Owner create/update never accepts an ID. An owner with pets cannot be deleted (409); reassign pets first.

## Appointment workflow

| Method | Path | Body | Success |
|---|---|---|---|
| GET | `/appointments` | — | 200 array |
| GET | `/veterinarians` | — | 200 current selector options |
| POST | `/appointments` | petId, veterinarianId, appointmentDate, reasonForVisit | 201 appointment DTO |

Booking is one service transaction. The service validates the pet, locks the veterinarian row with a pessimistic write lock, inserts and flushes the appointment, then increments and flushes the veterinarian's appointment count. A failure at either write rolls back both. The browser makes one POST only.

## Error contract

Handled errors use `status`, `message`, `timestamp`, and optional `errors` (array of `field` / `message`). Common statuses: 400 Bean Validation/business input; 404 missing pet/owner/veterinarian; 409 duplicate pet name, referenced owner/pet delete, or database/concurrency conflict; 500 generic unexpected failure. No stack traces are returned. DELETE returns 204 with no response body; clients must not parse JSON for 204.
