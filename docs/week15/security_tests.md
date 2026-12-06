# Week 15 Security Test Matrix

Record actual results only after executing each request. Use fictional local accounts and redact cookies, CSRF tokens, and passwords from screenshots.

| # | Scenario | Identity / role | Request and CSRF context | Expected result | Actual result / DB observation |
|---:|---|---|---|---|---|
| 1 | Anonymous protected read | Anonymous | GET /api/pets | 401 JSON | Pending |
| 2 | Valid login | Provisioned READER | POST /api/auth/login with valid CSRF | 200; session established | Pending |
| 3 | Invalid password | Provisioned account, wrong password | POST /api/auth/login with valid CSRF | 401 JSON | Pending |
| 4 | READER can read | READER | GET /api/pets | 200 | Pending |
| 5 | READER cannot mutate | READER | POST /api/pets with valid CSRF | 403; rows unchanged | Pending |
| 6 | MANAGER can mutate | MANAGER | POST /api/pets with valid CSRF | 201; row created | Pending |
| 7 | Missing/invalid CSRF denied | MANAGER session | POST /api/pets without valid token | 403; rows unchanged | Pending |
| 8 | Logout invalidates access | Previously authenticated | POST /api/auth/logout with valid CSRF, then GET /api/pets | 204 then 401 | Pending |

Also verify MANAGER update/delete and that the browser hides mutation controls for READER. A 403 caused by missing CSRF is not proof of role enforcement: scenario 5 must use a valid token.
