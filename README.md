# ApplyTrack

ApplyTrack is a session-based job application tracker for students and job seekers. It keeps applications, recruiter details, interview dates, and notes in one private workspace, with a dashboard to make progress easy to understand.

## Features

- Account registration, login, and logout with BCrypt password hashing.
- Private, per-user application data with ownership checks on every application operation.
- Application create, read, update, and delete flows.
- Track company, job title, location, salary, applied date, status, posting URL, recruiter, interview date and details, and notes.
- Search by company or role; filter by status and company; sort by applied date, company, or interview date; paginate results.
- Dashboard totals and status distribution are calculated from the database.
- Upcoming and past-due interview views.
- Analytics charts, profile editing, form validation, and responsive layouts.
- H2 console for local development.

## Technologies

- Java 25
- Spring Boot 4.2.0
- Spring MVC, Spring Security, Spring Data JPA, Hibernate, Bean Validation
- Thymeleaf
- H2 (file-backed by default)
- Maven Wrapper
- Chart.js for dashboard visualizations

## Architecture

The application uses a layered Spring architecture:

```text
com.applytrack.applytrack
├── config       Security configuration
├── controller   MVC routes and view models
├── dto          Validated form objects
├── model        JPA entities and application status
├── repository   Spring Data repositories and scoped queries
└── service      Registration, application, and dashboard logic
```

Thymeleaf templates are in `src/main/resources/templates`; shared responsive styles are in `src/main/resources/static/css/app.css`.

## Database

`AppUser` has a one-to-many relationship with `JobApplication`. Each application has a required foreign key to its owner. Application lookups, list queries, counts, updates, and deletes are scoped by the authenticated user's ID.

The default H2 database is stored in `./data/applytrack` and survives application restarts. Hibernate updates the local schema on startup. The H2 console is disabled by default and the production profile keeps it disabled. Only the `dev` profile permits unauthenticated console access and exempts its requests from CSRF; it also restricts console access to local requests. To enable it locally, start the app with `SPRING_PROFILES_ACTIVE=dev`; the console is then available at [http://localhost:8080/h2-console](http://localhost:8080/h2-console). Use JDBC URL `jdbc:h2:file:./data/applytrack`, username `sa`, and a blank password.

Database values can be overridden with environment variables:

| Variable | Default |
| --- | --- |
| `DB_URL` | `jdbc:h2:file:./data/applytrack;DB_CLOSE_ON_EXIT=FALSE` |
| `DB_DRIVER` | `org.h2.Driver` |
| `DB_USERNAME` | `sa` |
| `DB_PASSWORD` | empty |

To switch to MySQL, add a compatible MySQL JDBC driver, set `DB_DRIVER` to `com.mysql.cj.jdbc.Driver`, and provide a MySQL JDBC URL and credentials. Use schema migrations and keep the H2 console disabled in production.

## Requirements

- JDK 25
- No separate database installation is required for the default H2 configuration.

## Run locally

From the project root on Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

On macOS or Linux:

```bash
./mvnw spring-boot:run
```

Open [http://localhost:8080](http://localhost:8080), create an account, and add your first application.

To run with the local H2 console enabled in PowerShell:

```powershell
$env:SPRING_PROFILES_ACTIVE = "dev"
.\mvnw.cmd spring-boot:run
```

Run the test suite and verification:

```powershell
.\mvnw.cmd verify
```

## Screenshots

Add current screenshots of the landing page, dashboard, application list, and interview calendar here.

## Future improvements

- MySQL/PostgreSQL deployment profile and versioned schema migrations.
- Email reminders for interviews and follow-ups.
- CSV import/export and richer job-search analytics.
- Automated browser tests and deployment pipeline.

## Security notes

Passwords are stored as BCrypt hashes. Spring Security protects authenticated routes and retains CSRF protection for application forms. The H2 console is intentionally available for local development only and should not be exposed in production.
