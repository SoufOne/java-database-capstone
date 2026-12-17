/*
  Import getAllAppointments to fetch appointments from the backend
  Import createPatientRow to generate a table row for each patient appointment


  Get the table body where patient rows will be added
  Initialize selectedDate with today's date in 'YYYY-MM-DD' format
  Get the saved token from localStorage (used for authenticated API calls)
  Initialize patientName to null (used for filtering by name)


  Add an 'input' event listener to the search bar
  On each keystroke:
    - Trim and check the input value
    - If not empty, use it as the patientName for filtering
    - Else, reset patientName to "null" (as expected by backend)
    - Reload the appointments list with the updated filter


  Add a click listener to the "Today" button
  When clicked:
    - Set selectedDate to today's date
    - Update the date picker UI to match
    - Reload the appointments for today


  Add a change event listener to the date picker
  When the date changes:
    - Update selectedDate with the new value
    - Reload the appointments for that specific date


  Function: loadAppointments
  Purpose: Fetch and display appointments based on selected date and optional patient name

  Step 1: Call getAllAppointments with selectedDate, patientName, and token
  Step 2: Clear the table body content before rendering new rows

  Step 3: If no appointments are returned:
    - Display a message row: "No Appointments found for today."

  Step 4: If appointments exist:
    - Loop through each appointment and construct a 'patient' object with id, name, phone, and email
    - Call createPatientRow to generate a table row for the appointment
    - Append each row to the table body

  Step 5: Catch and handle any errors during fetch:
    - Show a message row: "Error loading appointments. Try again later."


  When the page is fully loaded (DOMContentLoaded):
    - Call renderContent() (assumes it sets up the UI layout)
    - Call loadAppointments() to display today's appointments by default
*/

import { getAllAppointments } from "./services/appointmentRecordService.js";
import { createPatientRow } from "./components/patientRows.js";

const tableBody = document.getElementById("patientTableBody");
const searchBar = document.getElementById("searchBar");
const datePicker = document.getElementById("datePicker");
const token = localStorage.getItem("token");

// en-CA formats as YYYY-MM-DD in local time
const today = () => new Date().toLocaleDateString("en-CA");

let selectedDate = today();
let patientName = "null"; // the backend expects "null" when there is no filter
let latestRequest = 0;

function showMessage(message) {
  const row = document.createElement("tr");
  const cell = document.createElement("td");
  cell.colSpan = 5;
  cell.className = "noPatientRecord";
  cell.textContent = message;
  row.append(cell);
  tableBody.replaceChildren(row);
}

async function loadAppointments() {
  const request = ++latestRequest;
  try {
    const data = await getAllAppointments(selectedDate, encodeURIComponent(patientName), token);
    if (request !== latestRequest) return;

    const appointments = data.appointments ?? [];
    if (!appointments.length) {
      showMessage(selectedDate === today() ? "No Appointments found for today." : "No Appointments found for this date.");
      return;
    }

    tableBody.replaceChildren(...appointments.map((a) => {
      const patient = { id: a.patientId, name: a.patientName, phone: a.patientPhone, email: a.patientEmail };
      return createPatientRow(patient, a.id, a.doctorId);
    }));
  } catch (error) {
    console.error("Error loading appointments:", error);
    if (request === latestRequest) showMessage("Error loading appointments. Try again later.");
  }
}

searchBar.addEventListener("input", () => {
  patientName = searchBar.value.trim() || "null";
  loadAppointments();
});

document.getElementById("todayButton").addEventListener("click", () => {
  selectedDate = today();
  datePicker.value = selectedDate;
  loadAppointments();
});

datePicker.addEventListener("change", () => {
  selectedDate = datePicker.value || today();
  loadAppointments();
});

datePicker.value = selectedDate;
loadAppointments();
