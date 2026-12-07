# Week 15 Submission Checklist

Project: **Clinic Desk**  
Topic: **Authentication and Authorization**

## Repository files

- [x] Spring Security configuration
- [x] Login, CSRF, current-user, and logout endpoints
- [x] BCrypt password encoder
- [x] READER and MANAGER role model
- [x] Controller-level role restrictions
- [x] Session cookie configuration
- [x] Environment-based database configuration
- [x] Runtime database account provisioning SQL
- [x] Lecture notes
- [x] Security test matrix
- [x] Checkpoint report
- [x] Submission report
- [x] Evidence instructions

## Verification

- [x] Maven clean test completed successfully (5 tests, 0 failures, 0 errors)
- [x] Anonymous protected API request returned 401
- [x] CSRF token endpoint returned 200
- [x] MANAGER login returned 200
- [x] MANAGER identity endpoint returned 200
- [x] Invalid MANAGER password returned 401
- [ ] READER login succeeds
- [ ] READER can read clinic records
- [ ] READER write request is rejected with 403
- [ ] MANAGER write request succeeds
- [ ] Missing/invalid CSRF token is rejected with 403
- [ ] Logout invalidates the old session
- [ ] Week 15 automated security integration tests
- [ ] Genuine screenshots for all required evidence scenarios

## Important

A checked verification item means the result was actually observed. Do not check the remaining items or replace their Pending status until the corresponding test has been performed. The current five Maven tests are existing application-context and Week 9 relationship tests, not Week 15 security tests.

Evidence requirements and screenshot naming guidance are in [evidence/README.md](evidence/README.md).
