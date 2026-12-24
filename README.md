# Happy Paws — pet shop web system

[![CI](https://github.com/Paulzzrx/petshop-web/actions/workflows/ci.yml/badge.svg)](https://github.com/Paulzzrx/petshop-web/actions/workflows/ci.yml)

A server-rendered web system for a small pet shop: tutors (pet owners), pets, services with prices, appointments and a simple revenue report.
Built with **Java 21, Spring Boot 3.5, Spring MVC + Thymeleaf, Spring Security and Spring Data JPA**.
No JavaScript framework: every page is HTML rendered on the server, styled with Bootstrap 5 served from a WebJar (no CDN).

![Dashboard](docs/screenshots/01-dashboard.png)

## Features

- **Login with roles** — custom login page, passwords stored as BCrypt hashes, CSRF protection on every form.
- **Dashboard** — today's schedule with quick "Done" / "Cancel" buttons and counters.
- **Tutors** — create, edit, delete, search by name or phone, pagination (10 per page).
- **Pets** — belong to a tutor; species, breed, birth date (shows age), weight.
- **Services** — bath, grooming, vaccine...; price and duration; can be deactivated instead of deleted.
- **Appointments** — book a service for a pet in a 30-minute slot (08:00–18:00). Rules:
  - the same slot cannot be booked twice (canceled appointments free the slot);
  - no bookings in the past, no inactive services;
  - status flow: `SCHEDULED → DONE` or `SCHEDULED → CANCELED` (finished ones cannot change);
  - the price is copied at booking time, so later price changes don't rewrite history.
- **Revenue report** — revenue per month, counting only `DONE` appointments.
- **Validation** — Bean Validation messages next to each field; business-rule errors shown at the top of the form; success/error flash messages after redirects.
- **Error pages** — friendly 403 and 404 pages.

## Roles

| Role  | Can do |
|-------|--------|
| STAFF | Dashboard, tutors, pets, appointments |
| ADMIN | Everything STAFF does **plus** `/admin/**`: services & prices, staff users (create, enable/disable) and the revenue report |

Rules are in [`SecurityConfig`](src/main/java/io/github/paulzzrx/petshop/config/SecurityConfig.java). A STAFF user opening an admin URL gets **403**; an anonymous user is redirected to `/login`.

## Demo users (DEMO ONLY)

| Username | Password   | Role  |
|----------|------------|-------|
| `admin`  | `admin123` | ADMIN |
| `staff`  | `staff123` | STAFF |

These are seeded by `data.sql` for local testing only. They are public in this repository — never use them in a real deployment.

## Tech stack

| Layer | Technology |
|-------|-----------|
| Language | Java 21 |
| Framework | Spring Boot 3.5 (Spring MVC) |
| Views | Thymeleaf (layout with fragments) + `thymeleaf-extras-springsecurity6` |
| UI | Bootstrap 5.3 via WebJars + a small custom CSS |
| Security | Spring Security form login, BCrypt, roles, CSRF |
| Data | Spring Data JPA (Hibernate) + H2 file database in `./data` |
| Validation | Jakarta Bean Validation |
| Tests | JUnit 5, Mockito, AssertJ, MockMvc (`@WebMvcTest`), `spring-security-test` |
| Build / CI | Maven wrapper, GitHub Actions |

## How to run

Requirements: **JDK 21**. Maven is not needed (the wrapper downloads it).

```bash
./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run
```

Open <http://localhost:8080> and log in with one of the demo users.

Other useful commands:

```bash
./mvnw verify                                   # compile + run all tests
./mvnw package && java -jar target/petshop-web-0.0.1-SNAPSHOT.jar
java -jar target/petshop-web-0.0.1-SNAPSHOT.jar --server.port=8090   # another port
```

**Database:** H2 saves the data in `./data/petshop.mv.db` (gitignored), so it survives restarts.
`data.sql` only inserts the demo data when the database has no users yet (first start).
Demo appointment dates are relative to that first start, so the dashboard has something "today".
To start over, stop the app and delete the `data/` folder.

## Screenshots

| | |
|---|---|
| Dashboard (today's schedule) ![Dashboard](docs/screenshots/01-dashboard.png) | Tutors with search and pagination ![Tutors](docs/screenshots/02-tutors.png) |
| Double booking blocked on the booking form ![Booking](docs/screenshots/03-double-booking-blocked.png) | Revenue per month (admin) ![Revenue](docs/screenshots/04-revenue-report.png) |

## Project structure

```
src/main/java/io/github/paulzzrx/petshop
├── PetshopApplication.java        # entry point
├── config/                         # SecurityConfig (URL rules, login, BCrypt), AppConfig (Clock)
├── controller/                     # Dashboard, Login, Tutor, Pet, Appointment controllers
│   └── admin/                      # ServiceType, User and Report controllers (/admin/**)
├── dto/                            # *Form classes bound to HTML forms + MonthlyRevenue record
├── model/                          # JPA entities: Tutor, Pet, ServiceType, Appointment, AppUser + enums
├── repository/                     # Spring Data JPA interfaces
└── service/                        # business rules, BusinessException, NotFoundException,
                                    # DatabaseUserDetailsService (loads users for login)
src/main/resources
├── application.properties          # H2 file DB, JPA, fixed English locale
├── data.sql                        # demo data (first start only)
├── messages.properties             # conversion error messages ("Enter a valid number")
├── static/css/app.css, static/img/ # custom styles and logo
└── templates/
    ├── fragments/layout.html       # head, navbar, flash messages, pager, footer
    ├── login.html, dashboard.html, error.html, error/403.html, error/404.html
    ├── tutors/, pets/, appointments/
    └── admin/services/, admin/users/, admin/reports/
```

Request flow: **Controller** (HTTP, model, redirect) → **Service** (rules, transactions) → **Repository** (database).
Controllers never talk to repositories directly, and forms (`dto/*Form`) are separate from entities.

## Tests

`./mvnw verify` runs **28 tests**:

| Class | Type | What it checks |
|-------|------|----------------|
| `AppointmentServiceTest` (10) | Mockito unit test | free slot is booked with price snapshot, double booking blocked, past / off-slot / closed-hours / inactive-service rejected, status transitions, time slots |
| `ReportServiceTest` (2) | Mockito unit test | revenue grouped by month, newest first |
| `TutorAndUserServiceTest` (3) | Mockito unit test | tutor with pets cannot be deleted, passwords stored as BCrypt, admin cannot disable own account |
| `SecurityTest` (8) | `@WebMvcTest` + MockMvc | anonymous → login, login page public, STAFF → 403 on `/admin/**`, ADMIN allowed, CSRF required, form login success and failure |
| `FormValidationTest` (4) | `@WebMvcTest` + MockMvc | field errors re-render the form, valid form redirects with flash, booking business error shown on the form |
| `PetshopApplicationTests` (1) | `@SpringBootTest` | whole app starts on an in-memory H2 and `data.sql` runs |

Booking rules use an injected `Clock`, so tests can fix "now" instead of depending on the real date.

## What I learned

- How a server-rendered MVC app works in Spring: `@Controller` + `Model` + Thymeleaf templates, and the **Post/Redirect/Get** pattern with flash attributes.
- Binding forms to separate form classes with `th:object` / `th:field`, and showing `BindingResult` errors per field and per form.
- Spring Security form login with users from the database (`UserDetailsService`), BCrypt, role-based URL rules, CSRF tokens added automatically by Thymeleaf, and `sec:authorize` in templates.
- JPA relationships (`@ManyToOne` / `@OneToMany(mappedBy)`), lazy loading, derived query methods and `Page`/`Pageable` for pagination.
- Testing the web layer with `@WebMvcTest` and mocked services, and unit testing rules with Mockito and a fixed `Clock`.
- Seeding a file database safely (idempotent `data.sql`) and serving Bootstrap from a WebJar instead of a CDN.

## Next steps

- Detect overlapping appointments using the service duration (today only exact slots are compared).
- A database unique constraint (or locking) so two simultaneous requests can't book the same slot.
- Weekly calendar view of appointments.
- Pet medical history / vaccine records with reminders.
- Change-password page and "reset password" for admins.
- Flyway migrations and a PostgreSQL profile instead of `ddl-auto=update`.
- Integration tests with `@DataJpaTest` for the repository queries.

## License

[MIT](LICENSE) © 2026 Paulo Santos
