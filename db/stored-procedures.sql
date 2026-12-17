-- status: 0 = scheduled, 1 = completed.
-- "Saw" means completed appointments; a patient is counted once per doctor. Ties are all returned.

DROP PROCEDURE IF EXISTS GetDailyAppointmentReportByDoctor;
DROP PROCEDURE IF EXISTS GetDoctorWithMostPatientsByMonth;
DROP PROCEDURE IF EXISTS GetDoctorWithMostPatientsByYear;

DELIMITER $$

CREATE PROCEDURE GetDailyAppointmentReportByDoctor(IN report_date DATE)
BEGIN
    SELECT d.id AS doctor_id,
           d.name AS doctor_name,
           COUNT(*) AS total_appointments,
           GROUP_CONCAT(CONCAT(DATE_FORMAT(a.appointment_time, '%H:%i'), ' ', p.name,
                               IF(a.status = 1, ' (completed)', ' (scheduled)'))
                        ORDER BY a.appointment_time SEPARATOR '; ') AS appointments
    FROM appointment a
    JOIN doctor d ON d.id = a.doctor_id
    JOIN patient p ON p.id = a.patient_id
    WHERE a.appointment_time >= report_date
      AND a.appointment_time < report_date + INTERVAL 1 DAY
    GROUP BY d.id, d.name
    ORDER BY d.name;
END$$

CREATE PROCEDURE GetDoctorWithMostPatientsByMonth(IN report_month INT, IN report_year INT)
BEGIN
    SELECT doctor_id, doctor_name, patients_seen
    FROM (
        SELECT d.id AS doctor_id,
               d.name AS doctor_name,
               COUNT(DISTINCT a.patient_id) AS patients_seen,
               RANK() OVER (ORDER BY COUNT(DISTINCT a.patient_id) DESC) AS position
        FROM appointment a
        JOIN doctor d ON d.id = a.doctor_id
        WHERE a.status = 1
          AND MONTH(a.appointment_time) = report_month
          AND YEAR(a.appointment_time) = report_year
        GROUP BY d.id, d.name
    ) ranked
    WHERE position = 1;
END$$

CREATE PROCEDURE GetDoctorWithMostPatientsByYear(IN report_year INT)
BEGIN
    SELECT doctor_id, doctor_name, patients_seen
    FROM (
        SELECT d.id AS doctor_id,
               d.name AS doctor_name,
               COUNT(DISTINCT a.patient_id) AS patients_seen,
               RANK() OVER (ORDER BY COUNT(DISTINCT a.patient_id) DESC) AS position
        FROM appointment a
        JOIN doctor d ON d.id = a.doctor_id
        WHERE a.status = 1
          AND YEAR(a.appointment_time) = report_year
        GROUP BY d.id, d.name
    ) ranked
    WHERE position = 1;
END$$

DELIMITER ;
