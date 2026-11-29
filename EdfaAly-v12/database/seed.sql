-- =====================================================================
-- EdfaAly (ادفعلي) - Sample Seed Data
-- Run AFTER schema.sql:  psql -d edfaaly_db -f seed.sql
-- كل الباسوردات: password123 (متخزّنة BCrypt)
-- =====================================================================

BEGIN;

-- المستخدمون: سائقان وراكبتان
INSERT INTO users (id, full_name, phone_number, user_type, password_hash, card_token, driver_short_code, license_plate, rating_avg, rating_count, created_at) VALUES
(1, 'Ahmed Hassan',   '01000000011', 'DRIVER', '$2a$10$gjYe/4MHIV9..wwlOV98M.9PAWX0SKtbXgNmmD4TPtHIkFezSq3De', NULL, 'ABC1234', 'ABC1234', 4.5, 2, '2026-11-01 09:00:00'),
(2, 'Mohamed Ali',    '01000000012', 'DRIVER', '$2a$10$VazlGnqk3yh24CnjJiYbSuSEZ/zENjh/VdEQ0zb0qRk03T/nkR6Lu', NULL, 'XYZ987',  'XYZ987',  4.0, 1, '2026-11-01 09:05:00'),
(3, 'Sara Rider',     '01000000013', 'RIDER',  '$2a$10$xkTKzhE/Eliz4rv8SWodtevu.dEW2MXiBJLBlwTvmqpvMr5o7eGrW', 'tok_visa_4242', NULL, NULL, 0.0, 0, '2026-11-02 10:00:00'),
(4, 'Mona Khaled',    '01000000014', 'RIDER',  '$2a$10$ER2U/H41U2V7ad5urnoIWuzdlMYoJksIF1n/v3JzVGwiRia1FJviG', NULL, NULL, NULL, 0.0, 0, '2026-11-02 10:10:00'),
(5, 'EdfaAly Admin', '01000000000', 'ADMIN', '$2b$10$/Eyvwzn3hW.OHA68hGyrfuOpSUKKd5utyLSR4M.YdMNz3brLq4P5u', NULL, NULL, NULL, 0.0, 0, '2026-11-01 08:00:00');


SELECT setval('users_id_seq', (SELECT MAX(id) FROM users));

-- المحافظ: محفظة لكل مستخدم
INSERT INTO wallets (user_id, balance, updated_at) VALUES
(1, 180.0, '2026-11-20 18:30:00'),
(2, 75.0,  '2026-11-20 18:30:00'),
(3, 300.0, '2026-11-20 18:30:00'),
(4, 50.0,  '2026-11-20 18:30:00');

-- مشاوير: واحد مقفول وواحد نشط للسائق أحمد
INSERT INTO trips (id, driver_id, from_location, to_location, status, total_collected, riders_count, started_at, ended_at) VALUES
(1, 1, 'Ramses', 'Nasr City', 'CLOSED', 55.0, 2, '2026-11-20 08:00:00', '2026-11-20 09:15:00'),
(2, 1, 'Heliopolis', 'Downtown', 'ACTIVE', 25.0, 1, '2026-11-20 18:00:00', NULL);

SELECT setval('trips_id_seq', (SELECT MAX(id) FROM trips));

-- عمليات دفع: ناجحة بالمحفظة، ناجحة بمحفظة خارجية، وواحدة فاشلة
INSERT INTO transactions (id, rider_id, driver_id, trip_id, amount, client_request_id, late_addition, seat_number, payment_method, input_type, status, created_at) VALUES
(1, 3, 1, 1, 30.0, 'req-seed-001', FALSE, '7',  'WALLET',          'QR_SCAN',   'SUCCESS', '2026-11-20 08:20:00'),
(2, 4, 1, 1, 25.0, 'req-seed-002', FALSE, '12', 'EXTERNAL_WALLET', 'MANUAL_ID', 'SUCCESS', '2026-11-20 08:45:00'),
(3, 3, 1, 2, 25.0, 'req-seed-003', FALSE, '3',  'WALLET',          'QR_SCAN',   'SUCCESS', '2026-11-20 18:10:00'),
(4, 4, 1, 2, 40.0, 'req-seed-004', FALSE, NULL, 'WALLET',          'QR_SCAN',   'FAILED',  '2026-11-20 18:25:00');

SELECT setval('transactions_id_seq', (SELECT MAX(id) FROM transactions));

-- أكواد QR للسائقين
INSERT INTO qr_codes (driver_id, qr_value, is_active, created_at) VALUES
(1, '9f1c2a44-7c3b-4e2a-9a11-6d2f0a1b2c01', TRUE,  '2026-11-01 09:00:00'),
(1, 'old-expired-qr-value-0001',             FALSE, '2026-11-01 08:00:00'),
(2, 'b7e2d915-3a4f-4c8d-8b22-1a9e5c7d3e02', TRUE,  '2026-11-01 09:05:00');

-- تقييمات على العمليات الناجحة
INSERT INTO feedback (transaction_id, driver_id, rider_id, rating, comment, created_at) VALUES
(1, 1, 3, 5, 'Very clean car and safe driving', '2026-11-20 09:20:00'),
(2, 1, 4, 4, 'Good ride, arrived on time',      '2026-11-20 09:25:00');

-- إشعارات
INSERT INTO notifications (user_id, title, body, is_read, created_at) VALUES
(3, 'Payment successful',  'You paid 30.0 EGP to Ahmed Hassan',      TRUE,  '2026-11-20 08:20:05'),
(1, 'New payment received','You received 30.0 EGP from Sara Rider',  TRUE,  '2026-11-20 08:20:05'),
(1, 'New payment received','You received 25.0 EGP from Sara Rider',  FALSE, '2026-11-20 18:10:05');

COMMIT;
