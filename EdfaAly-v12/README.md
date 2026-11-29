# EdfaAly (ادفعلي) - updated project (v12 state, rebuilt)

Contents
- EdfaAlyBackend/  Spring Boot 3.3.2 backend, Java 17, PostgreSQL. Includes admin dashboard (src/main/resources/static/dashboard), admin package, role-checked /api/driver/** (403 for non-drivers), TC-22 fix (duplicate rating -> 409), Get-My-QR fix (500 -> 200). 65 unit tests (mvn test): all pass.
- EdfaAlySeleniumTests/  9 Selenium tests for the dashboard (needs backend + seeded DB + Chrome running).
- EdfaAlyAppiumTests/  Appium Android UI tests (written, never run).
- database/schema.sql, seed.sql  PostgreSQL schema + seed (ADMIN user type, admin 01000000000 / admin123, demo only).

Run: psql -f database/schema.sql, then seed.sql; cd EdfaAlyBackend && mvn package && java -jar target/backend-1.0.0.jar; dashboard at http://localhost:8080/dashboard/

Not included: Android app source (never available), Postman collection v3 (source file lost), ERD image.
Note: rebuilt from earlier work logs, not the original files. SecurityConfig, JwtAuthFilter and the main application class were rewritten from those logs.
