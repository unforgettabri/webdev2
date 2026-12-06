
# WEBDEV2 Week 15 Security Test Matrix

**Project:** Clinic Desk  
**Branch:** `week15`  
**Database:** MySQL 8.4.13  
**Application:** Spring Boot

The following test cases evaluate authentication, authorization, session handling, and CSRF protection.

Only results actually observed during testing are marked as verified. Credentials, session cookies, and CSRF tokens should not be included in submitted evidence.

| # | Scenario | Identity / Role | Request | Expected Result | Actual Result |
|---|---|---|---|---|---|
| 1 | Anonymous access to protected API | Anonymous | `GET /api/pets` | 401 Unauthorized | Pending |
| 2 | Valid login | `clinic-reader` / READER | `POST /api/auth/login` | 200 OK | 200 OK |
| 3 | Invalid password | READER account with incorrect password | `POST /api/auth/login` | 401 Unauthorized | Pending |
| 4 | READER can access clinic records | READER | `GET /api/pets` and `GET /api/owners` | 200 OK | 200 OK |
| 5 | READER cannot delete records | READER with valid CSRF token | `DELETE /api/pets/999999` | 403 Forbidden | 403 Forbidden |
| 6 | MANAGER can perform write operations | MANAGER | POST, PUT, PATCH, or DELETE | Authorized | Pending |
| 7 | Missing CSRF token is rejected | Authenticated user | State-changing request without token | 403 Forbidden | Pending |
| 8 | Logout invalidates session | Authenticated user | `POST /api/auth/logout` | 204 No Content; subsequent protected access denied | Pending |

## Verified Test Results

### Test 1 — Successful Authentication

**Endpoint:**

`POST /api/auth/login`

The application successfully authenticated the `clinic-reader` account.

The response returned:

```json
{
  "username": "clinic-reader",
  "roles": [
    "ROLE_READER",
    "FACTOR_PASSWORD"
  ]
}
```

The account was authenticated successfully and its session cookie was used for subsequent requests.

### Test 2 — Current Authenticated User

**Endpoint:**

`GET /api/auth/me`

**Expected:** 200 OK

**Observed:** 200 OK

The application returned the current username and assigned roles, confirming that the authenticated session was maintained.

### Test 3 — READER Access to Clinic Records

**Requests:**

```bash
curl -i -b cookies.txt http://localhost:8080/api/pets

curl -i -b cookies.txt http://localhost:8080/api/owners
```

**Expected:** 200 OK

**Observed:** Both requests returned HTTP 200.

The pet endpoint returned the existing pet record, while the owner endpoint returned the existing owner record.

This confirms that READER accounts can access permitted clinic resources.

### Test 4 — READER Mutation Restriction

**Request:**

```bash
curl -i -b cookies.txt -c cookies.txt -X DELETE \
  http://localhost:8080/api/pets/999999 \
  -H "X-CSRF-TOKEN: $TOKEN"
```

A fresh CSRF token was retrieved before sending the request.

**Expected:** 403 Forbidden

**Observed:** HTTP 403

Response:

```json
{
  "status": 403,
  "message": "You do not have permission to perform this action.",
  "errors": null
}
```

This confirms that the backend prevents READER accounts from performing restricted operations, even when a valid CSRF token is supplied.

## Test Conclusion

The verified tests demonstrate that:

- The READER account can authenticate successfully.
- The authenticated session remains accessible through the current-user endpoint.
- READER accounts can retrieve pet and owner records.
- READER accounts cannot delete protected records.
- Backend authorization is enforced independently of frontend restrictions.

The remaining scenarios should only be marked complete after their corresponding requests have been executed.

## Evidence

Recommended evidence files:

- `evidence/01-reader-login.png`
- `evidence/02-authenticated-user.png`
- `evidence/03-reader-pets-access.png`
- `evidence/04-reader-owners-access.png`
- `evidence/05-reader-delete-forbidden.png`