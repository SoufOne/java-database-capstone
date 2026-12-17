-- Sample data for local development. Run once, after the app has created the tables.
START TRANSACTION;

INSERT INTO admin (id, username, password) VALUES
    (1, 'admin', 'admin@1234');

INSERT INTO doctor (id, name, specialty, email, password, phone) VALUES
    (1, 'Dr. Emily Adams', 'Cardiology', 'emily.adams@example.com', 'pass12345', '5551010000'),
    (2, 'Dr. Mark Johnson', 'Neurology', 'mark.johnson@example.com', 'pass12345', '5551010001'),
    (3, 'Dr. Sarah Lee', 'Orthopedics', 'sarah.lee@example.com', 'pass12345', '5551010002'),
    (4, 'Dr. Tom Wilson', 'Pediatrics', 'tom.wilson@example.com', 'pass12345', '5551010003'),
    (5, 'Dr. Alice Brown', 'Dermatology', 'alice.brown@example.com', 'pass12345', '5551010004');

INSERT INTO doctor_available_times (doctor_id, available_times) VALUES
    (1, '09:00-10:00'),
    (1, '10:00-11:00'),
    (1, '14:00-15:00'),
    (2, '10:00-11:00'),
    (2, '11:00-12:00'),
    (2, '15:00-16:00'),
    (3, '09:00-10:00'),
    (3, '11:00-12:00'),
    (3, '16:00-17:00'),
    (4, '08:00-09:00'),
    (4, '09:00-10:00'),
    (4, '13:00-14:00'),
    (5, '14:00-15:00'),
    (5, '15:00-16:00'),
    (5, '16:00-17:00');

INSERT INTO patient (id, name, email, password, phone, address) VALUES
    (1, 'Jane Doe', 'jane.doe@example.com', 'pass12345', '8881110000', '101 Oak St'),
    (2, 'John Smith', 'john.smith@example.com', 'pass12345', '8881110001', '202 Maple Rd'),
    (3, 'Emily Rose', 'emily.rose@example.com', 'pass12345', '8881110002', '303 Pine Ave'),
    (4, 'Michael Jordan', 'michael.jordan@example.com', 'pass12345', '8881110003', '404 Birch Ln'),
    (5, 'Olivia Moon', 'olivia.moon@example.com', 'pass12345', '8881110004', '505 Cedar Blvd');

INSERT INTO appointment (id, doctor_id, patient_id, appointment_time, status) VALUES
    (1, 1, 1, '2026-11-10 09:00:00', 1),
    (2, 2, 2, '2026-11-18 10:00:00', 1),
    (3, 3, 3, '2026-12-01 11:00:00', 1),
    (4, 4, 4, '2026-12-08 08:00:00', 1),
    (5, 1, 5, '2027-01-12 10:00:00', 0),
    (6, 2, 1, '2027-01-14 11:00:00', 0),
    (7, 5, 2, '2027-01-20 14:00:00', 0),
    (8, 3, 4, '2027-02-03 09:00:00', 0);

COMMIT;
