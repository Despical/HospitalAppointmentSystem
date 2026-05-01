# Hospital Appointment System

This project is a hospital appointment system built with Java 21, Spring Boot 4, Thymeleaf, TailwindCSS, pnpm, Flyway, Gradle Groovy, and MySQL.

## Core Design

### Entities

- `AppUser`: stores patient, doctor, and admin accounts with role-based access.
- `Hospital`: stores hospital branch information.
- `Department`: belongs to a hospital and groups doctors by specialty area.
- `DoctorProfile`: connects a doctor account to hospital, department, specialty, schedule, and capacity.
- `WorkingSchedule`: stores each doctor's daily working shift.
- `Appointment`: stores booked, completed, and cancelled appointments.
- `NotificationLog`: stores email and SMS notification activity.

### Relationships

- One hospital has many departments.
- One hospital has many doctors.
- One department has many doctors.
- One doctor account has one doctor profile.
- One doctor profile has many working schedules.
- One patient can have many appointments.
- One doctor can have many appointments.
- One appointment can create many notification logs.

### Repositories

- `AppUserRepository`
- `HospitalRepository`
- `DepartmentRepository`
- `DoctorProfileRepository`
- `WorkingScheduleRepository`
- `AppointmentRepository`
- `NotificationLogRepository`

### Services

- `UserService`: patient registration and uniqueness rules.
- `HospitalService`: hospital CRUD operations.
- `DepartmentService`: department CRUD operations.
- `DoctorService`: doctor account, specialty, and shift schedule management.
- `ScheduleService`: slot generation, capacity validation, and conflict detection.
- `AppointmentService`: booking, cancellation, rescheduling, history, and analytics.
- `NotificationService`: confirmation, cancellation, reschedule, and reminder notifications.

### Controllers

- `HomeController`: landing page, authentication pages, patient registration, and dashboard redirect.
- `PatientController`: appointment search, booking, cancellation, rescheduling, and history.
- `DoctorController`: doctor dashboard and today’s appointments.
- `AdminController`: hospitals, departments, doctors, statistics, and workload analysis.

### Frontend

- Thymeleaf templates with a pnpm-managed TailwindCSS build.
- Soft hospital-oriented palette using teal, sky, slate, and white surfaces.
- Role-based navigation for patient, doctor, and admin users.

## Authentication and Authorization

- Login uses `nationalId` and password.
- Roles: `PATIENT`, `DOCTOR`, `ADMIN`.
- Passwords are stored using BCrypt.
- CSRF protection is enabled for all forms.

## Notifications

- Email notifications are sent when mail settings exist.
- SMS notifications are logged as simulated notifications.
- Reminder notifications run hourly for upcoming appointments within the configured reminder window.

## Database

Flyway migration `V1__init.sql` creates all tables and relationships.

## Demo Accounts

When `app.demo.seed-enabled=true`, the app seeds demo data on first start.

- Admin login: `90000000001` / `Password123!`
- Patient login: `90000000002` / `Password123!`
- Doctor login: `90000000003` / `Password123!`

## Running

1. Create a MySQL database named `hospital_appointment_system`.
2. Update `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` if needed.
3. Run `pnpm install`.
4. Build the stylesheet with `pnpm run build:css` or keep it updated during UI work with `pnpm run watch:css`.
5. Run `./gradlew bootRun` or `gradlew.bat bootRun` on Windows.