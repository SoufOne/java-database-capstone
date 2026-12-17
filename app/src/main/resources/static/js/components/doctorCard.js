/*
Import the overlay function for booking appointments from loggedPatient.js

  Import the deleteDoctor API function to remove doctors (admin role) from docotrServices.js

  Import function to fetch patient details (used during booking) from patientServices.js

  Function to create and return a DOM element for a single doctor card
    Create the main container for the doctor card
    Retrieve the current user role from localStorage
    Create a div to hold doctor information
    Create and set the doctor’s name
    Create and set the doctor's specialization
    Create and set the doctor's email
    Create and list available appointment times
    Append all info elements to the doctor info container
    Create a container for card action buttons
    === ADMIN ROLE ACTIONS ===
      Create a delete button
      Add click handler for delete button
     Get the admin token from localStorage
        Call API to delete the doctor
        Show result and remove card if successful
      Add delete button to actions container
   
    === PATIENT (NOT LOGGED-IN) ROLE ACTIONS ===
      Create a book now button
      Alert patient to log in before booking
      Add button to actions container
  
    === LOGGED-IN PATIENT ROLE ACTIONS === 
      Create a book now button
      Handle booking logic for logged-in patient   
        Redirect if token not available
        Fetch patient data with token
        Show booking overlay UI with doctor and patient info
      Add button to actions container
   
  Append doctor info and action buttons to the car
  Return the complete doctor card element
*/

import { deleteDoctor } from "../services/doctorServices.js";
import { getPatientData } from "../services/patientServices.js";

function element(tag, text, className) {
  const node = document.createElement(tag);
  if (text) node.textContent = text;
  if (className) node.className = className;
  return node;
}

export function createDoctorCard(doctor) {
  const card = element("div", "", "doctor-card");
  const role = localStorage.getItem("userRole");

  const info = element("div", "", "doctor-info");
  info.append(
    element("h3", doctor.name),
    element("p", `Specialty: ${doctor.specialty}`),
    element("p", `Email: ${doctor.email}`),
    element("p", `Available: ${(doctor.availableTimes ?? []).join(", ") || "No times set"}`)
  );

  const actions = element("div", "", "card-actions");
  const addButton = (label, onClick) => {
    const button = element("button", label);
    button.type = "button";
    button.addEventListener("click", onClick);
    actions.append(button);
  };

  if (role === "admin") {
    addButton("Delete", async () => {
      if (!confirm(`Delete ${doctor.name}?`)) return;
      const result = await deleteDoctor(doctor.id, localStorage.getItem("token"));
      alert(result.message || (result.success ? "Doctor deleted." : "Delete failed."));
      if (result.success) card.remove();
    });
  } else if (role === "patient") {
    addButton("Book Now", () => alert("Please log in to book an appointment."));
  } else if (role === "loggedPatient") {
    addButton("Book Now", async (event) => {
      const token = localStorage.getItem("token");
      if (!token) {
        window.location.href = "/";
        return;
      }
      const patient = await getPatientData(token);
      if (!patient) {
        alert("Could not load your details. Please log in again.");
        return;
      }
      // Loaded on demand so the admin page does not depend on patient code
      const { showBookingOverlay } = await import("../loggedPatient.js");
      showBookingOverlay(event, doctor, patient);
    });
  }

  card.append(info, actions);
  return card;
}
