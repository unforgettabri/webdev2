# Week 16 Test Report

**Project:** Clinic Desk  
**Branch:** `week16`  
**Report date:** 2026-12-07  
**Release candidate:** Week 16 cumulative application based on Week 15

## 1. Execution summary

Automated tests were executed by GitHub Actions against the submitted `week16` branch.

**Workflow:** https://github.com/unforgettabri/webdev2/actions/runs/47849067026  
**Commit tested:** `ef98f16aae347476e839e7875ffc2b6ef3d027aa`  
**Overall result:** SUCCESS

| Category | Required | Executed | Passed | Failed | Errors |
|---|---:|---:|---:|---:|---:|
| Service/business-rule tests | 3 | 3 | 3 | 0 | 0 |
| API/security tests | 5 | 5 | 5 | 0 | 0 |
| Other default regression tests | — | 5 | 5 | 0 | 0 |
| MySQL commit/rollback integration | 2 | 2 | 2 | 0 | 0 |
| Browser acceptance cases | 8 | 0 | — | — | — |

The default Maven suite ran 13 tests with zero failures, errors, or skips. The dedicated MySQL integration invocation ran 2 tests with zero failures, errors, or skips. The workflow log confirms MySQL 8.4 was used and that the forced rollback scenario executed.

## 2. MySQL integration result

The integration class ran against the disposable CI database `webdev2_week16_it_ci`.

| Test | Verification | Result |
|---|---|---|
| DB-01 | Appointment and veterinarian count commit together | PASS |
| DB-02 | Forced second-write failure after appointment flush; post-service JDBC state remains at pre-write values | PASS |

The test class is not test-transaction wrapped; the JDBC assertions occur after the service transaction returns or throws. CI output includes the intentional trigger failure used to prove rollback. Exact row counts are asserted by the test; no manual SQL screenshot is claimed.

## 3. Browser acceptance

All eight browser cases remain **NOT RUN** and require real interaction with the running application. No browser screenshots are fabricated or claimed. Required cases are listed in `test_matrix.md` and capture instructions in `evidence/README.md`.

## 4. Known issue / release risk

DEF-01 remains open: READER account credentials must be configured and verified in the actual application environment. MockMvc verifies role authorization using a READER principal, but it does not prove that a real READER username/password can log in. Browser UAT-07 remains pending.

## 5. Release decision

**Automated verification: PASS.**  
**Full Week 16 acceptance / submission readiness: PENDING** until all eight browser acceptance cases are executed, evidence is captured, and the real READER login/session workflow is verified.

