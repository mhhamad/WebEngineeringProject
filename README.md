# University Resource Reservation System

A web application for reserving shared university resources: laboratories, computer workstations, scientific equipment and meeting rooms.

Students and faculty members search for a resource and request a time slot. An administrator approves or rejects the request. Administrators also manage the resources and schedule their maintenance.

## Contents

- [User roles](#user-roles)
- [Technology](#technology)
- [Running the project](#running-the-project)
- [Project structure](#project-structure)
- [Data model](#data-model)
- [How reservations work](#how-reservations-work)
- [Design patterns](#design-patterns)
- [Security](#security)
- [Web pages](#web-pages)
- [REST API](#rest-api)
- [Tests](#tests)
- [Current limitations](#current-limitations)

## User roles

| Role | What they can do |
|---|---|
| `STUDENT` | Search resources open to students, create reservations, view and cancel their own |
| `FACULTY_MEMBER` | Same as a student, but can also see and reserve resources closed to students |
| `LAB_ADMIN` | Manage resources, reservations and maintenance **of their own department only** |
| `SYSTEM_ADMIN` | Manage resources, reservations and maintenance of every department, plus users, faculties and departments |

Public sign-up only accepts `STUDENT` and `FACULTY_MEMBER`. Administrators cannot make reservations.

## Technology

- Java 21, Spring Boot 4.2 (Web MVC, Data JPA, Security, Validation)
- JSP and JSTL for the web pages
- PostgreSQL as the main database, H2 in memory for local development and tests
- Lombok, and Maven through the included wrapper

## Running the project

You need JDK 21. You do not need to install Maven.

### Local profile (recommended for development)

This uses an in-memory H2 database filled with sample data. Everything is reset when the application stops.

Windows (PowerShell):

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=local"
```

Linux, macOS or Git Bash:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

Then open <http://localhost:8080/login> and sign in with one of the sample users. The password for all of them is `Passw0rd!`.

| Email | Role |
|---|---|
| `student@test.local` | `STUDENT` |
| `faculty@test.local` | `FACULTY_MEMBER` |
| `labadmin@test.local` | `LAB_ADMIN` (Computer Science) |
| `admin@test.local` | `SYSTEM_ADMIN` |

### Default profile

Without a profile, the application connects to the shared PostgreSQL database configured in `src/main/resources/application.properties`. Hibernate updates the tables to match the entities (`ddl-auto=update`), so changes to the entities affect everyone who uses that database. No sample data is inserted.

### Settings

| Property | Default | Meaning |
|---|---|---|
| `app.upload-dir` | `uploads/resource-images` | Folder where resource images are stored |
| `spring.servlet.multipart.max-file-size` | `5MB` | Largest accepted image |

## Project structure

```
src/main/java/dev/webEng/project1/
├── Controllers/    REST controllers, and PagesController for the JSP pages
├── Services/       Business rules and permission checks
├── Repositories/   Database access (Spring Data JPA)
├── Models/         Entities, with their enums in Models/enums
├── DTO/            Request and response objects
├── Strategy/       Resource search filters (Strategy pattern)
├── factory/        Resource creation (Factory Method pattern) and its validation
├── security/       Connects the User entity to Spring Security
└── config/         Security rules and the sample data for the local profile
src/main/webapp/WEB-INF/views/   JSP pages
src/main/resources/              Configuration
src/test/                        Tests
```

A request goes through the layers in this order: controller → service → repository → database.

## Data model

```mermaid
erDiagram
    FACULTY ||--o{ DEPARTMENT : has
    DEPARTMENT ||--o{ USER : "belongs to"
    DEPARTMENT ||--o{ RESOURCE : owns
    USER ||--o{ RESERVATION : makes
    RESOURCE ||--o{ RESERVATION : "is reserved by"
    RESOURCE ||--o{ MAINTENANCE_SCHEDULE : has
    RESERVATION ||--o{ APPROVAL_HISTORY : records
    USER ||--o{ APPROVAL_HISTORY : "acts in"
```

`Resource` is an abstract entity holding the common fields: name, location, capacity, status, opening hours and department. Each type has its own table for its extra fields (joined inheritance):

| Type | Entity | Extra fields |
|---|---|---|
| `LABORATORY` | `Laboratory` | Lab number, supervisor, available workstations, supported activities |
| `WORKSTATION` | `ComputerWorkstation` | Specifications, installed software, operating system |
| `EQUIPMENT` | `ScientificEquipment` | Model, serial number, usage instructions, required training |
| `MEETING_ROOM` | `MeetingRoom` | Room number, seating capacity, facilities |

A resource is `AVAILABLE`, `UNAVAILABLE`, `UNDER_MAINTENANCE` or `INACTIVE`.

## How reservations work

```mermaid
stateDiagram-v2
    [*] --> PENDING_APPROVAL : user requests
    PENDING_APPROVAL --> APPROVED : admin approves
    PENDING_APPROVAL --> REJECTED : admin rejects
    PENDING_APPROVAL --> CANCELLED : user or admin cancels
    APPROVED --> CANCELLED : user or admin cancels
    APPROVED --> COMPLETED : admin completes
```

A new reservation is accepted only if:

- it starts in the future, and starts and ends on the same day
- it is within the resource's opening hours (08:00 to 17:00 if the resource has none of its own)
- the resource is `AVAILABLE`, and open to students if the user is a student
- it does not overlap a pending or approved reservation, or scheduled maintenance

Other rules:

- Users can cancel only before the start time.
- Rejecting requires a reason.
- A reservation can be completed only after it has started.
- Maintenance cannot be scheduled over pending or approved reservations.
- Every status change is saved in the approval history: who made it, when, and the reason if one was given.
- Deleting a resource that has reservations or maintenance only sets it to `INACTIVE`, so its history is kept.

**Simultaneous requests.** The resource's database row is locked while a reservation is created or decided. If two users request the same slot at the same moment, the requests run one after the other and only one succeeds.

## Design patterns

**Factory Method** (`factory/`). `ResourceFactory` chooses the factory for the requested type, for example `LaboratoryFactory`. `AbstractResourceFactory` fills in the common fields and each subclass adds its own.

**Strategy** (`Strategy/`). Each search filter is a class that implements `ResourceSearchStrategy` and returns one query condition, or `null` if that filter was not used. `ResourceSearchService` receives all of them from Spring and combines them with AND. A new filter is a new `@Component` class, plus a field in `ResourceSearchCriteria` if it needs new input.

## Security

- Users sign in with email and password. The login is kept in a server-side session, identified by a cookie.
- Passwords are stored as BCrypt hashes.
- `SecurityConfig` restricts URLs by role. The services check roles again, and also check that a lab administrator stays within their own department.
- Blocked users cannot sign in.
- Uploaded images must be JPEG or PNG. This is checked from the file's content, not only its name, and the server chooses the stored file name.

## Web pages

| URL | Page | Access |
|---|---|---|
| `/login`, `/signup` | Sign in and sign up | Everyone |
| `/home` | Dashboard with links for the user's role | Signed-in users |
| `/admin/resources` | Manage resources, images and maintenance | Both admin roles |
| `/admin/reference/faculties` | Manage faculties | `SYSTEM_ADMIN` |
| `/admin/reference/departments` | Manage departments | `SYSTEM_ADMIN` |

## REST API

Requests and responses use JSON unless noted. Paths are case-sensitive. "Admins" means `LAB_ADMIN` (own department only) and `SYSTEM_ADMIN`.

### Authentication: `/api/Auth`

| Method | Path | Purpose | Access |
|---|---|---|---|
| POST | `/signup` | Register and sign in | Everyone |
| POST | `/signin` | Sign in | Everyone |
| POST | `/Logout` | Sign out and redirect to `/login` | Signed in |
| GET | `/me` | Current user | Signed in |

Sign-up body:

```json
{
  "name": "Sample Student",
  "email": "sample@example.com",
  "password": "at-least-8-characters",
  "Department_Id": 1,
  "University_Id": 123456,
  "role": "STUDENT"
}
```

### Browsing resources: `/api/resources`

| Method | Path | Purpose | Access |
|---|---|---|---|
| GET | `/search` | Search resources | Signed in |
| GET | `/{id}` | Resource details | Signed in |
| GET | `/{id}/image` | Resource image | Signed in |

Search parameters, all optional: `name`, `type`, `facultyId`, `departmentId`, `location`, `minCapacity`, `status`, `specifications`, and `start` with `end` to find resources that are free in that period.

```
GET /api/resources/search?type=LABORATORY&minCapacity=20&start=2027-02-01T10:00:00&end=2027-02-01T12:00:00
```

Results depend on the role. Students see only resources open to them, and only administrators see `INACTIVE` ones.

### Reservations: `/api/reservations`

For `STUDENT` and `FACULTY_MEMBER`.

| Method | Path | Purpose |
|---|---|---|
| POST | `/` (no trailing slash) | Request a reservation |
| GET | `/mine` | List my reservations |
| GET | `/{id}` | One of my reservations |
| PATCH | `/{id}/cancel` | Cancel my reservation |

```json
{
  "resourceId": 3,
  "startTime": "2027-02-01T10:00:00",
  "endTime": "2027-02-01T12:00:00",
  "purpose": "Study"
}
```

### Reservation decisions and maintenance: `/api/lab-admin`

For admins.

| Method | Path | Purpose |
|---|---|---|
| GET | `/reservations` | List reservations, optionally with `?status=` |
| GET | `/reservations/{id}/history` | Status changes of a reservation |
| PATCH | `/reservations/{id}/approve` | Approve |
| PATCH | `/reservations/{id}/reject` | Reject, with body `{"reason": "..."}` |
| PATCH | `/reservations/{id}/cancel` | Cancel, reason optional |
| PATCH | `/reservations/{id}/complete` | Mark as completed |
| GET | `/statistics` | Number of reservations by status |
| GET, POST | `/resources/{id}/maintenance` | List or schedule maintenance |

### Managing resources: `/api/admin/resources`

For admins.

| Method | Path | Purpose |
|---|---|---|
| GET | `/` (no trailing slash) | List resources, with the same filters as search |
| POST | `/` (no trailing slash) | Create a resource |
| GET | `/{id}` | Resource details |
| PATCH | `/{id}` | Change only the fields that are sent |
| DELETE | `/{id}` | Delete or deactivate |
| PATCH | `/{id}/status` | Change the status |
| POST | `/{id}/image` | Upload an image (multipart, field `file`) |
| GET | `/{id}/reservations` | Reservation history |
| GET | `/{id}/utilization` | Reservations by status and reserved hours |

The same operations are also available under `/api/resources`, where the GET requests start with `/api/resources/admin`.

### Users: `/api/users`

| Method | Path | Purpose | Access |
|---|---|---|---|
| GET, PATCH | `/me` | View or edit my profile | Signed in |
| GET | `/` (no trailing slash) | List users | `SYSTEM_ADMIN` |
| GET, PATCH, DELETE | `/{id}` | View, edit or delete a user | `SYSTEM_ADMIN` |
| PATCH | `/{id}/block`, `/{id}/unblock` | Block or unblock a user | `SYSTEM_ADMIN` |

### Faculties and departments: `/api`

| Method | Path | Purpose | Access |
|---|---|---|---|
| GET | `/faculties` | List faculties | Everyone |
| GET | `/faculties/{id}/departments` | Departments of a faculty | Everyone |
| POST | `/faculties` | Create a faculty | `SYSTEM_ADMIN` |
| PATCH, DELETE | `/faculties/{id}` | Rename or delete a faculty | `SYSTEM_ADMIN` |
| GET, POST | `/departments` | List or create departments | `SYSTEM_ADMIN` |
| PATCH, DELETE | `/departments/{id}` | Edit or delete a department | `SYSTEM_ADMIN` |

For faculties, the request body is the name as plain text, not a JSON object.

### Common error codes

| Code | Meaning |
|---|---|
| 400 | Invalid input |
| 403 | Not signed in, or not allowed |
| 404 | Not found, or not visible to this user |
| 409 | Conflict, such as an overlapping reservation or a duplicate name |
| 413, 415 | Image too large, or not a JPEG or PNG |

## Tests

```bash
./mvnw test
```

On Windows PowerShell, use `.\mvnw.cmd test`. The tests use the `local` profile, so they never touch the shared database. They cover reservation rules, simultaneous requests, administrator decisions, resource management, search, image upload and access by role.

## Current limitations

- Searching, reserving and approving have no web pages yet. They work through the REST API, and the dashboard links to some of the raw API responses.
- Opening a protected page without signing in returns a 403 error instead of redirecting to `/login`.
- CSRF protection is turned off.
