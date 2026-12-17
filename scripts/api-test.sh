#!/usr/bin/env bash
# Smoke test for the running app, using the sample data in db/. Usage: bash scripts/api-test.sh
BASE=${BASE:-http://localhost:8080}

call() { # label expected-status curl-arguments...
  local label=$1 expected=$2; shift 2
  local out code
  out=$(curl -s -w '\n%{http_code}' "$@")
  code=${out##*$'\n'}
  BODY=${out%$'\n'*}
  [ "$code" = "$expected" ] && echo "PASS $code  $label" || echo "FAIL $code (expected $expected)  $label  $BODY"
}
json=(-H 'Content-Type: application/json')
token() { printf '%s' "$BODY" | sed -E 's/.*"token":"([^"]+)".*/\1/'; }

call "admin login" 200 "${json[@]}" -d '{"username":"admin","password":"admin@1234"}' "$BASE/admin"; ADMIN=$(token)
call "admin wrong password" 401 "${json[@]}" -d '{"username":"admin","password":"nope"}' "$BASE/admin"
call "doctor login" 200 "${json[@]}" -d '{"email":"emily.adams@example.com","password":"pass12345"}' "$BASE/doctor/login"; DOCTOR=$(token)
call "patient login" 200 "${json[@]}" -d '{"email":"jane.doe@example.com","password":"pass12345"}' "$BASE/patient/login"; PATIENT=$(token)
call "login without password" 400 "${json[@]}" -d '{"email":"jane.doe@example.com"}' "$BASE/patient/login"

call "list doctors" 200 "$BASE/doctor"
call "filter doctors" 200 "$BASE/doctor/filter/Emily/AM/Cardiology"
call "availability" 200 "$BASE/doctor/availability/patient/1/2027-03-01/$PATIENT"
call "delete doctor with patient token" 401 -X DELETE "$BASE/doctor/1/$PATIENT"

call "patient details" 200 "$BASE/patient/$PATIENT"
call "doctor appointments" 200 "$BASE/appointments/2026-12-15/null/$DOCTOR"
call "bad token" 401 "$BASE/appointments/2026-12-15/null/abc"

BOOKING='{"doctor":{"id":1},"patient":{"id":1},"appointmentTime":"2027-03-01T09:00:00","status":0}'
call "book appointment" 201 "${json[@]}" -d "$BOOKING" "$BASE/appointments/$PATIENT"
call "book same slot again" 409 "${json[@]}" -d "$BOOKING" "$BASE/appointments/$PATIENT"
call "my upcoming appointments" 200 "$BASE/patient/filter/future/null/$PATIENT"
ID=$(printf '%s' "$BODY" | tr '{' '\n' | grep '2027-03-01T09:00' | sed -E 's/.*"id":([0-9]+).*/\1/' | head -1)
call "cancel that appointment" 200 -X DELETE "$BASE/appointments/$ID/$PATIENT"

call "read prescription" 200 "$BASE/prescription/1/$DOCTOR"
