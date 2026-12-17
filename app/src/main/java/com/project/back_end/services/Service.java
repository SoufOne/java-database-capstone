package com.project.back_end.services;

import com.project.back_end.DTO.Login;
import com.project.back_end.models.Admin;
import com.project.back_end.models.Appointment;
import com.project.back_end.models.Doctor;
import com.project.back_end.models.Patient;
import com.project.back_end.repo.AdminRepository;
import com.project.back_end.repo.DoctorRepository;
import com.project.back_end.repo.PatientRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalTime;
import java.util.List;

@org.springframework.stereotype.Service
public class Service {
// 1. **@Service Annotation**
// The @Service annotation marks this class as a service component in Spring. This allows Spring to automatically detect it through component scanning
// and manage its lifecycle, enabling it to be injected into controllers or other services using @Autowired or constructor injection.

// 2. **Constructor Injection for Dependencies**
// The constructor injects all required dependencies (TokenService, Repositories, and other Services). This approach promotes loose coupling, improves testability,
// and ensures that all required dependencies are provided at object creation time.

// 3. **validateToken Method**
// This method checks if the provided JWT token is valid for a specific user. It uses the TokenService to perform the validation.
// If the token is invalid or expired, it returns a 401 Unauthorized response with an appropriate error message. This ensures security by preventing
// unauthorized access to protected resources.

// 4. **validateAdmin Method**
// This method validates the login credentials for an admin user.
// - It first searches the admin repository using the provided username.
// - If an admin is found, it checks if the password matches.
// - If the password is correct, it generates and returns a JWT token (using the admin’s username) with a 200 OK status.
// - If the password is incorrect, it returns a 401 Unauthorized status with an error message.
// - If no admin is found, it also returns a 401 Unauthorized.
// - If any unexpected error occurs during the process, a 500 Internal Server Error response is returned.
// This method ensures that only valid admin users can access secured parts of the system.

// 5. **filterDoctor Method**
// This method provides filtering functionality for doctors based on name, specialty, and available time slots.
// - It supports various combinations of the three filters.
// - If none of the filters are provided, it returns all available doctors.
// This flexible filtering mechanism allows the frontend or consumers of the API to search and narrow down doctors based on user criteria.

// 6. **validateAppointment Method**
// This method validates if the requested appointment time for a doctor is available.
// - It first checks if the doctor exists in the repository.
// - Then, it retrieves the list of available time slots for the doctor on the specified date.
// - It compares the requested appointment time with the start times of these slots.
// - If a match is found, it returns 1 (valid appointment time).
// - If no matching time slot is found, it returns 0 (invalid).
// - If the doctor doesn’t exist, it returns -1.
// This logic prevents overlapping or invalid appointment bookings.

// 7. **validatePatient Method**
// This method checks whether a patient with the same email or phone number already exists in the system.
// - If a match is found, it returns false (indicating the patient is not valid for new registration).
// - If no match is found, it returns true.
// This helps enforce uniqueness constraints on patient records and prevent duplicate entries.

// 8. **validatePatientLogin Method**
// This method handles login validation for patient users.
// - It looks up the patient by email.
// - If found, it checks whether the provided password matches the stored one.
// - On successful validation, it generates a JWT token and returns it with a 200 OK status.
// - If the password is incorrect or the patient doesn't exist, it returns a 401 Unauthorized with a relevant error.
// - If an exception occurs, it returns a 500 Internal Server Error.
// This method ensures only legitimate patients can log in and access their data securely.

// 9. **filterPatient Method**
// This method filters a patient's appointment history based on condition and doctor name.
// - It extracts the email from the JWT token to identify the patient.
// - Depending on which filters (condition, doctor name) are provided, it delegates the filtering logic to PatientService.
// - If no filters are provided, it retrieves all appointments for the patient.
// This flexible method supports patient-specific querying and enhances user experience on the client side.

    private static final Logger log = LoggerFactory.getLogger(Service.class);

    private final TokenService tokenService;
    private final AdminRepository adminRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final DoctorService doctorService;
    private final PatientService patientService;

    public Service(TokenService tokenService,
            AdminRepository adminRepository,
            DoctorRepository doctorRepository,
            PatientRepository patientRepository,
            DoctorService doctorService,
            PatientService patientService) {
        this.tokenService = tokenService;
        this.adminRepository = adminRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
        this.doctorService = doctorService;
        this.patientService = patientService;
    }

