# Smart Clinic Management System: User Stories

**Roles:** Admin, Patient, Doctor
**Priority:** High (core), Medium (important), Low (nice to have)

---

## Admin User Stories

### A1. Log in
**As an** admin, **I want to** log in with my username and password, **so that** I can manage the platform securely.

**Priority:** High

**Acceptance criteria:**
- Valid credentials open the Admin dashboard.
- Invalid credentials show a generic error message.
- Admin pages cannot be accessed without the admin role.

### A2. Log out
**As an** admin, **I want to** log out, **so that** nobody else can use my session.

**Priority:** High

**Acceptance criteria:**
- Logging out ends the session or invalidates the token on the client.
- Protected pages require a new login afterwards.

### A3. Add a doctor
**As an** admin, **I want to** add a doctor profile, **so that** patients can find and book that doctor.

**Priority:** High

**Acceptance criteria:**
- Name, specialty, email and password are required.
- A duplicate email is rejected.
- The new doctor appears in the doctor list.

### A4. Update a doctor
**As an** admin, **I want to** edit a doctor's information, **so that** the directory stays accurate.

**Priority:** Medium

**Acceptance criteria:**
- Changes are validated and saved.
- Updated details are visible to patients.

### A5. Remove a doctor
**As an** admin, **I want to** remove a doctor, **so that** patients can no longer book someone who has left the clinic.

**Priority:** Medium

**Acceptance criteria:**
- A confirmation is requested before removal.
- The doctor can no longer log in or receive bookings.
- Affected future appointments are cancelled and clearly marked.

### A6. View appointment statistics
**As an** admin, **I want to** see the number of appointments per month and per doctor, **so that** I can follow clinic activity.

**Priority:** Low

**Acceptance criteria:**
- Results can be filtered by date range.
- Figures match the appointment records.

---

## Patient User Stories

### P1. Browse doctors
**As a** patient, **I want to** browse and filter doctors by name, specialty and availability, **so that** I can choose the right one.

**Priority:** High

**Acceptance criteria:**
- The list is visible without logging in.
- Filters can be combined.
- A clear message appears when no doctor matches.

### P2. Sign up
**As a** patient, **I want to** create an account with my email and password, **so that** I can book appointments.

**Priority:** High

**Acceptance criteria:**
- Required fields and email format are validated.
- An email can only be registered once.
- The password is stored hashed.

### P3. Log in and log out
**As a** patient, **I want to** log in and log out, **so that** my information stays private.

**Priority:** High

**Acceptance criteria:**
- Valid credentials give access to my dashboard only.
- After logout, my data is no longer accessible.

### P4. Book an appointment
**As a** patient, **I want to** book an available time slot with a doctor, **so that** I can get a consultation.

**Priority:** High

**Acceptance criteria:**
- Only free, future slots can be selected.
- Two patients cannot book the same slot.
- A confirmation is shown after booking.

### P5. View my appointments
**As a** patient, **I want to** see my upcoming and past appointments, **so that** I can plan and keep track of my visits.

**Priority:** High

**Acceptance criteria:**
- Each entry shows the doctor, date, time and status.
- I can only see my own appointments.

### P6. Reschedule or cancel
**As a** patient, **I want to** reschedule or cancel an upcoming appointment, **so that** I can adapt to changes.

**Priority:** Medium

**Acceptance criteria:**
- Past appointments cannot be changed.
- A cancelled or moved slot becomes available again.

### P7. View my prescriptions
**As a** patient, **I want to** view the prescriptions from my visits, **so that** I can follow my treatment.

**Priority:** Medium

**Acceptance criteria:**
- Each prescription is linked to an appointment.
- I can only see my own prescriptions.

---

## Doctor User Stories

### D1. Log in and log out
**As a** doctor, **I want to** log in and log out, **so that** I can access my dashboard securely.

**Priority:** High

**Acceptance criteria:**
- Valid credentials open the Doctor dashboard.
- Protected pages require the doctor role.

### D2. View my appointments
**As a** doctor, **I want to** see my appointments by date, **so that** I can organise my day.

**Priority:** High

**Acceptance criteria:**
- Today's appointments are shown by default.
- I can search by patient name.
- I only see my own appointments.

### D3. Manage my availability
**As a** doctor, **I want to** set my available and unavailable slots, **so that** patients only book when I am free.

**Priority:** High

**Acceptance criteria:**
- Unavailable slots cannot be booked.
- Blocking an already booked slot shows a warning.

### D4. Update my profile
**As a** doctor, **I want to** update my specialty and contact details, **so that** patients see correct information.

**Priority:** Medium

**Acceptance criteria:**
- Changes are validated and visible in the doctor list.

### D5. View patient details and history
**As a** doctor, **I want to** view a patient's details and past visits, **so that** I can prepare the consultation.

**Priority:** High

**Acceptance criteria:**
- Access is limited to patients who have an appointment with me.

### D6. Write a prescription
**As a** doctor, **I want to** add a prescription to an appointment, **so that** the treatment is recorded.

**Priority:** High

**Acceptance criteria:**
- Medication and dosage are required.
- The prescription is saved in MongoDB and linked to the appointment.
