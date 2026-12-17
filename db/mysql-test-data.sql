-- Extra data for testing the stored procedures. Run once, after mysql-data.sql.
START TRANSACTION;

INSERT INTO doctor (id, name, specialty, email, password, phone) VALUES
    (6, 'Dr. David Clark', 'Cardiology', 'david.clark@example.com', 'pass12345', '5551010006'),
    (7, 'Dr. Nadia Haddad', 'General Medicine', 'nadia.haddad@example.com', 'pass12345', '5551010007');

INSERT INTO doctor_available_times (doctor_id, available_times) VALUES
    (6, '09:00-10:00'),
    (6, '10:00-11:00'),
    (6, '14:00-15:00'),
    (7, '09:00-10:00'),
    (7, '10:00-11:00'),
    (7, '14:00-15:00');

INSERT INTO patient (id, name, email, password, phone, address) VALUES
    (6, 'Liam Carter', 'liam.carter@example.com', 'pass12345', '8881110006', '6 Elm Street'),
    (7, 'Sofia Bennett', 'sofia.bennett@example.com', 'pass12345', '8881110007', '7 Elm Street'),
    (8, 'Noah Fisher', 'noah.fisher@example.com', 'pass12345', '8881110008', '8 Elm Street'),
    (9, 'Amina Idrissi', 'amina.idrissi@example.com', 'pass12345', '8881110009', '9 Elm Street'),
    (10, 'Lucas Martin', 'lucas.martin@example.com', 'pass12345', '8881110010', '10 Elm Street'),
    (11, 'Chloe Dubois', 'chloe.dubois@example.com', 'pass12345', '8881110011', '11 Elm Street'),
    (12, 'Adam Novak', 'adam.novak@example.com', 'pass12345', '8881110012', '12 Elm Street'),
    (13, 'Maya Patel', 'maya.patel@example.com', 'pass12345', '8881110013', '13 Elm Street'),
    (14, 'Omar Khalil', 'omar.khalil@example.com', 'pass12345', '8881110014', '14 Elm Street'),
    (15, 'Lea Bernard', 'lea.bernard@example.com', 'pass12345', '8881110015', '15 Elm Street');

INSERT INTO appointment (id, doctor_id, patient_id, appointment_time, status) VALUES
    (101, 4, 1, '2025-11-12 09:00:00', 1),
    (102, 4, 2, '2025-11-13 10:00:00', 1),
    (103, 4, 3, '2025-12-03 09:00:00', 1),
    (104, 1, 6, '2026-03-03 09:00:00', 1),
    (105, 1, 7, '2026-03-04 10:00:00', 1),
    (106, 1, 8, '2026-03-10 09:00:00', 1),
    (107, 1, 9, '2026-03-17 10:00:00', 1),
    (108, 2, 10, '2026-03-18 09:00:00', 1),
    (109, 2, 11, '2026-03-19 10:00:00', 1),
    (110, 1, 6, '2026-03-24 09:00:00', 1),
    (111, 7, 6, '2026-04-02 10:00:00', 1),
    (112, 7, 7, '2026-04-07 09:00:00', 1),
    (113, 7, 12, '2026-04-08 14:00:00', 1),
    (114, 7, 13, '2026-04-09 10:00:00', 1),
    (115, 7, 14, '2026-04-14 09:00:00', 1),
    (116, 3, 15, '2026-04-15 11:00:00', 1),
    (117, 3, 8, '2026-04-16 11:00:00', 1),
    (118, 7, 15, '2026-05-05 10:00:00', 1),
    (119, 7, 1, '2026-05-06 14:00:00', 1),
    (120, 6, 2, '2026-06-09 15:00:00', 1),
    (121, 5, 3, '2026-06-10 14:00:00', 1),
    (122, 1, 10, '2026-12-15 09:00:00', 1),
    (123, 1, 11, '2026-12-15 10:00:00', 1),
    (124, 1, 12, '2026-12-15 14:00:00', 1),
    (125, 2, 13, '2026-12-15 10:00:00', 1),
    (126, 3, 9, '2026-12-15 11:00:00', 1),
    (127, 7, 5, '2026-12-15 14:00:00', 1);

COMMIT;
