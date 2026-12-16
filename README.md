# Concert Ticket Hub

A Spring Boot concert-ticketing app created in `TESTPROJECT`, using the data model and booking rules from `java-t2`. It includes a Thymeleaf website and a JWT-protected REST API.

The website intentionally uses mostly browser-default HTML styling, matching the simple presentation of T-2.

## Run locally

Requirements: Java 25. Open PowerShell in `TESTPROJECT` and use its Maven wrapper:

```powershell
.\mvnw.cmd spring-boot:run
```

The default database is a file-backed H2 database in `data\concert-ticket-hub`, so the app does not require MySQL to start. Sample performers, upcoming concerts, and ticket types are created the first time the app runs. Register an account from the home page to make bookings.

To run tests:

```powershell
.\mvnw.cmd test
```

## MySQL configuration

Run the optional setup statements in `src\main\resources\SQL\Create Concert Database.SQL`, then set the connection values before launch:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/ConcertTicketHub"
$env:DB_USERNAME = "concert_app"
$env:DB_PASSWORD = "your-private-password"
$env:JWT_SECRET = "a-private-secret-of-at-least-32-characters"
$env:SESSION_COOKIE_SECURE = "true"
.\mvnw.cmd spring-boot:run
```

For a deployed environment, use a managed database, use a unique least-privilege database account, replace `JWT_SECRET`, enable HTTPS, and set `THYMELEAF_CACHE=true`. Build a deployable jar with `.\mvnw.cmd clean package` and run it with `java -jar target\testproject-1.0.0.jar`. Do not commit credentials.

## Website features

- Search future concerts by concert or performer; concerts on today's date are not offered.
- Register with validated username/email and matching password fields.
- Secure password hashing, generic login errors, and a 15-minute lock after five failed attempts.
- Session-based access to ticket purchase and ticket-list pages.
- Ticket type selection, one-to-nine quantity limits, and ownership-checked cancellation.
- CSRF tokens on browser form submissions and defensive browser security headers.
- Central validation feedback, structured application logging, and sample catalogue data.

## REST API

OpenAPI documentation: `http://localhost:8080/swagger-ui.html`

1. `POST /api/v1/auth/token` with `{"username":"...","password":"..."}` to obtain a short-lived bearer token.
2. Send `Authorization: Bearer <access_token>` for the remaining `/api/v1/**` routes.
3. Use `GET /api/v1/concerts`, `GET /api/v1/tickets`, `POST /api/v1/tickets`, or `DELETE /api/v1/tickets/{id}`.

API booking requests contain `concertId`, `ticketTypeId`, and `quantity`. The server derives the account from the signed token, so a client cannot choose another user's account ID.
