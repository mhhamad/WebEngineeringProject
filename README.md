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
- [Tests](#tests)
- [Current limitations](#current-limitations)

## User roles

| Role | What they can do |
|---|---|
| `STUDENT` | Search resources open to students, create reservations, view and cancel their own |
| `FACULTY_MEMBER` | Same as a student, but can also see and reserve resources closed to students |
| `LAB_ADMIN` | Manage resources, reservations and maintenance **of their own department only** |
| `SYSTEM_ADMIN` | Manage resources, reservations and maintenance of every department, plus users, faculties, departments, resource categories and system settings |

Public sign-up only accepts `STUDENT` and `FACULTY_MEMBER`. A system administrator can then change a user's role on the Users page. Administrators cannot make reservations.

## Technology

- Java 21, Spring Boot 4.2 (Web MVC, Data JPA, Security, Validation)
- JSP and JSTL for the web pages
- PostgreSQL (hosted on Neon) as the database, and H2 in memory for the tests only
- Lombok, and Maven through the included wrapper

## Running the project

You need JDK 21 and an internet connection for the database. You do not need to install Maven.

Windows (PowerShell):

```powershell
.\mvnw.cmd spring-boot:run
```

Linux, macOS or Git Bash:

```bash
./mvnw spring-boot:run
```

Then open <http://localhost:8080>.

The application connects to the shared PostgreSQL database configured in `src/main/resources/application.properties`. Hibernate updates the tables to match the entities (`ddl-auto=update`), so changes to the entities affect everyone who uses that database.

### The first system administrator

Sign-up cannot create administrators. In a new database, sign up normally and then run this once:

```sql
UPDATE users SET role = 'SYSTEM_ADMIN' WHERE email = 'your-email';
```

That account can then give other users an administrator role on the Users page.

### Configuration

| Property | Default | Meaning |
|---|---|---|
| `app.upload-dir` | `uploads/resource-images` | Folder where resource images are stored |
| `spring.servlet.multipart.max-file-size` | `5MB` | Largest accepted image |

A system administrator can change these on the Settings page, without a restart:

| Setting | Default | Meaning |
|---|---|---|
| Registration open | Yes | Whether new users can sign up |
| Allowed email domain | Blank | Blank accepts any email. `just.edu.jo` accepts only that domain and its subdomains |
| Maximum reservation length | 24 hours | Longest single reservation |

## Project structure

```
src/main/java/dev/webEng/project1/
├── Controllers/    Web pages and forms
├── Services/       Business rules and permission checks
├── Repositories/   Database access (Spring Data JPA)
├── Models/         Entities, with their enums in Models/enums
├── DTO/            Form objects and their validation
├── Strategy/       Resource search filters (Strategy pattern)
├── factory/        Resource creation (Factory Method pattern)
├── security/       The signed-in user
└── config/         Sign-in, sign-out and access rules
src/main/webapp/WEB-INF/views/   JSP pages
src/main/webapp/WEB-INF/tags/    Parts shared by the pages, such as the layout (page.tag)
src/main/resources/              Configuration, and the stylesheet in static/css/
src/test/                        Tests, with their own sample data and configuration
```

A request goes through the layers in this order: controller → service → repository → database.

Every form works the same way: the controller calls a service through `FormHelper`, then redirects to a page that shows the success message or the reason for the refusal.

## Data model

```mermaid
ERDiagram
    FACULTY ||--o{ DEPARTMENT : has
    DEPARTMENT ||--o{ USER : "belongs to"
    DEPARTMENT ||--o{ RESOURCE : owns
    USER ||--o{ RESERVATION : makes
    RESOURCE ||--o{ RESERVATION : "is reserved by"
    RESOURCE ||--o{ MAINTENANCE_SCHEDULE : has
    RESOURCE_CATEGORY |o--o{ RESOURCE : groups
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

The four types are fixed, because each has its own fields and factory. Categories are free labels that a system administrator creates, such as "Research", and a resource can have one or none.

The system settings are one row in their own table. Reservations, maintenance and resources have indexes on the columns used for overlap checks and searches.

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
- it is not longer than the maximum in the system settings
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

**Transactions.** A reservation and its approval history are saved in one transaction. If either fails, neither is saved.

## Design patterns

**Factory Method** (`factory/`). `ResourceFactory` chooses the factory for the requested type, for example `LaboratoryFactory`. Each factory extends `AbstractResourceFactory`: its factory method `newResource()` creates the right class, and `checkRequiredFields()` checks the fields that this type needs.

**Strategy** (`Strategy/`). Each search filter is a class that implements `ResourceSearchStrategy` and returns one query condition, or `null` if that filter was not used. `ResourceSearchService` receives all of them from Spring and combines them with AND. A new filter is a new `@Component` class, plus a field in `ResourceSearchCriteria` if it needs new input.

## Security

- Users sign in with email and password. Spring Security keeps the login in the `HttpSession`, and signing out invalidates that session.
- Passwords are stored as BCrypt hashes.
- `SecurityConfig` restricts URLs by role. The services check roles again, and also check that a lab administrator stays within their own department.
- Signed-out visitors are redirected to `/login`.
- Blocked users cannot sign in, and a session that is already open stops working on its next request. Role changes also apply immediately.
- System administrators cannot block, delete or change the role of their own account.
- Text entered by users is escaped in the pages, and database queries use parameters.
- Uploaded images must be JPEG or PNG. This is checked from the file's content, not only its name, and the server chooses the stored file name.

## Web pages

| URL | Page | Access |
|---|---|---|
| `/login`, `/signup` | Sign in and sign up | Everyone |
| `/home` | Dashboard with links for the user's role | Signed-in users |
| `/resources` | Search resources with any combination of filters | Signed-in users |
| `/resources/{id}` | Details and times already taken, with the reservation form for students and faculty members | Signed-in users |
| `/profile` | View my details, change my name, email and password | Signed-in users |
| `/reservations` | My upcoming and past reservations, cancel | `STUDENT`, `FACULTY_MEMBER` |
| `/admin/reservations` | Statistics, and reservations by status | Both admin roles |
| `/admin/reservations/{id}` | Approve, reject, cancel or complete, and the approval history | Both admin roles |
| `/admin/resources` | Create, edit and delete resources, change status, upload images | Both admin roles |
| `/admin/resources/{id}` | Utilization, reservation history and maintenance of a resource | Both admin roles |
| `/admin/users` | View users, set roles, block, unblock, delete | `SYSTEM_ADMIN` |
| `/admin/reference/faculties` | Manage faculties | `SYSTEM_ADMIN` |
| `/admin/reference/departments` | Manage departments | `SYSTEM_ADMIN` |
| `/admin/categories` | Manage resource categories | `SYSTEM_ADMIN` |
| `/admin/settings` | System settings | `SYSTEM_ADMIN` |

## Tests

```bash
./mvnw test
```

On Windows PowerShell, use `.\mvnw.cmd test`. The tests use an in-memory H2 database with their own sample data (`src/test/resources/config/application.properties`), so they never touch the shared database.

| What is tested | Test class |
|---|---|
| Registration and login | `AuthServiceTest`, `PagesAccessTest`, `WorkflowTest` |
| Role-based access | `PagesAccessTest` |
| Resource creation with the Factory pattern | `ResourceAdminServiceTest` |
| Searching with the Strategy pattern | `ResourceSearchServiceTest` |
| Reservation and cancellation | `ReservationServiceTest`, `ReservationAdminServiceTest`, `WorkflowTest` |
| Prevention of overlapping reservations | `ReservationServiceTest`, `WorkflowTest` |
| Simultaneous reservation requests | `ReservationConcurrencyTest` |
| Transaction integrity | `TransactionIntegrityTest` |
| User management and profiles | `UserServiceTest` |
| Image upload | `ResourceImageServiceTest`, `PagesAccessTest` |

`WorkflowTest` goes through the whole process in the web pages: register, search, reserve, approve, reject, cancel and block.

## Current limitations

- Forms have no CSRF tokens. The session cookie is `SameSite=Lax`, so browsers do not send it with forms submitted from other sites.
- Email addresses are not verified by sending a message.
- Resource images are stored on the computer that runs the application, not in the database. Another computer using the same database does not show them.
