# Smart Clinic Management System: Schema Design
 
MySQL holds structured, related data. MongoDB holds flexible documents.
**Assumption:** appointments last one hour and start on the hour.
 
## MySQL Database Design
 
### Table: patients
- id: INT, Primary Key, Auto Increment
- first_name: VARCHAR(50), Not Null
- last_name: VARCHAR(50), Not Null
- email: VARCHAR(100), Not Null, Unique
- password_hash: VARCHAR(255), Not Null
- phone: VARCHAR(20), Not Null
- date_of_birth: DATE
- address: VARCHAR(255)
- is_active: BOOLEAN, Not Null, Default TRUE
- created_at: TIMESTAMP, Not Null, Default CURRENT_TIMESTAMP
 
### Table: doctors
- id: INT, Primary Key, Auto Increment
- first_name: VARCHAR(50), Not Null
- last_name: VARCHAR(50), Not Null
- specialty: VARCHAR(100), Not Null
- email: VARCHAR(100), Not Null, Unique
- password_hash: VARCHAR(255), Not Null
- phone: VARCHAR(20)
- is_active: BOOLEAN, Not Null, Default TRUE
- created_at: TIMESTAMP, Not Null, Default CURRENT_TIMESTAMP
 
### Table: admin
- id: INT, Primary Key, Auto Increment
- username: VARCHAR(50), Not Null, Unique
- password_hash: VARCHAR(255), Not Null
 
### Table: appointments
- id: INT, Primary Key, Auto Increment
- doctor_id: INT, Not Null, Foreign Key → doctors(id), On Delete Restrict
- patient_id: INT, Not Null, Foreign Key → patients(id), On Delete Restrict
- appointment_time: DATETIME, Not Null
- status: TINYINT, Not Null, Default 0 (0 = Scheduled, 1 = Completed, 2 = Cancelled)
- active_slot: DATETIME, Generated, Stored: `IF(status <> 2, appointment_time, NULL)`
- created_at: TIMESTAMP, Not Null, Default CURRENT_TIMESTAMP
- Unique (doctor_id, active_slot)
- Unique (patient_id, active_slot)
 
### Table: doctor_availability
- id: INT, Primary Key, Auto Increment
- doctor_id: INT, Not Null, Foreign Key → doctors(id), On Delete Cascade
- available_from: DATETIME, Not Null
- available_to: DATETIME, Not Null
- Unique (doctor_id, available_from)
- Check (available_to > available_from)
 
### Table: payments
- id: INT, Primary Key, Auto Increment
- appointment_id: INT, Not Null, Foreign Key → appointments(id), On Delete Restrict
- amount: DECIMAL(10,2), Not Null
- method: VARCHAR(20), Not Null (cash, card, transfer)
- status: VARCHAR(20), Not Null, Default 'PENDING'
- paid_at: DATETIME
 
### Design decisions
- **Deleting a patient or doctor:** accounts are deactivated (`is_active = FALSE`), not deleted, so medical and payment history is kept. `RESTRICT` blocks accidental deletion.
- **History retention:** not "forever" by default. The retention period should follow the applicable health-data law, after which records are deleted or anonymised.
- **Overlapping appointments:** not allowed. Since slots start on the hour, the unique keys stop double booking. Cancelled appointments give a `NULL` active_slot, so the slot can be booked again.
- **Availability:** each doctor has their own time ranges. The service layer checks that a booking falls inside one, and that ranges don't overlap.
- **Validation:** email format, phone format and on-the-hour times are checked in Java.
- **Prescriptions:** each one is tied to an appointment and stored in MongoDB.
 
## MongoDB Collection Design
 
### Collection: prescriptions
 
```json
{
  "_id": { "$oid": "64abc1234567890abcdef123" },
  "schemaVersion": 1,
  "appointmentId": 51,
  "patientId": 12,
  "doctorId": 4,
  "issuedAt": { "$date": "2026-12-16T10:30:00Z" },
  "medications": [
    {
      "name": "Paracetamol",
      "dosage": "500mg",
      "instructions": "Take 1 tablet every 6 hours",
      "durationDays": 5
    }
  ],
  "doctorNotes": "Come back if the fever lasts more than 3 days.",
  "refillCount": 0,
  "pharmacy": { "name": "Central Pharmacy", "city": "Casablanca" },
  "tags": ["fever", "short-term"],
  "attachments": [
    { "fileName": "lab-result.pdf", "mimeType": "application/pdf", "url": "/files/lab-result.pdf" }
  ],
  "metadata": { "createdBy": 4, "updatedAt": null }
}
```
 
### Collection: messages
 
```json
{
  "_id": { "$oid": "64abc1234567890abcdef456" },
  "schemaVersion": 1,
  "appointmentId": 51,
  "sender": { "role": "PATIENT", "id": 12 },
  "recipient": { "role": "DOCTOR", "id": 4 },
  "body": "Can I take this medication with food?",
  "sentAt": { "$date": "2026-12-16T18:05:00Z" },
  "readAt": null,
  "attachments": []
}
```
 
### Design decisions
- **IDs, not full patient objects:** copies of patient data would go out of date and spread sensitive information. The service layer fetches details from MySQL.
- **No cross-database foreign keys:** the service layer must check that `appointmentId`, `patientId` and `doctorId` exist and match.
- **Embedded data:** medications and attachment details are read with their prescription. Files themselves are stored outside the document.
- **Schema evolution:** new optional fields can be added without a migration. `schemaVersion` lets the code handle older documents.
 
