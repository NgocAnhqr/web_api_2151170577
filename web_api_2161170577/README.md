# Clinic Management System (web_api_2161170577)

## Overview
A Spring Boot RESTful API for managing a clinic system.
Includes Patient, Doctor, Schedule, Appointment management with JWT Authentication and Role-based authorization.

## Technology Stack
- Spring Boot 3+
- Spring Data JPA
- MySQL
- Spring Security + JWT
- Springdoc OpenAPI (Swagger UI)

## Prerequisites
- JDK 17+
- Maven
- MySQL Database named `db_exam_2161170577`

## Database Configuration
Ensure your MySQL server is running on port 3306.
Update `src/main/resources/application.properties` if your username/password differs from:
```properties
spring.datasource.username=root
spring.datasource.password=
```

## How to Run
1. Open terminal at the project root `web_api_2161170577`.
2. Run the application:
   ```bash
   mvn spring-boot:run
   ```
3. The application will start on port `8080`.
4. Swagger UI will be available at: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

## Use Cases
1. **Authentication**:
   - Register Patient: `POST /api/auth/register/patient`
   - Register Doctor: `POST /api/auth/register/doctor`
   - Login: `POST /api/auth/login` (Returns Bearer Token)

2. **Swagger Authorization**:
   - Copy the token from login response.
   - Click "Authorize" button in Swagger UI.
   - Enter `Bearer <your_token>`.

3. **Clinics**:
   - Book Appointment (Patient)
   - Manage Schedules (Doctor)
   - Confirm/Complete Appointments (Doctor)

## Seeder Data
When running for the first time, the application seeds:
- 5 Patients (pass: 123456)
- 8 Doctors (pass: 123456)
- 12 Appointments
