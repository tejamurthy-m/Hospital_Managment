# Hospital Management System — AAT Documentation & Viva Guide

## 1. Project Abstract
The Hospital Management System (HMS) is a Java Swing desktop application backed by a MySQL relational database via JDBC. It digitizes core hospital workflows—staff authentication, live operational dashboard metrics, patient registration, doctor management, appointment scheduling, and patient billing—while demonstrating practical Object-Oriented Programming (OOP) principles.

## 2. Introduction
Hospitals handle high volumes of patient, doctor, appointment, and billing records daily. Manual registers are error-prone and slow to search. This project provides a clean, layered Java desktop application with persistent MySQL storage.

## 3. Problem Statement
Paper-based or disconnected spreadsheet workflows cause duplicate patient entries, scheduling conflicts with invalid doctor/patient references, slow record lookup, and manual billing calculation errors.

## 4. Objectives
- Provide secure staff login using SHA-256 password hashing.
- Display real-time hospital statistics on a modern dashboard.
- Implement full CRUD and search for Patients and Doctors.
- Enforce valid patient/doctor foreign keys in Appointment scheduling.
- Automate billing calculation with transactional persistence and printable receipts.
- Apply Encapsulation, Inheritance, Abstraction, Polymorphism, Collections, and Exception Handling cleanly.

## 5. Existing System vs. Proposed System
- **Existing System:** Manual registers or unlinked files; hard to search, no referential integrity, manual fee totals.
- **Proposed System:** Centralized MySQL database with foreign keys, instant search, automatic fee calculation, and a modern Navy/Teal Swing UI.

## 6. Functional Requirements
1. **Login:** Authenticate against `users` table; show error on invalid credentials; logout.
2. **Dashboard:** Live counts for patients, doctors, appointments, completed appointments, and total billing revenue.
3. **Patient Management:** Register, view, update, delete, and search by ID or name.
4. **Doctor Management:** Add, view, update, delete, and search by ID, name, or specialization.
5. **Appointment Management:** Book, view, update, cancel, and change status (`Scheduled`, `Completed`, `Cancelled`).
6. **Billing Management:** Select appointment, auto-fill consultation fee, add extra charges, auto-calculate total, save transactionally, view history, and print summary.

## 7. Non-Functional Requirements
- **Usability:** Consistent fonts, colors, confirmation dialogs, and clear validation alerts.
- **Security:** `PreparedStatement` to prevent SQL injection; SHA-256 hashed passwords.
- **Reliability:** JDBC transactions (`commit`/`rollback`) for billing + appointment completion.
- **Maintainability:** Separation of concerns (`model`, `dao`, `database`, `service`, `components`, `view`).

## 8. Software & Hardware Requirements
- **Software:** Windows 10/11, Java JDK 8+, MySQL 5.7+/8.0+, MySQL Connector/J, IntelliJ/Eclipse/NetBeans/VS Code.
- **Hardware:** 4 GB RAM minimum, 500 MB free disk space, 1280×720+ display.

## 9. System Architecture Diagram
```mermaid
flowchart TB
    UI["Presentation Layer (Swing: view, components)"] --> SVC["Service Layer (AuthService, BillingService)"]
    SVC --> DAO["DAO Layer (UserDAO, PatientDAO, DoctorDAO, AppointmentDAO, BillDAO)"]
    DAO --> DB["Database Layer (DBConnection + MySQL)"]
```

## 10. Use-Case Diagram
```mermaid
flowchart LR
    Staff(["Hospital Staff / Admin"])
    Staff --> UC1["Login / Logout"]
    Staff --> UC2["View Dashboard Statistics"]
    Staff --> UC3["Manage Patients (CRUD & Search)"]
    Staff --> UC4["Manage Doctors (CRUD & Search)"]
    Staff --> UC5["Manage Appointments"]
    Staff --> UC6["Generate & Print Bills"]
```

## 11. UML Class Diagram (Core Models)
```mermaid
classDiagram
    class Validatable {
        <<interface>>
        +validate() void
    }
    class Person {
        <<abstract>>
        -int id
        -String name
        -String phone
        +getRoleSummary()* String
    }
    class Patient {
        -int age
        -String gender
        -String address
        -String disease
        +validate() void
        +getRoleSummary() String
    }
    class Doctor {
        -String specialization
        -double consultationFee
        +validate() void
        +getRoleSummary() String
    }
    class Appointment {
        -int appointmentId
        -int patientId
        -int doctorId
        -String appointmentDate
        -String appointmentTime
        -String status
        +validate() void
    }
    class Bill {
        -int billId
        -int patientId
        -int appointmentId
        -double consultationFee
        -double additionalCharges
        -double totalAmount
        -String billDate
        +validate() void
    }

    Person <|-- Patient
    Person <|-- Doctor
    Validatable <|.. Patient
    Validatable <|.. Doctor
    Validatable <|.. Appointment
    Validatable <|.. Bill
```

