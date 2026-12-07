# API contract (v1)

Base URL: `http://localhost:8080/api/v1`. Interactive docs: `http://localhost:8080/swagger-ui.html`.
No authentication: the app uses the seeded student (id `1`).

## GET /dashboard?studentId=1

`studentId` is optional (defaults to `1`).

200:
```json
{
  "student": { "id": 1, "fullName": "Jessica John Jones", "grade": "FS1 Acacia", "avatarUrl": null },
  "school":  { "id": 1, "name": "Greenfield International School", "logoUrl": null },
  "fee": { "annualFee": 340000.00, "interestRate": 0.00, "currency": "INR" },
  "activationStatus": "NOT_ACTIVATED"
}
```
- `fee` is `null` if the student has no fee record.
- `activationStatus`: `NOT_ACTIVATED` | `ACTIVATED`.
- 404 `{ "message": "Student 99 not found" }`, 400 `{ "message": "Malformed request" }` for a non-numeric id.

## POST /activations

Request (`fullName` is the "Name as in PAN Card" field):
```json
{
  "studentId": 1,
  "phone": "+918329230390",
  "pan": "EEAPS6789R",
  "fullName": "KRISHNA KUMAR SINGH",
  "email": "xyz@gmail.com"
}
```

| Field | Rule | Error message |
|---|---|---|
| studentId | required | Student id is required |
| fullName | required, max 100 | Full name is required |
| phone | `^\+91\d{10}$` | Phone must be +91 followed by 10 digits |
| email | `^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.com$` | Enter a valid email address ending in .com |
| pan | `^[A-Z]{5}[0-9]{4}[A-Z]$` | PAN must look like ABCDE1234F |

Responses:
- **201**
  ```json
  { "studentId": 1, "status": "ACTIVATED", "message": "Activation successful",
    "maskedPan": "EEAPS****R", "activatedAt": "2026-12-06T10:15:30Z" }
  ```
- **400** validation: `{ "message": "Validation failed", "errors": { "phone": "Phone must be +91 followed by 10 digits" } }`
  (malformed JSON: `{ "message": "Malformed request" }`)
- **404** unknown student: `{ "message": "Student 1 not found" }`
- **409** already activated: `{ "message": "This student is already activated" }`
- **500** `{ "message": "Something went wrong. Please try again." }`

## GET /activations/{studentId}

200 `{ "studentId": 1, "status": "ACTIVATED" }` (or `NOT_ACTIVATED`); 404 if the student does not exist.

## DELETE /dev/activations/{studentId}  (profile `dev` only)

204. Removes the activation so the flow can be re-run.

## Health

`GET /actuator/health`
