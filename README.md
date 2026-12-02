# EdfaAly (ادفعلي)

Digital fare payment for shared rides. The driver shows a QR code (or a short code), the rider pays from the app, and the money lands in the driver's in-app wallet instantly. There are three roles: rider, driver and admin.

> [!NOTE]
> Demo / proof of concept. It is **not deployed**: it runs locally. Payments are simulated (see [Known limitations](#known-limitations)).

## How it works

1. The driver registers (the licence plate becomes the driver's short code), starts a trip and shows the QR code.
2. The rider scans the QR code or types the short code, then pays from the wallet (or an external wallet).
3. The driver's wallet is credited immediately. Both sides get a history entry and a notification, and the rider can rate the ride.
4. The admin follows everything on a web dashboard.

## Architecture

    Android app (rider / driver) --REST + JWT--> Spring Boot backend --> PostgreSQL
    Admin dashboard (web, served by the backend) -----^

The backend is layered: controllers, then services, then repositories, then entities. There are 7 tables: users, wallets, trips, transactions, qr_codes, feedback and notifications.

**Stack:** Java 17, Spring Boot 3.3, Spring Security with JWT, JPA/Hibernate, PostgreSQL 16 (Docker), Android (Java, Retrofit), JUnit 5 and Mockito, Selenium, Appium, Postman/newman, GitHub Actions.

## Repository structure

    backend/    Spring Boot REST API + admin dashboard
    android/    Android app source (the app/ module)
    tests/      selenium/ (dashboard UI) and appium/ (Android UI)
    database/   PostgreSQL schema.sql and seed.sql
    postman/    API collection
    docs/       test case document and notes
    .github/    CI workflow

## Prerequisites

- JDK 17 or newer, and Maven
- Docker Desktop (it must be running)
- Google Chrome (for the Selenium tests)
- Postman, or Node.js for newman (for the API tests)

## Quick start

### 1. Database (PostgreSQL in Docker)

> [!IMPORTANT]
> For local development and testing we use the **PostgreSQL database running in Docker**. The backend's default settings already match it: host `localhost`, port `5432`, database `edfaaly_db`, user `postgres`, password `postgres`.

First time only, create the container:

    docker run --name edfaaly-pg -e POSTGRES_PASSWORD=postgres -e POSTGRES_DB=edfaaly_db -p 5432:5432 -d postgres:16

Next times, just start it:

    docker start edfaaly-pg

Load (or reset) the tables and demo data:

    docker exec -i edfaaly-pg psql -U postgres -d edfaaly_db < database/schema.sql
    docker exec -i edfaaly-pg psql -U postgres -d edfaaly_db < database/seed.sql

`schema.sql` drops and recreates every table, so use it only on this local test database. These commands are written for Git Bash. In PowerShell, replace `< file` with `Get-Content file | docker exec -i ...`.

### 2. Backend

    cd backend
    mvn spring-boot:run

Wait for the "Started EdfaalyBackendApplication" line.

### 3. Admin dashboard

Open http://localhost:8080/dashboard/ and log in.

### Demo accounts (seed data)

| Role | Phone | Password | Notes |
|---|---|---|---|
| Admin | 01000000000 | admin123 | dashboard login |
| Driver | 01000000011 | password123 | Ahmed Hassan, plate / short code ABC1234 |
| Driver | 01000000012 | password123 | Mohamed Ali, plate / short code XYZ987 |
| Rider | 01000000013 | password123 | Sara Rider, wallet 300 EGP |
| Rider | 01000000014 | password123 | Mona Khaled, wallet 50 EGP |

These are demo credentials only.

## Configuration

Settings are in `backend/src/main/resources/application.properties`. They can be overridden with environment variables:

| Variable | Purpose |
|---|---|
| `SPRING_DATASOURCE_URL` / `SPRING_DATASOURCE_USERNAME` / `SPRING_DATASOURCE_PASSWORD` | Database connection |
| `APP_JWT_SECRET` | Secret that signs login tokens |

The JWT secret in the repo is a placeholder and the database password is `postgres`. Both are for local use only. Set real values before any real deployment.

## API overview

Everything under `/api/auth/**` and the dashboard pages is public. `/api/admin/**` needs the ADMIN role, `/api/driver/**` needs the DRIVER role, and everything else needs a login token (`Authorization: Bearer <token>`). The Postman collection (`postman/EdfaAly.postman_collection.json`) is the best reference.

| Area | Endpoints |
|---|---|
| Auth | `POST /api/auth/register`, `POST /api/auth/login` |
| Driver | `GET /api/driver/qrcode`, `POST /api/driver/qrcode/regenerate`, `GET /api/driver/profile` |
| Trips | `POST /api/trips/start`, `GET /api/trips/active`, `POST /api/trips/end` |
| Payment | `POST /api/payment/resolve-driver`, `POST /api/payment/pay` |
| Wallet | `GET /api/wallet/balance` |
| History | `GET /api/history/rider`, `GET /api/history/driver` |
| Feedback | `POST /api/feedback`, `GET /api/feedback/driver` |
| Notifications | `GET /api/notifications` |
| Admin | `GET /api/admin/stats`, `GET /api/admin/tables` |

## Testing

| Layer | Count | What it checks | Needs |
|---|---|---|---|
| Unit tests | 65 | Business rules of each service, with fake repositories | Nothing |
| Selenium | 9 | The admin dashboard in a headless browser | Backend + database |
| Postman collection | 21 requests | The whole API end to end | Backend + database |
| Test case document | 24 cases | Formal manual test cases | (read it) |
| Appium | 8 | Android screens (written, not run yet) | Emulator + Appium + APK |

> [!IMPORTANT]
> **Reset the database after every test run, and before the next one.** The Postman collection and the manual cases create trips and payments and change wallet balances, and Selenium expects the original demo data. Without a reset, results change between runs (for example, Submit Feedback returns 409 the second time).
>
>     docker exec -i edfaaly-pg psql -U postgres -d edfaaly_db < database/schema.sql
>     docker exec -i edfaaly-pg psql -U postgres -d edfaaly_db < database/seed.sql
>
> The backend can stay running while you reset.

### 1. Unit tests

    cd backend
    mvn test

Expected: 65 tests, 0 failures. They need **no database and no Docker**, because the repositories are replaced by fakes (Mockito). They live in `backend/src/test/java/com/edfaaly/backend/`.

| Class | What it protects |
|---|---|
| `JwtUtilTest` (5) | Login tokens: valid ones work; garbage, wrong-secret and expired ones are rejected |
| `DriverEndpointSecurityTest` (2) | A rider's token is blocked from driver-only routes |
| `AuthServiceTest` (9) | Registration and login rules (duplicate phone, missing or duplicate plate, wrong password) |
| `DriverResolutionServiceTest` (8) | Finding a driver by QR or by manual code or plate |
| `QrCodeServiceTest` (6) | The driver's QR code: reuse, create, regenerate |
| `TripServiceTest` (11) | Start and end trips, running totals, the 10-minute late-payment window |
| `PaymentServiceTest` (7) | The money core: debit and credit, no double charge on retry, external wallet |
| `WalletServiceTest` (6) | Balance rules, including insufficient balance |
| `FeedbackServiceTest` (5) | Rating average and count |
| `HistoryServiceTest` (4) | History shows the right counterparty |
| `NotificationServiceTest` (2) | Notifications are saved and listed |

### 2. Selenium dashboard tests (headless)

Prerequisites: the Docker database freshly seeded, the backend running, Chrome installed.

    cd tests/selenium
    mvn test

Expected: 9 tests, 0 failures. The browser runs **headless, so no window opens**. The tests cover the login page, a wrong password, a non-admin account, the admin stats, the Trips, Transactions, Drivers and Feedback tabs, and logout.

Reports are saved in `tests/selenium/target/surefire-reports/`.

To see a failure on purpose, run it with wrong credentials. The tests that log in as admin fail, and the report shows what was expected and what was found:

    mvn test -Dadmin.password=wrong

### 3. Postman collection (API)

Prerequisites: the same as Selenium. Reset the database first.

In the Postman app: import `postman/EdfaAly.postman_collection.json`, open the collection, click **Run**, then **Run EdfaAly API**. Run the **whole collection in order**, because the login requests save the tokens that later requests use. No Postman environment is needed (`baseUrl` is a collection variable, `http://localhost:8080`).

Or in the terminal with newman:

    npm install -g newman
    newman run postman/EdfaAly.postman_collection.json

Expected: 21 requests, 0 failed assertions. Some responses are intentionally errors: 400 for a duplicate registration (the seed phone already exists) and for the QR placeholder, 403 when a rider calls a driver route, and 409 for a second rating of the same transaction.

### 4. Test case document

`docs/EdfaAly-Test-Cases.xlsx` is the project's **test case document**: 24 manual test cases, each with module, priority, type (positive, negative or edge), preconditions, steps, expected result, actual result and status.

"Manual" means a person follows the steps and judges the result. These cases were executed **at the API level against the real backend and database** on 2026-11-26. The Android UI steps were not run, because there was no emulator or device. Result: **23 passed, 1 failed (TC-15)**. TC-22 passes with a minor defect.

The Postman collection automates many of the same flows. TC-15 (insufficient balance) exists only here.

### 5. Appium (Android UI)

Written but not run yet. It needs an Android emulator, the Appium server and a built APK. See `tests/appium/README.md`.

### Why several layers?

Each layer catches different things. TC-15 is the example: `PaymentServiceTest` passes, and so does the Postman collection, yet the manual case fails. When a payment is rejected for insufficient balance, the real database rolls back the "FAILED" record, and a fake repository in a unit test can't show that.

### A full local test run, in order

    docker start edfaaly-pg
    (reset the database)
    cd backend && mvn spring-boot:run       # window 1, leave it running
    cd tests/selenium && mvn test           # window 2
    (reset the database)
    newman run postman/EdfaAly.postman_collection.json
    (reset the database)

## Continuous integration

`.github/workflows/ci.yml` runs on every pull request into `master` and on every push to `master`:

1. **Backend tests**: the 65 unit tests, then the build.
2. **API tests (Postman)**: runs only if job 1 passes. Starts a throwaway PostgreSQL, loads the seed data, starts the backend and runs the collection with newman.
3. **UI tests (Selenium)**: runs only if job 1 passes, in parallel with job 2, with its own fresh database. The report is uploaded as a downloadable artifact.

Convention: open a **draft pull request** early so the checks run while you develop, run `mvn test` in `backend/` before pushing, and do not merge a red build.

## Known limitations

- **Payments are simulated.** The external-wallet method credits the driver without a real payment gateway, and there is no wallet top-up endpoint yet (balances come from the seed data).
- **Known defect (TC-15):** a payment rejected for insufficient balance is correctly refused, but the FAILED transaction record is not saved.
- **Android:** only the `app/` module is in the repository (no Gradle project files yet), so it cannot be built from the repo alone. See `android/README.md`. The Android UI is not tested yet.
- **Local-only secrets:** the placeholder JWT secret, the `postgres` password and the demo accounts are for local demos only.
- **Not deployed.**

## Troubleshooting

- `failed to connect to the docker API`: start Docker Desktop and wait until it says it is running.
- `port is already allocated` (5432): another PostgreSQL is running. Stop it, or change the port.
- The backend cannot reach the database: run `docker start edfaaly-pg`.
- Selenium says the ChromeDriver does not match Chrome: update Chrome and run again.
- Test results differ between runs: reset the database.
