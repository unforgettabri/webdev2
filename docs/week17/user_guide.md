# Clinic Desk Week 17 — User Guide

## 1. Access & Roles
- **Sign-in URL:** `/login.html` (unauthenticated access to `/index.html` or `/api/**` redirects to `/login.html`).
- **Roles:**
  - **`READER`**: View Pets, Owners, Appointments, and KPI totals; filter and paginate pets. Create, Edit, Delete, and Booking controls are hidden, and write API calls are rejected (`403`).
  - **`MANAGER`**: Full read access plus Create, Edit, Delete for Pets and Owners, and Appointment booking.

## 2. Screens & Workflows (`/index.html`)
- **Top Header:** Shows signed-in username and role (`username · ROLE`) plus **Sign out** (`POST /api/auth/logout`).
- **KPI Summary & Status Bar:** Displays total **Patients**, **Owners**, and **Appointments**, plus `#status` feedback for loading, success, and validation/conflict errors.
- **Pets Tab:**
  - Filter by species (**Apply filter** / **Clear**) and navigate pages (**Previous** / **Next**).
  - **Register a pet / Edit pet** form (`MANAGER` only): Pet name, Species, Age (`>= 0`), and Owner selector.
- **Owners Tab:**
  - View registered owners; `MANAGER` can create, edit, or delete unreferenced owners.
- **Appointments Tab:**
  - View booked appointments and veterinarian booking counts.
  - **Appointment booking** form (`MANAGER` only): Choose Pet, Veterinarian, Appointment date (today or future), and optional Reason. Booking creates the appointment and increments the veterinarian's booking count in one atomic transaction.

## 3. Validation & Policy Rules
- **Required fields & bounds:** Blank names/species, negative ages, and past appointment dates are blocked before submission.
- **Duplicate pet name:** Attempting to create or rename a pet to an existing name returns `409` (`Pet name already exists`).
- **Delete protection:** Deleting a pet with appointment/vaccination history or an owner with registered pets is blocked (`409`) with a clear explanation.
- **Session expiry:** If your session expires or you sign out in another tab, the next action redirects back to `/login.html`.
