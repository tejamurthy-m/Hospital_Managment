# Hospital Management System – AAT Project Report & Diagrams

## 1. Project Abstract
**MediCare HMS** is a desktop-based Hospital Management System developed using Java Swing, JDBC, and MySQL. It replaces manual paper-based hospital registers with an integrated digital system for managing patient registrations, doctor schedules, appointment bookings, and patient billing. The project demonstrates core Object-Oriented Programming (OOP) principles—Encapsulation, Inheritance, Polymorphism, Abstraction, Interfaces, Collections, and Exception Handling—within a clean layered architecture.

## 2. Introduction
Hospitals handle daily workflows involving patient intake, doctor assignments, appointment tracking, and invoice generation. Managing these records manually leads to data duplication, slow retrieval, and billing errors. This project provides a responsive, modern Java Swing desktop application backed by a relational MySQL database.

## 3. Problem Statement
Small and medium-sized clinics often rely on spreadsheets or paper registers, resulting in:
- Difficulty searching patient histories quickly.
- Double-booking or invalid appointment entries.
- Manual fee calculation mistakes during billing.
- Lack of real-time operational summaries (total patients, completed visits, revenue).

## 4. Objectives
- Implement a secure login system using SHA-256 password hashing.
- Provide a live MySQL-backed dashboard with key hospital metrics.
- Support full CRUD and search operations for Patients and Doctors.
- Enforce valid foreign-key relationships in Appointment booking and Billing.
- Demonstrate practical Java OOP concepts in a modular codebase.

## 5. Existing System vs. Proposed System

| Aspect | Existing Manual System | Proposed MediCare HMS |
| :--- | :--- | :--- |
| **Record Storage** | Paper files / disconnected sheets | Centralized MySQL relational database |
| **Search Speed** | Slow manual lookup | Instant SQL `LIKE` & ID search |
| **Data Integrity** | Prone to invalid IDs & duplicates | Foreign keys, `UNIQUE` constraints & input validation |
| **Billing** | Manual calculation | Auto-fetched consultation fee + JDBC transaction |
| **Reporting** | Manual counting | Real-time Dashboard KPIs |

## 6. Functional Requirements
1. **Authentication**: Validate username and password against `users` table; support logout.
2. **Dashboard**: Display total patients, doctors, appointments, completed appointments, and revenue.
3. **Patient Management**: Register, view, update, delete, and search patients.
4. **Doctor Management**: Add, view, update, delete, and search doctors.
5. **Appointment Management**: Book, update, complete, and cancel appointments for valid patients and doctors.
6. **Billing Management**: Generate bills for unbilled appointments, calculate totals, persist via transaction, and print receipts.

## 7. Non-Functional Requirements
- **Usability**: Clean, modern Swing UI with consistent colors, fonts, and confirmation dialogs.
- **Security**: Passwords hashed with SHA-256; all SQL queries use `PreparedStatement` to prevent SQL injection.
- **Maintainability**: Layered separation (`model`, `dao`, `service`, `view`, `components`, `database`).
- **Reliability**: Graceful error handling for invalid inputs and database connection failures.

## 8. Software and Hardware Requirements
- **Software**: Windows 10/11, Java JDK 17+, MySQL Server 8.0+, MySQL Connector/J, IntelliJ IDEA / Eclipse / VS Code.
- **Hardware**: Intel i3 or higher, 4 GB RAM minimum (8 GB recommended), 500 MB free disk space.

---

## 9. System Architecture Diagram

```mermaid
flowchart TB
    UI["View Layer (Java Swing)\nLoginFrame, DashboardFrame, Panels"] --> SVC["Service Layer\nAuthService, BillingService"]
    UI --> DAO
    SVC --> DAO["DAO Layer (JDBC)\nUserDAO, PatientDAO, DoctorDAO, AppointmentDAO, BillDAO"]
    DAO --> DBCONN["DBConnection\n(DriverManager)"]
    DAO --> MODEL["Model Layer (OOP)\nPerson, Patient, Doctor, Appointment, Bill, User"]
    DBCONN --> MYSQL[("MySQL Database\nhospital_management")]
```