## 12. ER Diagram
```mermaid
erDiagram
    USERS { int user_id PK; varchar username UK; varchar password_hash }
    PATIENTS { int patient_id PK; varchar name; int age; varchar gender; varchar phone; varchar address; varchar disease }
    DOCTORS { int doctor_id PK; varchar name; varchar specialization; varchar phone; decimal consultation_fee }
    APPOINTMENTS { int appointment_id PK; int patient_id FK; int doctor_id FK; date appointment_date; time appointment_time; enum status }
    BILLS { int bill_id PK; int patient_id FK; int appointment_id FK; decimal consultation_fee; decimal additional_charges; decimal total_amount; date bill_date }

    PATIENTS ||--o{ APPOINTMENTS : books
    DOCTORS ||--o{ APPOINTMENTS : attends
    PATIENTS ||--o{ BILLS : billed_for
    APPOINTMENTS ||--o| BILLS : generates
```

## 13. Database Table Descriptions
- `users`: Staff login accounts (`user_id`, unique `username`, `password_hash`).
- `patients`: Patient demographics and complaint (`patient_id`, `name`, `age`, `gender`, `phone`, `address`, `disease`).
- `doctors`: Doctor profiles and fee (`doctor_id`, `name`, `specialization`, `phone`, `consultation_fee`).
- `appointments`: Links `patient_id` and `doctor_id` with `appointment_date`, `appointment_time`, and `status`.
- `bills`: Links `patient_id` and `appointment_id` with `consultation_fee`, `additional_charges`, `total_amount`, `bill_date`.

## 14. OOP Concepts Used
- **Encapsulation:** Private fields in `Person`, `Patient`, `Doctor`, `Appointment`, `Bill`, `User` with public getters/setters.
- **Inheritance:** `Patient` and `Doctor` extend `Person` to reuse `id`, `name`, `phone`, and `validateBaseFields()`.
- **Abstraction:** `abstract class Person` and `interface Validatable`.
- **Polymorphism:** Overriding `getRoleSummary()` and `toString()` in `Patient` and `Doctor`; overloading `calculateTotal()` in `BillingService` and constructors in models.
- **Exception Handling:** `SQLException`, `IllegalArgumentException`, `NumberFormatException`, `PrinterException`.
- **Collections:** `ArrayList<Patient>`, `ArrayList<Doctor>`, `ArrayList<Appointment>`, `ArrayList<Bill>`.

## 15. Algorithms & Application Workflow
1. `Main` launches `LoginFrame`.
2. `AuthService.authenticate()` hashes password with SHA-256 and compares with `UserDAO.findByUsername()`.
3. On success, `DashboardFrame` opens and loads live counts from DAOs.
4. `BillingService.generateBill()` computes `total = consultationFee + additionalCharges` and invokes `BillDAO.createBillAndCompleteAppointment()` inside a JDBC transaction.

## 16. Testing Methodology
Manual functional testing + boundary validation testing + database persistence verification across application restarts.

## 17. Test Cases
| ID | Test Case | Input | Expected Result | Status |
| :--- | :--- | :--- | :--- | :--- |
| TC1 | Valid Login | `admin` / `admin123` | Opens `DashboardFrame` | Ready to verify |
| TC2 | Invalid Login | `admin` / `wrong` | Error dialog shown | Ready to verify |
| TC3 | Add Patient (Invalid Phone) | Phone `12345` | Validation warning: 10 digits required | Ready to verify |
| TC4 | Add Patient (Valid) | Valid fields | Saved in MySQL, table refreshes | Ready to verify |
| TC5 | Search Patient | Name `Aarav` | Matching row displayed | Ready to verify |
| TC6 | Book Appointment | Existing Patient & Doctor | Saved with status `Scheduled` | Ready to verify |
| TC7 | Generate Bill | Fee `500`, Extra `250` | Total `750.00`, saved, Appt → `Completed` | Ready to verify |

## 18. Screenshots
*(Capture screenshots of Login, Dashboard, Patients, Doctors, Appointments, and Billing screens after importing SQL and running the app.)*

## 19. Results & 20. Conclusion
The system successfully integrates Java Swing with MySQL using a clean layered OOP architecture, fulfilling all hospital administration requirements.

## 21. Future Enhancements
- Role-based access control (Admin vs. Doctor vs. Receptionist).
- Export bills directly to PDF.
- Medicine inventory and pharmacy billing.

## 22. Individual Team Member Contributions
- **Student 1:** `hospital_management.sql`, `DBConnection.java`, `Patient.java`, `PatientDAO.java`, `PatientPanel.java`.
- **Student 2:** `Doctor.java`, `DoctorDAO.java`, `DoctorPanel.java`, `Appointment.java`, `AppointmentDAO.java`, `AppointmentPanel.java`.
- **Student 3:** `Validatable.java`, `Person.java`, `Bill.java`, `BillDAO.java`, `BillingService.java`, `BillingPanel.java`.
- **Student 4:** `User.java`, `UserDAO.java`, `AuthService.java`, `LoginFrame.java`, `DashboardFrame.java`, `DashboardPanel.java`, `Sidebar.java`, `StatCard.java`, `UIStyle.java`, `Main.java`.

