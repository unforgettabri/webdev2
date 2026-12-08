# Week 16 Test Matrix

**Branch:** `week16`  
**Status convention:** `PASS` only means observed execution with recorded evidence. `NOT RUN` means no result is claimed.

## Automated service tests — minimum 3

| ID | Requirement | Test | Expected result | Actual result | Evidence |
|---|---|---|---|---|---|
| SVC-01 | Create valid pet | `createsPetWithTrimmedValuesAndExistingOwner` | Trimmed values are returned and saved pet references the selected owner | PASS — GitHub Actions run 47849067026 (13 tests, 0 failures/errors) | JUnit source |
| SVC-02 | Reject duplicate pet name | `rejectsDuplicatePetNameBeforeSaving` | Conflict exception; repository save is never called | PASS — GitHub Actions run 47849067026 (13 tests, 0 failures/errors) | JUnit source |
| SVC-03 | Preserve clinical history | `preventsDeletingPetWithAppointmentHistory` | Conflict exception; pet is not deleted | PASS — GitHub Actions run 47849067026 (13 tests, 0 failures/errors) | JUnit source |

## Automated API/security tests — minimum 5

| ID | Requirement | Test | Expected result | Actual result | Evidence |
|---|---|---|---|---|---|
| API-01 | Anonymous denial | `deniesAnonymousPetListRequest` | 401 JSON response | PASS — GitHub Actions run 47849067026 (13 tests, 0 failures/errors) | MockMvc test |
| API-02 | Insufficient role | `deniesReaderPetCreationEvenWithValidCsrf` | 403 with valid CSRF and READER principal | PASS — GitHub Actions run 47849067026 (13 tests, 0 failures/errors) | MockMvc test |
| API-03 | Authorized success | `allowsManagerToReadPetList` | MANAGER receives 200 and JSON page | PASS — GitHub Actions run 47849067026 (13 tests, 0 failures/errors) | MockMvc test |
| API-04 | Validation failure | `rejectsInvalidPetPayloadWithValidationResponse` | 400 with validation message and field errors | PASS — GitHub Actions run 47849067026 (13 tests, 0 failures/errors) | MockMvc test |
| API-05 | Missing resource | `returnsNotFoundForMissingPet` | 404 JSON response | PASS — GitHub Actions run 47849067026 (13 tests, 0 failures/errors) | MockMvc test |

The security suite loads the application filter chain. API-02 includes a valid CSRF token, so it does not mistake CSRF rejection for role enforcement.

## MySQL integration tests — minimum 2

| ID | Requirement | Test | Expected result | Actual result | Evidence |
|---|---|---|---|---|---|
| DB-01 | Multi-record commit | `commitsAppointmentAndVeterinarianCountTogether` | Appointment count increases by one and veterinarian appointment_count increases by one | PASS — GitHub Actions run 47849067026 (2 MySQL tests, 0 failures/errors) | MySQL integration test + captured query output |
| DB-02 | Post-write rollback | `rollsBackAppointmentWhenSecondWriteFailsAfterFirstFlush` | Trigger fails veterinarian update after appointment flush; appointment and veterinarian counts remain at pre-state | PASS — GitHub Actions run 47849067026 (2 MySQL tests, 0 failures/errors) | MySQL integration test + captured pre/post query output |

The MySQL class is opt-in with `-Dweek16.mysql.it=true` and `MYSQL_IT_*` environment variables. It refuses to run unless the configured database is named `webdev2_week16_it_*`. It has no test-level transaction; post-call JDBC reads occur after the service proxy has completed.

## Browser acceptance — minimum 8 cases