    // An empty body with 200 OK means the token is valid for this role
    public ResponseEntity<Map<String, String>> validateToken(String token, String role) {
        if (tokenService.validateToken(token, role)) {
            return ResponseEntity.ok(Map.of());
        }
        return reply(HttpStatus.UNAUTHORIZED, "Invalid or expired token");
    }

    public ResponseEntity<Map<String, String>> validateAdmin(Admin credentials) {
        try {
            Admin admin = adminRepository.findByUsername(credentials.getUsername());
            if (admin == null || !admin.getPassword().equals(credentials.getPassword())) {
                return reply(HttpStatus.UNAUTHORIZED, "Invalid username or password");
            }
            return ResponseEntity.ok(Map.of("token", tokenService.generateToken(admin.getUsername())));
        } catch (Exception e) {
            log.error("Admin login failed", e);
            return reply(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error");
        }
    }

    public Map<String, Object> filterDoctor(String name, String specialty, String time) {
        boolean hasName = present(name);
        boolean hasSpecialty = present(specialty);
        boolean hasTime = present(time);

        if (hasName && hasSpecialty && hasTime) {
            return doctorService.filterDoctorsByNameSpecilityandTime(name, specialty, time);
        }
        if (hasName && hasSpecialty) {
            return doctorService.filterDoctorByNameAndSpecility(name, specialty);
        }
        if (hasName && hasTime) {
            return doctorService.filterDoctorByNameAndTime(name, time);
        }
        if (hasSpecialty && hasTime) {
            return doctorService.filterDoctorByTimeAndSpecility(specialty, time);
        }
        if (hasName) {
            return doctorService.findDoctorByName(name);
        }
        if (hasSpecialty) {
            return doctorService.filterDoctorBySpecility(specialty);
        }
        if (hasTime) {
            return doctorService.filterDoctorsByTime(time);
        }
        return Map.of("doctors", doctorService.getDoctors());
    }

    // 1 = the slot is free, 0 = it is not, -1 = the doctor does not exist
    public int validateAppointment(Appointment appointment) {
        Long doctorId = appointment.getDoctor() == null ? null : appointment.getDoctor().getId();
        Doctor doctor = doctorId == null ? null : doctorRepository.findById(doctorId).orElse(null);
        if (doctor == null) {
            return -1;
        }
        LocalTime requested = appointment.getAppointmentTime().toLocalTime();
        List<String> free = doctorService.getDoctorAvailability(
                doctorId, appointment.getAppointmentTime().toLocalDate(), appointment.getId());
        return free.stream().anyMatch(slot -> DoctorService.startOf(slot).equals(requested)) ? 1 : 0;
    }

    // true when no patient uses this email or phone number yet
    public boolean validatePatient(Patient patient) {
        return patientRepository.findByEmail(patient.getEmail()) == null
                && patientRepository.findByEmailOrPhone(patient.getEmail(), patient.getPhone()) == null;
    }

    public ResponseEntity<Map<String, String>> validatePatientLogin(Login login) {
        try {
            Patient patient = patientRepository.findByEmail(login.getEmail());
            if (patient == null || !patient.getPassword().equals(login.getPassword())) {
                return reply(HttpStatus.UNAUTHORIZED, "Invalid email or password");
            }
            return ResponseEntity.ok(Map.of("token", tokenService.generateToken(patient.getEmail())));
        } catch (Exception e) {
            log.error("Patient login failed", e);
            return reply(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error");
        }
    }

    public ResponseEntity<Map<String, Object>> filterPatient(String condition, String name, String token) {
        Patient patient = patientRepository.findByEmail(tokenService.extractEmail(token));
        if (present(condition) && present(name)) {
            return patientService.filterByDoctorAndCondition(condition, name, patient.getId());
        }
        if (present(condition)) {
            return patientService.filterByCondition(condition, patient.getId());
        }
        if (present(name)) {
            return patientService.filterByDoctor(name, patient.getId());
        }
        return patientService.getPatientAppointment(patient.getId());
    }

    // The frontend sends the text "null" for a filter that is not set
    private static boolean present(String value) {
        return value != null && !value.isBlank() && !value.equalsIgnoreCase("null");
    }

    private static ResponseEntity<Map<String, String>> reply(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("message", message));
    }
}
