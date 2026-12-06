# Week 14 Lecture — F2: Full Browser CRUD and Business Workflow

## Application scope and data flow

Week 14 continues the Week 13 Veterinary Clinic Management System. The two principal resources are **Pets** and **Owners**. Both have persisted create, read, update, and delete operations. The pet form's owner selector is populated from `GET /api/owners`; the selected numeric `ownerId` is submitted separately from its human-readable option label.

```mermaid
flowchart LR
 UI[Vanilla JS forms] -->|JSON HTTP| C[REST controllers]
 C --> S[Transactional services]
 S --> R[Spring Data repositories]
 R --> DB[(MySQL)]
 DB --> R --> S --> C --> UI
```

The browser owns interaction and presentation only. Bean Validation and service rules are authoritative on the server. Foreign keys, not-null rules, and transaction guarantees are enforced by MySQL/JPA.

## HTTP methods and DTO boundaries

- **POST** creates a resource and returns 201 plus its representation and Location (for pets and owners).
- **PUT** replaces all updatable fields. The pet form sends name, species, age, and ownerId; owner PUT sends firstName, lastName, and phoneNumber.
- **PATCH** is available for partial pet updates only. Only supplied non-null fields change.
- **DELETE** returns 204 with no body. The browser request helper explicitly returns null for 204 and never calls JSON parsing on an empty response.
- DTOs exclude generated IDs from create bodies and keep JPA relationships out of JSON.

## Validation responsibilities

1. Browser HTML constraints and JavaScript checks provide immediate usability feedback.
2. Jakarta Bean Validation checks request DTOs on the server and returns 400 with field-level errors.
3. Service rules check related record existence, duplicate pet names, full PUT semantics, and protected deletion.
4. MySQL foreign keys and constraints remain the final persistence integrity boundary.

Failed form values are not reset. Buttons are disabled while requests are pending and restored in finally. Success is shown only after an OK response. Rendering uses textContent. Delete requires confirmation. A failed request can be retried without recreating the form.

## Delete policy

A pet with appointment or vaccination history cannot be deleted (409). An owner with pets cannot be deleted (409). These policies preserve business history and avoid cascading away dependent records. Reassign pets or resolve history through an explicit domain process before deleting the parent. Missing IDs return 404. A successful delete returns 204; the browser reloads the list and steps back a page if the last row on that page was deleted.

## Atomic appointment booking

The booking UI submits one POST `/api/appointments` containing petId, veterinarianId, date, and reason. The service is `@Transactional`: it verifies the pet, acquires a pessimistic write lock on the veterinarian row, inserts and flushes the appointment, then increments and flushes the veterinarian's appointment_count. Both writes belong to the same transaction. A failure in the second write propagates and causes the appointment insert to roll back. The browser never attempts two separate writes.

The veterinarian row lock serializes concurrent bookings for the same veterinarian; the JPA version column is an additional optimistic concurrency guard. The client cannot submit appointment_count or roles.

## Evidence and diagnosis

The checkpoint records the actual status code and UI result for each executed case. Browser Network evidence should show POST/PUT/DELETE methods, JSON request bodies, 201/200/204 responses, and error bodies. MySQL queries verify persistence after reload. A controlled MySQL trigger can reject the veterinarian count update after the appointment insert has been flushed; compare both table states before and after to verify rollback, then drop the temporary trigger. Never leave the test trigger installed.

## Known limitations

- Authentication and CSRF protection are scheduled for Week 15; this development API is not production-secure.
- Appointment records are created through the booking workflow; editing/canceling appointment history is not exposed in this milestone.
- Evidence screenshots and actual test results must be captured from the running Codespaces application; repository documentation does not claim unexecuted tests passed.
