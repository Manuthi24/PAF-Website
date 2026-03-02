# Campus Nexus — Smart Campus Operations Hub

Campus Nexus provides a booking management module for university resources (lecture halls, labs, meeting rooms, specialized resources, and equipment) with USER and ADMIN workflows.

## Implemented stack
- **Backend:** Java 17 + Spring Boot REST API with layered structure, validation, JWT security, role-based authorization, conflict detection, and global error handling.
- **Frontend:** React (Vite) web app consuming the API.

## Required State Workflow
**USER request → PENDING → (ADMIN) APPROVED or REJECTED → if APPROVED then USER can later CANCEL**
Optional: **APPROVED booking → QR verified → check-in recorded**

## Backend (Spring Boot)
Location: `backend/`

### Features delivered
- USER creates booking requests with validation and overlap conflict checks.
- USER views only own bookings and can cancel APPROVED bookings.
- ADMIN views all bookings and can approve/reject pending requests.
- Approval re-checks conflicts and generates `qrToken`.
- ADMIN can verify QR token/check-in (once, booking date only).
- Notification integration point implemented through `NotificationService` (console simulation).

### Demo credentials
- `user / user123` (ROLE_USER)
- `admin / admin123` (ROLE_ADMIN)

### Run
```bash
cd backend
mvn spring-boot:run
```

## Frontend (React)
Location: `frontend/`

### Run
```bash
cd frontend
npm install
npm run dev
```

Default API URL is `http://localhost:8080/api`.
