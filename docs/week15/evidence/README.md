# Week 15 Evidence

Capture screenshots and sanitized request/response output for the eight cases in ../security_tests.md.

Required evidence:
1. Anonymous GET /api/pets returns 401.
2. Valid READER login succeeds; show signed-in role without exposing the session cookie.
3. Invalid password returns 401.
4. READER GET /api/pets succeeds.
5. READER POST /api/pets with a valid CSRF token returns 403; confirm the pet row count is unchanged.
6. MANAGER POST /api/pets with a valid CSRF token succeeds; confirm the new row exists.
7. MANAGER mutation without a valid CSRF token returns 403; confirm the row count is unchanged.
8. MANAGER logout returns 204; a subsequent GET /api/pets using the old session returns 401.

Never capture passwords, JSESSIONID, CSRF token values, database credentials, or real personal data. Replace the Pending cells in security_tests.md only with actual results. Store original screenshots in this folder; do not fabricate evidence.
