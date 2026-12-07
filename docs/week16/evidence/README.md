# Week 16 Evidence Capture Guide

Store only genuine captures from the submitted `week16` branch. Do not create mock screenshots or edit outputs to imply a test passed.

## Required browser captures

1. `UAT-01-login.png` — successful MANAGER login and visible signed-in role.
2. `UAT-02-list-detail.png` — pet/owner lists and a readable pet-owner association.
3. `UAT-03-create.png` — newly created owner and linked pet visible after reload.
4. `UAT-04-update.png` — updated pet/owner values after reload.
5. `UAT-05-delete-policy.png` — successful permitted delete and protected referenced-record conflict.
6. `UAT-06-invalid-form.png` — validation feedback for invalid input.
7. `UAT-07-access-session.png` — READER write denial and expired-session redirect.
8. `UAT-08-transaction.png` — booked appointment visible after reload with matching veterinarian count.

## Automated test output

- Capture Maven summary for `./mvnw clean test` on branch `week16`.
- Capture MySQL integration output for both commit and rollback tests.
- Include database pre/post counts for `clinic_appointments` and `clinic_veterinarians.appointment_count`.

## Safety and authenticity

- Hide passwords, cookies, CSRF values, phone numbers and other personal data.
- Keep the branch name/command visible where practical.
- Do not mark a test passed based only on a source file or planned test.
- If a scenario cannot be completed, document the blocker and leave its status pending.
