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
| UAT-01 | Login | Open login page; submit valid MANAGER credentials | Redirect to dashboard; signed-in identity and MANAGER role appear | NOT RUN — browser test and genuine screenshot pending | `evidence/UAT-01-login.png` |
| UAT-02 | List/detail | Open Pets and Owners; inspect populated tables and a pet record | Lists render; owner association is readable; empty state is clear when no rows exist | NOT RUN | `evidence/UAT-02-list-detail.png` |
| UAT-03 | Create | Create an owner, then a pet linked to that owner | 201 responses; records appear after refresh/reload | NOT RUN | `evidence/UAT-03-create.png` |
| UAT-04 | Update | Edit pet and owner fields; save and reload | Updated values persist and display | NOT RUN | `evidence/UAT-04-update.png` |
| UAT-05 | Delete policy | Delete an unreferenced record; attempt to delete a pet/owner with history or references | Allowed deletion succeeds; protected deletion returns meaningful conflict | NOT RUN | `evidence/UAT-05-delete-policy.png` |
| UAT-06 | Invalid form | Submit blank/invalid fields and past appointment date | Browser/backend validation prevents invalid write and explains errors | NOT RUN | `evidence/UAT-06-invalid-form.png` |
| UAT-07 | Forbidden/session expiry | Sign in as READER and try write; then expire/logout a session and retry | READER write is forbidden; expired session returns user to login | NOT RUN — READER credential setup must be verified | `evidence/UAT-07-access-session.png` |
| UAT-08 | Transaction/report flow | Book appointment; refresh dashboard and verify appointment plus veterinarian count | Both related records persist together; no partial booking is visible | NOT RUN — pair with MySQL commit/rollback evidence | `evidence/UAT-08-transaction.png` |

## Cross-cutting checks

| Check | Expected | Actual |
|---|---|---|
| Loading state | Status announces loading while requests are in progress | NOT RUN |
| Empty state | Empty tables show an explicit no-records message | Source inspection only; browser verification pending |
| Error state | API errors appear in the status region without stack traces | Source inspection only; browser verification pending |
| Small viewport | Core forms/tables remain usable without horizontal page overflow where practical | NOT RUN |
| Keyboard | Tab order reaches navigation, forms, actions and logout; focus remains visible | NOT RUN |
| Persistence | Created/updated/deleted records remain correct after reload | NOT RUN |
