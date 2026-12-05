# Clinic Pet REST API

Base URL: `http://localhost:8080/api/pets`. Responses expose DTOs, not JPA entities. List requests return Spring Data `Page<PetResponseDTO>` JSON.

| Method | Path | Parameters/body | Success |
|---|---|---|---|
| GET | `/api/pets` | page, size, sort, direction, optional species | 200 paginated JSON |
| GET | `/api/pets/{id}` | Pet ID | 200 Pet DTO |
| POST | `/api/pets` | Create DTO | 201 DTO + Location |
| PUT | `/api/pets/{id}` | Complete update DTO | 200 DTO |
| PATCH | `/api/pets/{id}` | Partial update DTO | 200 DTO |
| DELETE | `/api/pets/{id}` | Pet ID | 204 no body |

Defaults: page 0, size 20 (service clamps 1–100), sort id, direction asc. Species filtering is case-insensitive exact match.

Pet DTO: `{ "id": 1, "name": "Mochi", "species": "Dog", "age": 3, "ownerId": 1 }`.

Create request:
```json
{ "name": "Mochi", "species": "Dog", "age": 3, "ownerId": 1 }
```

Handled errors return `status`, `message`, `timestamp`, and optional `errors`. Missing resource: 404; invalid request: 400; duplicate pet name: 409; unexpected server error: generic 500.