| ID | Workflow | Steps | Expected result | Actual result | Evidence |
|---|---|---|---|---|---|
| UAT-01 | Login | Open `/login.html`; submit valid MANAGER credentials (`clinic-manager`) | Redirect to dashboard; signed-in identity and MANAGER role appear | PASS (2026-12-08) — redirected to `/index.html`, `#signedInAs` showed `clinic-manager · MANAGER`, `#petTotal=1`, `#ownerTotal=1`, `#appointmentTotal=1`. Note: unauthenticated `/` redirects to legacy `/tasks` (`TaskController`), while Clinic Desk entry is `/login.html`. | `evidence/UAT-01-login.png` |
| UAT-02 | List/detail | Open Pets and Owners; test empty species filter (`Cat`), clear filter, inspect populated tables | Lists render; owner association is readable; empty state is clear when no rows exist | PASS (2026-12-08) — `Cat` filter showed `No pet records found.` and `#status` `No pets match this filter.`; clearing restored `Mochi \| Dog \| 3 \| Alex Santos`; Owners tab rendered `Alex Santos`. | `evidence/UAT-02-list-detail.png` |
| UAT-03 | Create | Create owner (`Elena Cruz`), then pet (`Biscuit`, `Cat`, age `2`) linked to that owner; reload page | 201 responses; records appear after refresh/reload | PASS (2026-12-08) — created owner and linked pet; after `page.reload()`, `#petTotal=2`, `#ownerTotal=2`, and `Biscuit \| Cat \| 2 \| Elena Cruz` persisted. | `evidence/UAT-03-create.png` |
| UAT-04 | Update | Edit pet (`Biscuit Jr`, `Tabby Cat`, age `4`) and owner (`Elena Cruz-Reyes`); save and reload | Updated values persist and display | PASS (2026-12-08) — saved pet and owner updates; after `page.reload()`, `Biscuit Jr \| Tabby Cat \| 4 \| Elena Cruz-Reyes` persisted in both tables. | `evidence/UAT-04-update.png` |
| UAT-05 | Delete policy | Delete unreferenced `Biscuit Jr` & `Elena Cruz-Reyes`; attempt to delete referenced `Alex Santos` & `Mochi` | Allowed deletion succeeds; protected deletion returns meaningful conflict | PASS (2026-12-08) — `DELETE /api/pets/2` & `/api/owners/2` returned `204`; deleting `Alex Santos` (`409`) and `Mochi` (`409`) displayed conflict messages and preserved records. | `evidence/UAT-05-delete-policy.png` |
| UAT-06 | Invalid form | Submit blank `#petForm`, past appointment date (`2020-01-01`), whitespace pet name (`"   "`), and duplicate pet name (`Mochi`) | Browser/backend validation prevents invalid write and explains errors | PASS (2026-12-08) — HTML5 `:invalid` blocked blank form and past date (`min=2026-12-08`); whitespace showed `Complete every field with valid values.`; duplicate `Mochi` returned `409` (`Pet name already exists`). | `evidence/UAT-06-invalid-form.png` |
| UAT-07 | Forbidden/session expiry | Sign in as READER (`clinic-reader`); verify read-only UI and CSRF-authenticated `POST /api/pets`; invalidate session and click Refresh | READER write is forbidden; expired session returns user to login | PASS (2026-12-08) — READER login succeeded (`clinic-reader · READER`), write forms/buttons hidden; live `POST /api/pets` with READER session + `X-CSRF-TOKEN` returned `403`; session invalidation + `#refresh` returned `401` and redirected to `/login.html`. | `evidence/UAT-07-access-session.png` |
| UAT-08 | Transaction/report flow | Book appointment (`Mochi`, `Jamie Reyes`, `2026-12-20`); reload dashboard and verify appointment plus veterinarian count | Both related records persist together; no partial booking is visible | PASS (2026-12-08) — `POST /api/appointments` returned `201`; after `page.reload()`, `#appointmentTotal=2`, both appointments rendered, and `Jamie Reyes` updated from `0 bookings` to `1 bookings` (also confirmed in MySQL `clinic_veterinarians.appointment_count = 1`). | `evidence/UAT-08-transaction.png` |

## Cross-cutting checks

| Check | Expected | Actual |
|---|---|---|
| Loading state | Status announces loading while requests are in progress | PASS (2026-12-08) — `#status` transitions from `Loading clinic records…` to loaded count/result |
| Empty state | Empty tables show an explicit no-records message | PASS (2026-12-08) — verified in UAT-02 (`No pet records found.` / `No pets match this filter.`) |
| Error state | API errors appear in the status region without stack traces | PASS (2026-12-08) — verified in UAT-05 (`409` conflict message) and UAT-06 (`Pet name already exists`), no stack traces shown |
| Small viewport | Core forms/tables remain usable without horizontal page overflow where practical | PASS (2026-12-08) — tested at `390x844`: `html`/`body`/`main` width `375.2px`, `#petsPanel` `347.2px`, `#petsPanel table` `319.6px`, zero horizontal page overflow |
| Keyboard | Tab order reaches navigation, forms, actions and logout; focus remains visible | PASS (2026-12-08) — `Tab` cycled cleanly through `a.brand`, `#logoutButton`, `#refresh`, `.tab` buttons, `#species`, `Apply filter`, and `#clearFilter` with visible focus ring |
| Persistence | Created/updated/deleted records remain correct after reload | PASS (2026-12-08) — verified across UAT-03, UAT-04, UAT-05, and UAT-08 after full `page.reload()` |