---

## Presentation Outline (9 Slides)
1. Title & Team Members
2. Problem Statement & Objectives
3. System Architecture (4-Layer Design)
4. OOP Concepts Applied (Class Hierarchy)
5. Database ER Diagram & Schema
6. Live Demo: Login & Dashboard
7. Live Demo: Patient & Doctor CRUD
8. Live Demo: Appointment & Transactional Billing
9. Testing, Conclusion & Future Scope

## Demonstration Sequence
1. Show `hospital_management.sql` imported in MySQL.
2. Run `main.Main` and log in with `admin` / `admin123`.
3. Show live Dashboard cards.
4. Register a new Patient and search for them.
5. Add a new Doctor with consultation fee.
6. Book an Appointment for that Patient & Doctor.
7. Go to Billing, select the Appointment, add extra charges, generate bill, and show Dashboard revenue + completed count updated!

---

## 20 Viva Questions & Answers
1. **What is the architecture of your project?** A 4-layer architecture: Presentation (`view`, `components`), Service (`service`), Data Access (`dao`, `database`), and Model (`model`).
2. **Why did you use `Person` as an abstract class?** Because `Patient` and `Doctor` share `id`, `name`, `phone`, and base validation, while a generic `Person` should never be instantiated directly.
3. **Where is Inheritance used?** `Patient extends Person` and `Doctor extends Person`.
4. **Where is Polymorphism used?** Method overriding (`getRoleSummary()` and `toString()` in `Patient` and `Doctor`) and method overloading (`calculateTotal()` in `BillingService`).
5. **Why use an interface (`Validatable`)?** To enforce a common `validate()` contract across unrelated entities (`Patient`, `Doctor`, `Appointment`, `Bill`).
6. **How is Encapsulation achieved?** All model fields are `private` and accessed via `public` getters/setters with validation.
7. **Why use `PreparedStatement` instead of `Statement`?** It prevents SQL injection and pre-compiles SQL queries.
8. **How do you store passwords securely?** Using SHA-256 hashing in `AuthService.hashPassword()` before comparing with `password_hash` in MySQL.
9. **What is a JDBC transaction and where did you use it?** A unit of work where multiple SQL statements succeed or fail together (`setAutoCommit(false)`, `commit()`, `rollback()`). Used in `BillDAO.createBillAndCompleteAppointment()`.
10. **What collection did you use and why?** `ArrayList<T>` in DAOs to hold dynamic lists of database records.
11. **How does `CardLayout` help in `DashboardFrame`?** It lets us swap module panels (`Dashboard`, `Patients`, `Doctors`, `Appointments`, `Billing`) inside one window without opening multiple `JFrame`s.
12. **What happens if you try to delete a patient who has appointments?** MySQL throws a foreign key constraint `SQLException` (`ON DELETE RESTRICT`), which is caught and shown as a friendly error dialog.
13. **What is `SwingUtilities.invokeLater()`?** It ensures Swing GUI creation runs on the Event Dispatch Thread (EDT) for thread safety.
14. **How do you handle database connection failures?** `DBConnection.getConnection()` throws `SQLException`, caught in the UI layer to display a `JOptionPane` error.
15. **What is the role of `ResultSet`?** It holds tabular query results returned by `PreparedStatement.executeQuery()`.
16. **How are primary keys generated?** Using MySQL `AUTO_INCREMENT`.
17. **How is the bill total calculated?** `total_amount = consultation_fee + additional_charges` in `BillingService`.
18. **How do you print a bill?** Using `JTextArea.print()` in `BillingPanel`.
19. **What is `try-with-resources`?** A Java statement that automatically closes `Connection`, `PreparedStatement`, and `ResultSet` to prevent resource leaks.
20. **How do you compile and run from CLI?** `javac -cp "lib\mysql-connector-java-5.1.46-bin.jar" -d out ...` and `java -cp "out;lib\mysql-connector-java-5.1.46-bin.jar" main.Main`.

## Common Errors & Troubleshooting
- **`Access denied for user 'root'@'localhost'`:** Update `PASSWORD` in `src/database/DBConnection.java` to match your MySQL root password.
- **`Communications link failure`:** MySQL service is not running on port `3306`. Start MySQL / XAMPP / WAMP.
- **`Unknown database 'hospital_management'`:** Import `sql/hospital_management.sql` first.
- **`ClassNotFoundException: com.mysql.cj.jdbc.Driver`:** Ensure `lib\mysql-connector-java-5.1.46-bin.jar` is included in `-cp` when running `java`.
