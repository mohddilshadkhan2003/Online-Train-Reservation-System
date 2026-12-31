# RailEase — Online Train Reservation System

RailEase is a learning/demo web application for managing train reservations. A signed-in user can create a booking, browse or search the reservation list, and cancel a reservation. The application is built with Java 17, Spring Boot, Thymeleaf, Spring Data JPA, and an in-memory H2 database.

> **Project status:** This is a local demonstration, not a production booking platform. It does not connect to a railway inventory or payment provider. Authentication uses seeded demo accounts and is not production-grade; see [Security and limitations](#security-and-limitations).

## What the application does

- Presents a browser-based login page and reservation dashboard.
- Seeds two demo users and six sample trains on startup.
- Lets an authenticated user create a reservation with a generated PNR.
- Lists reservations and searches by PNR, passenger, source, destination, or train number.
- Lets an authenticated user cancel a reservation.
- Stores data in an embedded, in-memory H2 database. Data is reset when the application stops.

The UI is server-rendered with Thymeleaf templates and Bootstrap loaded from a CDN. There is no separate frontend build or REST API.

## Architecture and components

```mermaid
flowchart LR
    Browser[Browser] --> Controller[ReservationController]
    Controller --> Service[ReservationService]
    Service --> Repositories[Spring Data JPA repositories]
    Repositories --> Entities[User, Train, Reservation entities]
    Repositories --> H2[(H2 in-memory database)]
    Controller --> Views[Thymeleaf templates]
```

| Component | Location | Responsibility |
| --- | --- | --- |
| Application entry point | `RailwayReservationWebApplication.java` | Starts the Spring Boot web application. |
| MVC controller | `controller/ReservationController.java` | Handles login, dashboard, booking, cancellation, and logout requests. |
| Service | `service/ReservationService.java` | Authenticates demo users, validates booking input, creates PNRs, searches, and cancels bookings. |
| Domain entities | `model/` | JPA models for users, trains, and reservations. |
| Repositories | `repository/` | Spring Data JPA persistence and reservation search. |
| Startup seed data | `config/DataSeeder.java` | Adds demo accounts and sample trains when missing. |
| Web views | `src/main/resources/templates/` | Thymeleaf login and dashboard pages. |
| Application configuration | `src/main/resources/application.properties` | Port, H2 datasource, JPA, and Thymeleaf settings. |
| Automated tests | `src/test/java/` | Unit tests for reservation service behavior. |

`RailwayReservationApp.java` is an older standalone Swing prototype. It is not the web application's entry point and is not covered by the web application's tests; use `RailwayReservationWebApplication` to run RailEase.

## Requirements

- JDK 17 or newer
- Apache Maven 3.8 or newer
- Git (to clone the repository)

Confirm your local tools:

```bash
java -version
mvn -version
```

## Run locally

```bash
git clone https://github.com/mohddilshadkhan2003/Online-Train-Reservation-System.git
cd Online-Train-Reservation-System
mvn spring-boot:run
```

Open [http://localhost:8080](http://localhost:8080) in a browser. Both `/` and `/login` display the login page.

### Demo accounts

| Username | Password |
| --- | --- |
| `admin` | `admin123` |
| `traveler` | `welcome123` |

These are public demo credentials created by `DataSeeder`; do not reuse them outside a local demo.

## Build and test

Run the automated tests and package the application:

```bash
mvn verify
```

Run only the tests:

```bash
mvn test
```

Start the packaged application:

```bash
java -jar target/railway-reservation-1.0.0.jar
```

The repository includes a GitHub Actions workflow that runs `mvn verify` on pushes and pull requests using Java 17.

## Main web routes

| Method | Route | Purpose |
| --- | --- | --- |
| `GET` | `/` or `/login` | Show the login page. |
| `POST` | `/login` | Authenticate a seeded demo user. |
| `GET` | `/dashboard` | Show reservations; accepts an optional `keyword` query parameter. |
| `POST` | `/dashboard/book` | Create a reservation. |
| `POST` | `/dashboard/cancel/{pnr}` | Cancel a reservation by PNR. |
| `GET` | `/logout` | Invalidate the current session. |
| `GET` | `/h2-console` | Open the local H2 database console. |

The H2 console uses the in-memory datasource configured in `application.properties` (`jdbc:h2:mem:railease`, username `sa`, blank password). It is intended only for local development.

## Repository layout

```text
.
├── pom.xml
├── README.md
├── .github/
│   └── workflows/
│       └── maven.yml
└── src/
    ├── main/
    │   ├── java/com/railway/
    │   │   ├── config/
    │   │   ├── controller/
    │   │   ├── model/
    │   │   ├── repository/
    │   │   ├── service/
    │   │   └── RailwayReservationWebApplication.java
    │   └── resources/
    │       ├── application.properties
    │       └── templates/
    └── test/
        └── java/com/railway/service/
```

## Security and limitations

- This demo does not use Spring Security. Login state is maintained in an HTTP session, and all signed-in users can view and cancel reservations.
- Demo passwords are stored as plain text in the startup seed code. Do not deploy this application or expose it to an untrusted network as-is.
- The database is in memory, so all bookings are lost on restart. The H2 console is enabled for local development.
- There is no seat inventory, availability check, payment processing, registration flow, or role-based authorization.
- Train-name suggestions in the page are a small sample list, not a live schedule.
- Bootstrap is fetched from a CDN, so the page's styling requires network access.

## Contributing

1. Create a focused branch for your change.
2. Add or update tests for behavior changes.
3. Run `mvn verify` before opening a pull request.
4. Describe the behavior changed and any remaining limitations.

## License

No license file is currently provided. Contact the repository owner before redistributing or reusing this project.