---

## 10. Use-Case Diagram (Admin / Staff Workflow)

```mermaid
flowchart LR
    Actor(["Hospital Staff / Admin"])
    Actor --> UC1["Login / Logout"]
    Actor --> UC2["View Live Dashboard"]
    Actor --> UC3["Manage Patients (CRUD & Search)"]
    Actor --> UC4["Manage Doctors (CRUD & Search)"]
    Actor --> UC5["Book / Update / Cancel Appointments"]
    Actor --> UC6["Generate & Print Bills"]
```

---

## 11. UML Class Diagram

```mermaid
classDiagram
    class Displayable {
        <<interface>>
        +toSummaryText() String
    }

    class Person {
        <<abstract>>
        -int id
        -String name
        -String phone
        +getRole()* String
        +getDetailsSummary()* String
        +toSummaryText() String
    }

    class Patient {
        -int age
        -String gender
        -String address
        -String disease
        +getRole() String
        +getDetailsSummary() String
    }

    class Doctor {
        -String specialization
        -double consultationFee
        +getRole() String
        +getDetailsSummary() String
    }

    class Appointment {
        -int appointmentId
        -int patientId
        -int doctorId
        -Date appointmentDate
        -String appointmentTime
        -String status
        +toSummaryText() String
    }

    class Bill {
        -int billId
        -int patientId
        -int appointmentId
        -double consultationFee
        -double additionalCharges
        -double totalAmount
        -Date billDate
        +toSummaryText() String
    }

    Displayable <|.. Person
    Displayable <|.. Appointment
    Displayable <|.. Bill
    Person <|-- Patient
    Person <|-- Doctor
```

---

## 12. ER Diagram

```mermaid
erDiagram
    USERS {
        int user_id PK
        varchar username UK
        varchar password_hash
    }
    PATIENTS {
        int patient_id PK
        varchar name
        int age
        varchar gender
        varchar phone
        varchar address
        varchar disease
    }
    DOCTORS {
        int doctor_id PK
        varchar name
        varchar specialization
        varchar phone
        decimal consultation_fee
    }
    APPOINTMENTS {
        int appointment_id PK
        int patient_id FK
        int doctor_id FK
        date appointment_date
        varchar appointment_time
        enum status
    }
    BILLS {
        int bill_id PK
        int patient_id FK
        int appointment_id FK
        decimal consultation_fee
        decimal additional_charges
        decimal total_amount
        date bill_date
    }

    PATIENTS ||--o{ APPOINTMENTS : books
    DOCTORS ||--o{ APPOINTMENTS : attends
    PATIENTS ||--o{ BILLS : receives
    APPOINTMENTS ||--o| BILLS : generates
```

---

## 13. Database Table Descriptions
1. **`users`**: Stores login credentials (`user_id` PK, `username` UNIQUE, `password_hash` SHA-256).
2. **`patients`**: Stores patient demographics and medical complaints (`patient_id` PK, `CHECK (age > 0 AND age <= 130)`).
3. **`doctors`**: Stores doctor profiles and consultation fees (`doctor_id` PK, `CHECK (consultation_fee >= 0)`).
4. **`appointments`**: Links `patients` and `doctors` via foreign keys with `status` (`Scheduled`, `Completed`, `Cancelled`).
5. **`bills`**: Links `patients` and `appointments` (`appointment_id` UNIQUE to prevent duplicate billing).

---

