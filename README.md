# DocTime — Medical Appointment Scheduling System

A Java Spring Boot web application for managing medical appointments, doctor schedules, patients, doctors, and administrative workflows.

> **Portfolio edition:** This repository presents a student group project in a personal portfolio format. The original work was developed collaboratively as part of the SLIIT Year 1 Semester 2 OOP project (Group G31). It is not claimed as an individual, independently authored project.

## My contribution

**Function 3 — Appointment Booking & Scheduling**

My primary contribution in the group project was the appointment and scheduling module, including:

- Appointment CRUD operations (create, read, update, delete).
- Appointment ordering by urgency using Java `PriorityQueue`.
- Chronological appointment ordering using Bubble Sort.
- Doctor schedule and available time-slot handling.
- Appointment booking and editing workflows integrated with the application.

The wider application also contains collaboratively developed patient, doctor, user, and admin modules. See the source comments and original group repository for project context and attribution.

## Application Screenshots

### Login Page
![Login Page](Screenshots/login.png)

### Dashboard
![Dashboard](Screenshots/dashboard.png)

### Appointment List
![Appointment List](Screenshots/appointments.png)

### Add Appointment
![Add Appointment](Screenshots/add-appointment.png)


## Features

- Patient registration and profile management.
- Doctor registration and schedule management.
- Appointment booking, editing, listing, and deletion.
- Appointment sorting by urgency and date/time.
- Admin dashboard and user management.
- Thymeleaf-based web pages.
- Text-file-based persistence for this academic prototype.

## Technology stack

- Java 17
- Spring Boot 4.0.5
- Spring MVC
- Thymeleaf
- Maven
- HTML and CSS
- Java Collections (`PriorityQueue`, `List`)

## Project structure

```text
src/main/java/com/healthcare/healthcaremanagement/
├── appointment/     # Appointment model, controller, and service
├── scheduling/      # Doctor schedule and time-slot workflows
├── patient/         # Patient management
├── doctor/          # Doctor management
├── user/             # User management
├── admin/            # Admin management
├── HomeController.java
├── LoginController.java
└── HealthcareManagementApplication.java

src/main/resources/
├── data/             # Local text-file demo data
├── templates/        # Thymeleaf HTML templates
└── static/           # CSS assets
```

## Run locally

### Requirements

- JDK 17 or later
- Git

### Steps

```bash
git clone https://github.com/isuru-theekshana/DocTime.git
cd DocTime
```

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

On macOS/Linux:

```bash
chmod +x mvnw
./mvnw spring-boot:run
```

Open `http://localhost:8080` in your browser.

## Demo data and important limitations

The files under `src/main/resources/data/` contain **synthetic demonstration records only**. The sample credentials in those files are intentionally marked as demo-only and must never be reused for real accounts.

This is an educational prototype, not a production-ready medical system. In particular:

- Authentication currently compares/stores passwords as plain text.
- Data is stored in local text files rather than a production database.
- The application does not yet implement a complete production-grade security model, privacy controls, audit logging, or deployment hardening.
- Do not enter real patient information or deploy this application for real clinical use.

## Original group project

This portfolio edition is based on the collaborative SLIIT Y1S2 Group G31 project. The original group repository is available at:

[SLIIT-2026-Y1S2-G31-Medical-Appointment-Scheduling-System](https://github.com/isuru-theekshana/DocTime.git)

The group project and its contributors are acknowledged. My individual contribution is described above; the remaining modules were developed collaboratively by the group.

## Future improvements

- Add Spring Security and password hashing.
- Replace text-file storage with a relational database and Spring Data JPA.
- Add server-side validation and automated tests for booking conflicts and scheduling rules.
- Improve role-based authorization and protect all state-changing routes.
- Add deployment configuration and screenshots of the application.

---

**Maintained by [Isuru Theekshana](https://github.com/isuru-theekshana)**
