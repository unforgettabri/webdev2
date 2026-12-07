# Week 16 Test Report

**Project:** Clinic Desk  
**Branch:** `week16`  
**Report date:** 2026-12-07  
**Release candidate:** Week 16 cumulative application based on Week 15

## 1. Execution summary

This report is intentionally conservative. Source files have been added to the Week 16 branch, but no Week 16 Maven run, real MySQL run, or browser acceptance session has been executed by this authoring workflow. Therefore no Week 16 test is marked passed.

| Category | Required | Implemented in source | Executed and verified here |
|---|---:|---:|---:|
| Service/business-rule tests | 3 | 3 | 0 |
| API/security tests | 5 | 5 | 0 |
| MySQL commit/rollback tests | 2 | 2 (opt-in) | 0 |
| Browser acceptance cases | 8 | 8 documented | 0 |

**Failures:** not measured; no Week 16 suite run  
**Skipped:** not measured; no Week 16 suite run  
**Build status:** not measured for Week 16

The Week 15 branch previously recorded five passing tests, but those results are not carried forward as Week 16 execution evidence. The Week 16 branch must be tested after checkout/synchronization.

## 2. Required Maven execution

Run on the submitted `week16` branch:

```bash
./mvnw clean test
```

Record the actual Maven summary, including tests run, failures, errors and skipped. The default test command discovers `*Test` classes. The MySQL class is named `*IT` and is intentionally separate from the default fast suite.

## 3. MySQL integration execution

The opt-in MySQL test requires a disposable database named `webdev2_week16_it_<suffix>`, a MySQL account with schema/test privileges, and these environment variables:

- `MYSQL_IT_URL`
- `MYSQL_IT_DATABASE`
- `MYSQL_IT_USERNAME`
- `MYSQL_IT_PASSWORD`

The URL must target the exact database name. The integration class checks the name before cleanup and refuses other database names. Run the integration class separately with:

```bash
./mvnw -Dtest=MySqlAppointmentTransactionIT -Dweek16.mysql.it=true test
```

Capture the real Maven output and the SQL pre/post counts.

| State | Appointment rows | Veterinarian appointment_count |
|---|---:|---:|
| Before successful booking | Not measured | Not measured |
| After successful booking | Not measured | Not measured |
| Before forced second-write failure | Not measured | Not measured |
| After rollback completes | Not measured | Not measured |

Expected transaction assertion: successful booking changes both values by +1. Forced trigger failure after the appointment flush must leave both values at their pre-test values. Reads occur after the Spring service proxy returns/throws, not inside a test-managed transaction.

## 4. Regression summary

Existing application scope retained from Week 15:

- Session-based authentication and role-aware API access
- CSRF token support for state-changing requests
- Pet CRUD with pagination/species filtering and owner relationship
- Owner CRUD with reference-aware delete policy
- Appointment booking with veterinarian count update in one service transaction
- Static browser UI with loading, empty, status and error messaging

These are retained source features, not a claim that every workflow was re-executed during Week 16. The browser acceptance matrix lists the eight required real-user scenarios and their evidence filenames.

## 5. Release gate

Do not describe this branch as fully tested until the following actual evidence is attached:

1. Maven output from `./mvnw clean test` on `week16`.
2. MySQL commit and forced rollback output from the dedicated database.
3. Eight genuine browser acceptance captures, including READER access and session expiry.
4. Retest notes for any defect discovered during execution.

No screenshots or database results are fabricated in this report.
