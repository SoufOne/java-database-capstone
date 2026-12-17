package com.project.back_end.services;

import com.project.back_end.DTO.AppointmentDTO;
import com.project.back_end.models.Appointment;
import com.project.back_end.models.Doctor;
import com.project.back_end.models.Patient;
import com.project.back_end.repo.AppointmentRepository;
import com.project.back_end.repo.DoctorRepository;
import com.project.back_end.repo.PatientRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@org.springframework.stereotype.Service
public class AppointmentService {
// 1. **Add @Service Annotation**:
//    - To indicate that this class is a service layer class for handling business logic.
//    - The `@Service` annotation should be added before the class declaration to mark it as a Spring service component.
//    - Instruction: Add `@Service` above the class definition.

// 2. **Constructor Injection for Dependencies**:
//    - The `AppointmentService` class requires several dependencies like `AppointmentRepository`, `Service`, `TokenService`, `PatientRepository`, and `DoctorRepository`.
//    - These dependencies should be injected through the constructor.
//    - Instruction: Ensure constructor injection is used for proper dependency management in Spring.

// 3. **Add @Transactional Annotation for Methods that Modify Database**:
//    - The methods that modify or update the database should be annotated with `@Transactional` to ensure atomicity and consistency of the operations.
//    - Instruction: Add the `@Transactional` annotation above methods that interact with the database, especially those modifying data.

// 4. **Book Appointment Method**:
//    - Responsible for saving the new appointment to the database.
//    - If the save operation fails, it returns `0`; otherwise, it returns `1`.
//    - Instruction: Ensure that the method handles any exceptions and returns an appropriate result code.

// 5. **Update Appointment Method**:
//    - This method is used to update an existing appointment based on its ID.
//    - It validates whether the patient ID matches, checks if the appointment is available for updating, and ensures that the doctor is available at the specified time.
//    - If the update is successful, it saves the appointment; otherwise, it returns an appropriate error message.
//    - Instruction: Ensure proper validation and error handling is included for appointment updates.

// 6. **Cancel Appointment Method**:
//    - This method cancels an appointment by deleting it from the database.
//    - It ensures the patient who owns the appointment is trying to cancel it and handles possible errors.
//    - Instruction: Make sure that the method checks for the patient ID match before deleting the appointment.

// 7. **Get Appointments Method**:
//    - This method retrieves a list of appointments for a specific doctor on a particular day, optionally filtered by the patient's name.
//    - It uses `@Transactional` to ensure that database operations are consistent and handled in a single transaction.
//    - Instruction: Ensure the correct use of transaction boundaries, especially when querying the database for appointments.

// 8. **Change Status Method**:
//    - This method updates the status of an appointment by changing its value in the database.
//    - It should be annotated with `@Transactional` to ensure the operation is executed in a single transaction.
//    - Instruction: Add `@Transactional` before this method to ensure atomicity when updating appointment status.

    private static final Logger log = LoggerFactory.getLogger(AppointmentService.class);

    private final AppointmentRepository appointmentRepository;
    private final Service service;
    private final TokenService tokenService;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;

    public AppointmentService(AppointmentRepository appointmentRepository,
            Service service,
            TokenService tokenService,
            PatientRepository patientRepository,
            DoctorRepository doctorRepository) {
        this.appointmentRepository = appointmentRepository;
        this.service = service;
        this.tokenService = tokenService;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
    }

    // 1 = booked, 0 = error
    @Transactional
    public int bookAppointment(Appointment appointment) {
        try {
            appointment.setId(null); // never overwrite an existing appointment
            appointment.setStatus(0);
            appointment.setDoctor(doctorRepository.getReferenceById(appointment.getDoctor().getId()));
            appointmentRepository.save(appointment);
            return 1;
        } catch (Exception e) {
            log.error("Could not book appointment", e);
            return 0;
        }
    }

    @Transactional
    public ResponseEntity<Map<String, String>> updateAppointment(Appointment changes, String token) {
        Appointment existing = changes.getId() == null ? null
                : appointmentRepository.findById(changes.getId()).orElse(null);
        if (existing == null) {
            return reply(HttpStatus.NOT_FOUND, "Appointment not found");
        }
        if (!ownedBy(existing, token)) {
            return reply(HttpStatus.FORBIDDEN, "You can only change your own appointments");
        }
        if (existing.getStatus() != 0) {
            return reply(HttpStatus.BAD_REQUEST, "A completed appointment cannot be changed");
        }
        int check = service.validateAppointment(changes);
        if (check == -1) {
            return reply(HttpStatus.BAD_REQUEST, "Invalid doctor id");
        }
        if (check == 0) {
            return reply(HttpStatus.CONFLICT, "That time slot is not available");
        }
        Doctor doctor = doctorRepository.getReferenceById(changes.getDoctor().getId());
        existing.setDoctor(doctor);
        existing.setAppointmentTime(changes.getAppointmentTime());
        appointmentRepository.save(existing);
        return reply(HttpStatus.OK, "Appointment updated");
    }

    @Transactional
    public ResponseEntity<Map<String, String>> cancelAppointment(long id, String token) {
        Appointment existing = appointmentRepository.findById(id).orElse(null);
        if (existing == null) {
            return reply(HttpStatus.NOT_FOUND, "Appointment not found");
        }
        if (!ownedBy(existing, token)) {
            return reply(HttpStatus.FORBIDDEN, "You can only cancel your own appointments");
        }
        if (existing.getStatus() != 0) {
            return reply(HttpStatus.BAD_REQUEST, "A completed appointment cannot be cancelled");
        }
        appointmentRepository.delete(existing);
        return reply(HttpStatus.OK, "Appointment cancelled");
    }

    // The doctor is taken from the token, so a doctor only sees their own appointments
    @Transactional(readOnly = true)
    public Map<String, Object> getAppointments(String patientName, LocalDate date, String token) {
        Doctor doctor = doctorRepository.findByEmail(tokenService.extractEmail(token));
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.atTime(23, 59, 59);
        List<Appointment> found = patientName == null || patientName.isBlank() || patientName.equals("null")
                ? appointmentRepository.findByDoctorIdAndAppointmentTimeBetween(doctor.getId(), start, end)
                : appointmentRepository.findByDoctorIdAndPatient_NameContainingIgnoreCaseAndAppointmentTimeBetween(
                        doctor.getId(), patientName, start, end);
        return Map.of("appointments", found.stream().map(AppointmentService::toDto).toList());
    }

    @Transactional
    public void changeStatus(long appointmentId, int status) {
        appointmentRepository.updateStatus(status, appointmentId);
    }

    public Appointment findById(long id) {
        return appointmentRepository.findById(id).orElse(null);
    }

    static AppointmentDTO toDto(Appointment a) {
        Doctor d = a.getDoctor();
        Patient p = a.getPatient();
        return new AppointmentDTO(a.getId(), d.getId(), d.getName(), p.getId(), p.getName(), p.getEmail(),
                p.getPhone(), p.getAddress(), a.getAppointmentTime(), a.getStatus());
    }

    private boolean ownedBy(Appointment appointment, String token) {
        Patient patient = patientRepository.findByEmail(tokenService.extractEmail(token));
        return patient != null && Objects.equals(patient.getId(), appointment.getPatient().getId());
    }

    private static ResponseEntity<Map<String, String>> reply(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("message", message));
    }
}
