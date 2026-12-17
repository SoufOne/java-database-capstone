// Sample prescriptions, matching the completed appointments in mysql-data.sql
db = db.getSiblingDB('prescriptions');

db.prescriptions.insertMany([
    { patientName: 'Jane Doe', appointmentId: NumberLong(1), medication: 'Atorvastatin', dosage: '10mg', doctorNotes: 'Take 1 tablet every evening.' },
    { patientName: 'John Smith', appointmentId: NumberLong(2), medication: 'Ibuprofen', dosage: '400mg', doctorNotes: 'Take after meals if the headache returns.' },
    { patientName: 'Emily Rose', appointmentId: NumberLong(3), medication: 'Naproxen', dosage: '250mg', doctorNotes: 'Twice daily for 7 days.' },
    { patientName: 'Michael Jordan', appointmentId: NumberLong(4), medication: 'Paracetamol', dosage: '500mg', doctorNotes: 'Every 6 hours while the fever lasts.' }
]);
