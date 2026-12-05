# Week 13 Lecture — Browser-to-API Integration

## Baseline
Week 13 continues the existing Veterinary Clinic Management System from Week 11. The existing Pet REST API, JPA model, and MySQL persistence are retained. A vanilla frontend is served by Spring Boot from `src/main/resources/static`.

## Architecture and data flow
```mermaid
flowchart LR
 B[Browser HTML CSS JS] -->|HTTP JSON| C[REST Controller]
 C --> S[Service]
 S --> R[Spring Data Repository]
 R --> D[(MySQL)]
 D --> R --> S --> C --> B
```

The browser renders records and details; it does not connect to MySQL. The controller exposes HTTP endpoints, the service applies rules and maps DTOs, repositories access entities, and MySQL persists relational data.

## Existing relationships
- One owner has multiple pets; each pet has one required owner.
- One pet has multiple appointments; each appointment references a veterinarian.
- One veterinarian can attend multiple appointments.
- One pet has multiple vaccination records.
The browser receives Pet DTOs rather than JPA entity graphs.

## Endpoint and DTO contract
The UI requests `GET /api/pets?page=0&size=10&sort=id&direction=asc`, optionally adding `species`. The response is a Spring Data Page; the frontend reads `content`, `totalPages`, and `totalElements`. Detail view requests `GET /api/pets/{id}`. DTO fields: `id`, `name`, `species`, `age`, `ownerId`. Full contract is in root `API.md`.

## Same-origin and CORS
Static frontend and API share scheme, host, and port at `http://localhost:8080`. No cross-origin request is made. If a separate frontend server is introduced later, configure its exact origin explicitly; localhost and 127.0.0.1 are different origins.

## Safe rendering and UI states
The frontend creates DOM nodes and inserts API values with `textContent`, not `innerHTML`. It displays loading, populated, empty, and failure states. The API base path is relative and contains no credentials.

## Verification
Use the evidence checklist in `docs/week13/evidence/README.md`. Record actual Network status/body and SQL output after a live MySQL run; never substitute mock screenshots.
