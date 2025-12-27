# API Documentation

## Authentication
| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/api/auth/login` | Login for Patient/Doctor | No |
| POST | `/api/auth/register/patient` | Register new Patient | No |
| POST | `/api/auth/register/doctor` | Register new Doctor | No |

## Patients
| Method | Endpoint | Description | Roles |
|--------|----------|-------------|-------|
| GET | `/api/patients` | List all patients | DOCTOR |
| GET | `/api/patients/{id}` | Get patient detail | DOCTOR, PATIENT |
| PUT | `/api/patients/{id}` | Update patient info | PATIENT |
| DELETE | `/api/patients/{id}` | Delete patient | DOCTOR |

## Doctors
| Method | Endpoint | Description | Roles |
|--------|----------|-------------|-------|
| GET | `/api/doctors` | List all doctors | Public/Auth |
| GET | `/api/doctors/{id}` | Get doctor detail | Public/Auth |
| PUT | `/api/doctors/{id}` | Update doctor info | DOCTOR |
| GET | `/api/doctors/{id}/schedules` | Get schedules | Public/Auth |
| POST | `/api/doctors/{id}/schedules` | Add schedule | DOCTOR |

## Appointments
| Method | Endpoint | Description | Roles |
|--------|----------|-------------|-------|
| POST | `/api/appointments` | Book appointment | PATIENT |
| GET | `/api/appointments/my-appointments` | Get user's appointments | PATIENT, DOCTOR |
| PATCH | `/api/appointments/{id}/cancel` | Cancel appointment | PATIENT, DOCTOR |
| PATCH | `/api/appointments/{id}/confirm` | Confirm appointment | DOCTOR |
| PATCH | `/api/appointments/{id}/complete` | Complete appointment | DOCTOR |