## 14. Explanation of OOP Concepts Used
- **Encapsulation**: All fields in `Person`, `Patient`, `Doctor`, `Appointment`, `Bill`, and `User` are `private` with validation in public setters.
- **Inheritance**: `Patient` and `Doctor` extend `Person`, reusing `id`, `name`, and `phone`.
- **Abstraction**: `Person` is an `abstract` class; `Displayable` is an `interface` defining `toSummaryText()`.
- **Polymorphism**: `Patient` and `Doctor` override `getRole()` and `getDetailsSummary()`; `PatientDAO.searchPatients(...)` and `DoctorDAO.searchDoctors(...)` demonstrate method overloading (by `int` ID vs. `String` keyword).
- **Constructors**: Default and parameterized constructors in every model class.
- **Collections**: `ArrayList<Patient>`, `ArrayList<Doctor>`, `ArrayList<Appointment>`, and `ArrayList<Bill>` used for DAO results.
- **Exception Handling**: `try-catch` blocks handle `SQLException`, `IllegalArgumentException`, and `NumberFormatException` with user-friendly dialogs.

---

## 15. Algorithms & Application Workflow
1. **Login**: Hash input password with SHA-256 → compare with `users.password_hash` → open `DashboardFrame` on match.
2. **Billing Transaction**:
   - Start JDBC transaction (`setAutoCommit(false)`).
   - Verify no existing bill for `appointment_id`.
   - Insert record into `bills`.
   - Update `appointments.status = 'Completed'`.
   - Commit transaction (or rollback on any error).

---

## 16. Testing Methodology
- **Compilation & Static Verification**: All Java files compiled cleanly with `javac` (JDK 27).
- **Unit/Model Verification**: Verified `Patient`, `Doctor`, `AuthService.hashPassword()`, and `BillingService.calculateTotal()` via JShell.
- **Integration & UI Testing**: Functional test cases for Login, CRUD, Search, Appointment booking, and Billing.

---

## 17. Test Cases

| TC ID | Module | Test Scenario | Expected Result | Status |
| :--- | :--- | :--- | :--- | :--- |
| TC-01 | Login | Enter `admin` / `admin123` | Opens `DashboardFrame` | Ready for live DB test |
| TC-02 | Login | Enter wrong password | Displays error dialog | Ready for live DB test |
| TC-03 | Patient | Register with 9-digit phone | Shows validation error (`10 digits`) | Verified in `Person.setPhone` |
| TC-04 | Patient | Register valid patient | Saves to MySQL & refreshes table | Ready for live DB test |
| TC-05 | Doctor | Search by specialization | Filters table to matching doctors | Ready for live DB test |
| TC-06 | Appointment | Book with invalid date | Shows `YYYY-MM-DD` format error | Verified in `AppointmentPanel` |
| TC-07 | Billing | Generate bill for appointment | Saves bill, marks appointment `Completed`, shows receipt | Ready for live DB test |

---

## 18. Screenshots of the Application
*(Capture screenshots of LoginFrame, DashboardHomePanel, PatientPanel, DoctorPanel, AppointmentPanel, and BillingPanel during your live MySQL run and paste them here before final submission.)*

---

## 19. Results
The Hospital Management System compiles cleanly, enforces OOP design and input validation, and integrates all five modules with MySQL via JDBC.

## 20. Conclusion
This project demonstrates how Java OOP principles and a layered architecture can be combined with Java Swing and MySQL to build a practical, maintainable desktop application.

## 21. Future Enhancements
- Role-based access control (Admin vs. Receptionist vs. Doctor).
- Export bills and patient reports directly to PDF.
- Appointment time-slot conflict detection per doctor.

## 22. Individual Team Member Contributions
- **Student 1**: MySQL Schema (`hospital_management.sql`), `DBConnection`, Patient Management (`Patient`, `PatientDAO`, `PatientPanel`).
- **Student 2**: Doctor & Appointment Management (`Doctor`, `DoctorDAO`, `DoctorPanel`, `Appointment`, `AppointmentDAO`, `AppointmentPanel`).
- **Student 3**: Billing & OOP Core (`Person`, `Displayable`, `Bill`, `BillDAO`, `BillingService`, `BillingPanel`).
- **Student 4**: Auth & Dashboard UI (`User`, `UserDAO`, `AuthService`, `LoginFrame`, `DashboardFrame`, `DashboardHomePanel`, `Sidebar`, `StatCard`, `UIUtils`).
