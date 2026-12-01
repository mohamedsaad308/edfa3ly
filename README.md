# EdfaAly (ادفعلي)

Digital fare payment for shared rides. The rider scans the driver's QR code or types a short code, and the driver's wallet is credited instantly.

## Structure

    backend/    Spring Boot 3.3 (Java 17) REST API + admin dashboard
    android/    Android app (Java, Retrofit): rider and driver screens
    tests/      selenium/ (dashboard) and appium/ (Android UI)
    database/   PostgreSQL schema.sql and seed.sql
    postman/    API collection
    docs/       test cases, notes

## Run the backend

1. Install JDK 17, Maven and PostgreSQL. Create a database named edfaaly_db.
2. Load the database:

        psql -U postgres -d edfaaly_db -f database/schema.sql
        psql -U postgres -d edfaaly_db -f database/seed.sql

3. Start the server:

        cd backend
        mvn package
        java -jar target/backend-1.0.0.jar

4. Open http://localhost:8080/dashboard/ (demo data only).

## Status

Demo / proof of concept. Payments are simulated. See docs/ for details.
