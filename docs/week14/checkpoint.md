# Week 14 Checkpoint — F2

## Requirements → implementation → verification

| Requirement | Implementation | Verification/evidence |
|---|---|---|
| Pet CRUD | `/api/pets`, pet form and actions | W14-01 to W14-04 |
| Owner CRUD | `/api/owners`, owner form and actions | W14-05 to W14-08 |
| Live relationship selector | `GET /api/owners`; selected owner ID sent in pet DTO | W14-09 |
| Correct PUT/DELETE behavior | Full PUT DTO; 204-safe request helper | W14-03, W14-04 |
| Validation and field feedback | Bean Validation + structured error helper | W14-10 |
| 404/409/network recovery | Safe message handling; preserve form values | W14-11 to W14-13 |
| Atomic booking | One POST; transaction, row lock, appointment insert + veterinarian counter update | W14-14, W14-15 |
| Rollback after first write | Temporary MySQL trigger rejects second write; compare appointment and vet rows | W14-16 |

## Setup and run

1. Keep local `.env` untracked; copy from `.env.example` only if needed.
2. Start MySQL: `docker compose up -d db`.
3. Export `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` in the Spring terminal (do not commit credentials).
4. Run `./mvnw test`.
5. Run `./mvnw spring-boot:run`.
6. Open the forwarded port 8080 and use Pets, Owners, and Appointments tabs.

## API contract

See root `API.md` for methods, paths, payloads, status codes, DTO shapes, delete policy, and booking transaction. The request helper handles JSON, text, errors, and 204 without unconditional JSON parsing.

## Test record — fill only after executing

| ID | Test | Expected | Actual HTTP/status and UI result | Evidence |
|---|---|---|---|---|
| W14-01 | Create pet with selected owner | 201; row persists | Pending execution | evidence/ |
| W14-02 | Edit pet with complete PUT | 200; updated values persist | Pending execution | evidence/ |
| W14-03 | Delete pet without history | 204; absent after reload | Pending execution | evidence/ |
| W14-04 | Delete pet with history | 409; history retained | Pending execution | evidence/ |
| W14-05 | Create owner | 201; row persists | Pending execution | evidence/ |
| W14-06 | Edit owner | 200; updated values persist | Pending execution | evidence/ |
| W14-07 | Delete owner without pets | 204; absent after reload | Pending execution | evidence/ |
| W14-08 | Delete owner with pets | 409; pets retained | Pending execution | evidence/ |
| W14-09 | Owner selector | Current API owners shown; ID sent | Pending execution | evidence/ |
| W14-10 | Invalid form/API payload | 400; field feedback; input retained | Pending execution | evidence/ |
| W14-11 | Missing pet/owner | 404; safe message | Pending execution | evidence/ |
| W14-12 | Duplicate pet name | 409; no duplicate | Pending execution | evidence/ |
| W14-13 | Stop backend then retry | Network error shown; input retained; retry works after restart | Pending execution | evidence/ |
| W14-14 | Successful appointment booking | 201; appointment and counter increment | Pending execution | evidence/ |
| W14-15 | Concurrent booking check | Vet row lock serializes updates | Pending execution | evidence/ |
| W14-16 | Controlled post-insert failure | Request fails; appointment and counter both unchanged | Pending execution | evidence/ |

## MySQL verification queries

Adjust only if the actual schema differs; entity mappings define these table/column names:

```sql
SELECT pet_id, name, species, age, owner_id FROM clinic_pets ORDER BY pet_id;
SELECT owner_id, first_name, last_name, phone_number FROM clinic_owners ORDER BY owner_id;
SELECT appointment_id, appointment_date, pet_id, vet_id FROM clinic_appointments ORDER BY appointment_id;
SELECT vet_id, first_name, last_name, appointment_count, version FROM clinic_veterinarians ORDER BY vet_id;
```

## Controlled rollback test (development database only)

1. Record the appointment row count and veterinarian appointment_count.
2. Install the temporary trigger from `evidence/rollback-test-trigger.sql`.
3. Submit one otherwise-valid booking for that veterinarian. The appointment insert is flushed before the veterinarian update; the trigger rejects the second write.
4. Confirm the API returns a handled failure and both row count and appointment_count equal their pre-test values.
5. Drop the trigger immediately using the cleanup statement in the SQL file.
6. Confirm a normal booking succeeds after cleanup.

Do not run this test against production or a database containing important data.

## Actual results and known defects

All test rows remain **Pending execution** until captured in Codespaces. Do not describe expected outcomes as actual results. Known scope limitation: appointments can be booked and listed but not edited/canceled in this milestone. Week 15 authentication/CSRF is not yet implemented.

## Changelog

- Added owner REST CRUD and owner relationship selector.
- Added pet form create/edit/delete with confirmation and safe response handling.
- Added appointment booking endpoint with transactional two-record update and veterinarian row lock.
- Added delete conflict policies, API contract, and evidence plan.
