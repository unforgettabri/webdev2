# Week 13 Checkpoint — F1

## Requirement → feature → test

| Requirement | Feature | Verification |
|---|---|---|
| Browser reads persisted records | Vanilla UI calls GET /api/pets | Network response + browser list |
| List and detail views | Directory table + detail panel | Select a row; compare DTO |
| Pagination DTO compatibility | Reads Page content and metadata | Verify page controls/count |
| Species filter | species query parameter | Filter and inspect request URL |
| Loading/empty/failure states | Status and empty rows | Normal, no match, API stopped |
| Safe rendering | DOM nodes + textContent | No API values injected via innerHTML |
| MySQL persistence | JPA repositories | Compare with SQL SELECT |

## Setup
1. Copy `.env.example` to `.env`, set a local password.
2. Start database: `docker compose up -d db`.
3. Set `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` in the Spring terminal.
4. Run `./mvnw spring-boot:run` (Windows: `.mvnw.cmd spring-boot:run`).
5. Open `http://localhost:8080/`; API `http://localhost:8080/api/pets`.
6. Run `./mvnw test`.

## Baseline audit
- Branch source: Week 11, commit `3d80ecc`.
- Existing API supports list/detail/create/update/patch/delete.
- List endpoint returns `Page<PetResponseDTO>`, not a raw array.
- DTO fields: id, name, species, age, ownerId.
- Week 13 adds browser list/detail/filter/pagination and same-origin static hosting.
- Existing application properties had a hardcoded database password; now environment variables are used. Rotate the old credential if it was real/reused.

## Actual results — complete after local verification
| Check | Actual result |
|---|---|
| MySQL health | Pending |
| Maven tests | Pending |
| GET /api/pets status/body | Pending |
| GET /api/pets/{id} status/body | Pending |
| Browser list/detail | Pending |
| Species filter / empty state | Pending |
| SQL cross-check | Pending |

## Known limitations
- Week 13 browser scope is read/list/detail/filter/pagination. Full browser CRUD and transactional clinic workflows are later milestones.
- A pet requires an existing owner. Create/seed synthetic owner and pet records for populated evidence.
- Restrict the API sort parameter to supported properties in a later hardening pass.

## Changelog
- Added same-origin vanilla frontend for paginated pet list, species filter, and pet detail.
- Added Week 13 architecture, API contract, checkpoint, and evidence instructions.
- Moved DB credentials to environment variables and disabled Hibernate bind-value logging.
