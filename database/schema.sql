-- =====================================================================
-- EdfaAly (ادفعلي) - Database Schema
-- PostgreSQL 13+
-- Matches the Spring Boot backend entities (com.edfaaly.backend.model)
-- Safe to re-run: drops existing tables first.
-- =====================================================================

BEGIN;

DROP TABLE IF EXISTS notifications  CASCADE;
DROP TABLE IF EXISTS feedback       CASCADE;
DROP TABLE IF EXISTS qr_codes       CASCADE;
DROP TABLE IF EXISTS transactions   CASCADE;
DROP TABLE IF EXISTS trips          CASCADE;
DROP TABLE IF EXISTS wallets        CASCADE;
DROP TABLE IF EXISTS users          CASCADE;

-- ---------------------------------------------------------------------
-- users: الراكب والسائق في جدول واحد، النوع بيتحدد بعمود user_type
-- ---------------------------------------------------------------------
CREATE TABLE users (
    id                BIGSERIAL PRIMARY KEY,
    full_name         VARCHAR(255)        NOT NULL,
    phone_number      VARCHAR(255)        NOT NULL UNIQUE,
    user_type         VARCHAR(255)        NOT NULL
                      CHECK (user_type IN ('RIDER', 'DRIVER', 'ADMIN')),
    -- باسورد متخزّن كـ BCrypt hash فقط، مش نص واضح أبدًا
    password_hash     VARCHAR(255)        NOT NULL,
    -- Token بيرجع من بوابة الدفع بعد ربط الفيزا - مش رقم الكارت نفسه (PCI-DSS)
    card_token        VARCHAR(255),
    -- الكود اللي الراكب بيكتبه يدويًا بدل مسح QR = رقم لوحة العربية
    driver_short_code VARCHAR(255)        UNIQUE,
    license_plate     VARCHAR(255)        UNIQUE,
    rating_avg        DOUBLE PRECISION    DEFAULT 0.0
                      CHECK (rating_avg IS NULL OR (rating_avg >= 0 AND rating_avg <= 5)),
    rating_count      INTEGER             DEFAULT 0,
    created_at        TIMESTAMP           NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ---------------------------------------------------------------------
-- wallets: محفظة داخلية واحدة لكل مستخدم (راكب أو سائق)
-- ---------------------------------------------------------------------
CREATE TABLE wallets (
    id         BIGSERIAL PRIMARY KEY,
    user_id    BIGINT             NOT NULL UNIQUE
               REFERENCES users (id) ON DELETE CASCADE,
    balance    DOUBLE PRECISION   NOT NULL DEFAULT 0.0
               CHECK (balance >= 0),
    updated_at TIMESTAMP          DEFAULT CURRENT_TIMESTAMP
);

-- ---------------------------------------------------------------------
-- trips: مشوار السائق - مشوار واحد نشط (ACTIVE) لكل سائق في نفس الوقت
-- ---------------------------------------------------------------------
CREATE TABLE trips (
    id             BIGSERIAL PRIMARY KEY,
    driver_id      BIGINT             NOT NULL
                   REFERENCES users (id) ON DELETE CASCADE,
    from_location  VARCHAR(255),
    to_location    VARCHAR(255),
    status         VARCHAR(255)       NOT NULL DEFAULT 'ACTIVE'
                   CHECK (status IN ('ACTIVE', 'CLOSED')),
    total_collected DOUBLE PRECISION  NOT NULL DEFAULT 0.0,
    riders_count   INTEGER            DEFAULT 0,
    started_at     TIMESTAMP          DEFAULT CURRENT_TIMESTAMP,
    ended_at       TIMESTAMP
);

-- ---------------------------------------------------------------------
-- transactions: عمليات الدفع من الراكب للسائق
-- client_request_id بيمنع تكرار العملية لو التطبيق أعاد الإرسال
-- ---------------------------------------------------------------------
CREATE TABLE transactions (
    id                BIGSERIAL PRIMARY KEY,
    rider_id          BIGINT             NOT NULL
                      REFERENCES users (id),
    driver_id         BIGINT             NOT NULL
                      REFERENCES users (id),
    -- ممكن تكون NULL لو العملية حصلت من غير مشوار مفتوح
    trip_id           BIGINT
                      REFERENCES trips (id),
    amount            DOUBLE PRECISION   NOT NULL
                      CHECK (amount > 0),
    client_request_id VARCHAR(255)       UNIQUE,
    -- true لو الدفع حصل بعد قفل المشوار بدقايق (نافذة السماح)
    late_addition     BOOLEAN            NOT NULL DEFAULT FALSE,
    -- رقم الكرسي اختياري، ومقصود إنه يتكرر في نفس المشوار
    seat_number       VARCHAR(255),
    payment_method    VARCHAR(255)       NOT NULL
                      CHECK (payment_method IN ('WALLET', 'EXTERNAL_WALLET', 'INSTAPAY')),
    input_type        VARCHAR(255)       NOT NULL
                      CHECK (input_type IN ('QR_SCAN', 'MANUAL_ID')),
    status            VARCHAR(255)       NOT NULL DEFAULT 'PENDING'
                      CHECK (status IN ('PENDING', 'SUCCESS', 'FAILED')),
    created_at        TIMESTAMP          NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ---------------------------------------------------------------------
-- qr_codes: كود QR لكل سائق - كود واحد نشط في نفس الوقت
-- ---------------------------------------------------------------------
CREATE TABLE qr_codes (
    id         BIGSERIAL PRIMARY KEY,
    driver_id  BIGINT             NOT NULL
               REFERENCES users (id) ON DELETE CASCADE,
    qr_value   VARCHAR(255)       NOT NULL UNIQUE,
    is_active  BOOLEAN            DEFAULT TRUE,
    created_at TIMESTAMP          DEFAULT CURRENT_TIMESTAMP
);

-- ---------------------------------------------------------------------
-- feedback: تقييم الراكب للسائق - تقييم واحد لكل عملية
-- ---------------------------------------------------------------------
CREATE TABLE feedback (
    id             BIGSERIAL PRIMARY KEY,
    transaction_id BIGINT             NOT NULL UNIQUE
                   REFERENCES transactions (id),
    driver_id      BIGINT             NOT NULL
                   REFERENCES users (id),
    rider_id       BIGINT             NOT NULL
                   REFERENCES users (id),
    rating         INTEGER            NOT NULL
                   CHECK (rating BETWEEN 1 AND 5),
    comment        VARCHAR(500),
    created_at     TIMESTAMP          DEFAULT CURRENT_TIMESTAMP
);

-- ---------------------------------------------------------------------
-- notifications: إشعارات المستخدمين (بتتسجل في القاعدة - الإرسال الفعلي
-- كـ Push محتاج ربط Firebase Cloud Messaging)
-- ---------------------------------------------------------------------
CREATE TABLE notifications (
    id         BIGSERIAL PRIMARY KEY,
    user_id    BIGINT             NOT NULL
               REFERENCES users (id) ON DELETE CASCADE,
    title      VARCHAR(255)       NOT NULL,
    body       VARCHAR(500),
    is_read    BOOLEAN            DEFAULT FALSE,
    created_at TIMESTAMP          DEFAULT CURRENT_TIMESTAMP
);

-- ---------------------------------------------------------------------
-- Indexes للبحث السريع في الاستعلامات الأساسية
-- ---------------------------------------------------------------------
CREATE INDEX idx_transactions_rider     ON transactions (rider_id, created_at DESC);
CREATE INDEX idx_transactions_driver    ON transactions (driver_id, created_at DESC);
CREATE INDEX idx_transactions_trip      ON transactions (trip_id);
CREATE INDEX idx_trips_driver_status    ON trips (driver_id, status);
CREATE INDEX idx_feedback_driver        ON feedback (driver_id, created_at DESC);
CREATE INDEX idx_notifications_user     ON notifications (user_id, created_at DESC);
CREATE INDEX idx_qr_codes_active_driver ON qr_codes (driver_id, is_active);

COMMIT;
