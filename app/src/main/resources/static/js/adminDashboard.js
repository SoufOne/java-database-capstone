/*
  This script handles the admin dashboard functionality for managing doctors:
  - Loads all doctor cards
  - Filters doctors by name, time, or specialty
  - Adds a new doctor via modal form


  Attach a click listener to the "Add Doctor" button
  When clicked, it opens a modal form using openModal('addDoctor')


  When the DOM is fully loaded:
    - Call loadDoctorCards() to fetch and display all doctors


  Function: loadDoctorCards
  Purpose: Fetch all doctors and display them as cards

    Call getDoctors() from the service layer
    Clear the current content area
    For each doctor returned:
    - Create a doctor card using createDoctorCard()
    - Append it to the content div

    Handle any fetch errors by logging them


  Attach 'input' and 'change' event listeners to the search bar and filter dropdowns
  On any input change, call filterDoctorsOnChange()


  Function: filterDoctorsOnChange
  Purpose: Filter doctors based on name, available time, and specialty

    Read values from the search bar and filters
    Normalize empty values to null
    Call filterDoctors(name, time, specialty) from the service

    If doctors are found:
    - Render them using createDoctorCard()
    If no doctors match the filter:
    - Show a message: "No doctors found with the given filters."

    Catch and display any errors with an alert


  Function: renderDoctorCards
  Purpose: A helper function to render a list of doctors passed to it

    Clear the content area
    Loop through the doctors and append each card to the content area


  Function: adminAddDoctor
  Purpose: Collect form data and add a new doctor to the system

    Collect input values from the modal form
    - Includes name, email, phone, password, specialty, and available times

    Retrieve the authentication token from localStorage
    - If no token is found, show an alert and stop execution

    Build a doctor object with the form values

    Call saveDoctor(doctor, token) from the service

    If save is successful:
    - Show a success message
    - Close the modal and reload the page

    If saving fails, show an error message
*/

import { openModal } from "./components/modals.js";
import { createDoctorCard } from "./components/doctorCard.js";
import { getDoctors, filterDoctors, saveDoctor } from "./services/doctorServices.js";

// Used by the inline handler in the header and by modals.js
window.openModal = openModal;

const content = document.getElementById("content");
const searchBar = document.getElementById("searchBar");
const filterTime = document.getElementById("filterTime");
const filterSpecialty = document.getElementById("filterSpecialty");
let latestRequest = 0;

function renderDoctorCards(doctors) {
  content.replaceChildren(...doctors.map(createDoctorCard));
  if (!doctors.length) content.textContent = "No doctors found with the given filters.";
}

function fillSpecialties(doctors) {
  const names = [...new Set(doctors.map((d) => d.specialty))].sort();
  names.forEach((name) => filterSpecialty.add(new Option(name, name)));
}

async function loadDoctorCards() {
  const doctors = await getDoctors();
  renderDoctorCards(doctors);
  fillSpecialties(doctors);
}

async function filterDoctorsOnChange() {
  const request = ++latestRequest;
  try {
    const result = await filterDoctors(searchBar.value.trim(), filterTime.value, filterSpecialty.value);
    // Ignore responses that arrive after a newer search
    if (request === latestRequest) renderDoctorCards(result.doctors ?? []);
  } catch (error) {
    alert(`Error filtering doctors: ${error.message}`);
  }
}

window.adminAddDoctor = async () => {
  const value = (id) => document.getElementById(id).value.trim();
  const token = localStorage.getItem("token");
  if (!token) {
    alert("You are not logged in. Please log in again.");
    return;
  }

  const doctor = {
    name: value("doctorName"),
    specialty: value("specialization"),
    email: value("doctorEmail"),
    password: document.getElementById("doctorPassword").value,
    phone: value("doctorPhone"),
    availableTimes: [...document.querySelectorAll('input[name="availability"]:checked')].map((box) => box.value)
  };

  const result = await saveDoctor(doctor, token);
  if (result.success) {
    alert(result.message || "Doctor added.");
    document.getElementById("modal").style.display = "none";
    window.location.reload();
  } else {
    alert(result.message || "Could not add the doctor.");
  }
};

searchBar.addEventListener("input", filterDoctorsOnChange);
filterTime.addEventListener("change", filterDoctorsOnChange);
filterSpecialty.addEventListener("change", filterDoctorsOnChange);

loadDoctorCards();
