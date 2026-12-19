# Presentation & Viva Preparation Guide

## 1. 10-Slide Presentation Outline
1. **Title Slide**: MediCare HMS – Hospital Management System (Java Swing + MySQL), Team Members & Guide.
2. **Problem Statement & Objectives**: Limitations of paper registers and goals of automation.
3. **System Architecture**: 4-layer design (`View` → `Service` → `DAO` → `Model` → `MySQL`).
4. **Database ER Design**: 5 tables (`users`, `patients`, `doctors`, `appointments`, `bills`) and foreign keys.
5. **OOP Concepts Applied**: Abstraction (`Person`, `Displayable`), Inheritance, Polymorphism, Encapsulation.
6. **Module 1 & 2**: Login (SHA-256) & Live Dashboard (KPI `StatCard`s).
7. **Module 3 & 4**: Patient & Doctor Management (CRUD + Overloaded Search).
8. **Module 5**: Appointment Scheduling & Transactional Billing + Printable Receipt.
9. **Testing & Validation**: Input validation, SQL injection prevention (`PreparedStatement`), test cases.
10. **Conclusion & Future Scope**: Summary + Q&A.

---

## 2. Live Classroom Demonstration Sequence
1. Start MySQL and show `hospital_management` tables with sample data.
2. Run `main.Main` → show `LoginFrame` → test an invalid password first (error handling), then log in with `admin` / `admin123`.
3. Show `DashboardHomePanel` live counts and current date.
4. Open **Patient Management**: register a new patient, search for them, and update their complaint.
5. Open **Doctor Management**: show existing doctors and search by specialization.
6. Open **Appointments**: book an appointment for the newly registered patient.
7. Open **Billing & Receipts**: select the new appointment, enter `200` as additional charges, click **Generate & Save Bill**, and show the printable receipt.
8. Return to **Dashboard**: click **Refresh Statistics** to prove Total Patients, Total Appointments, Completed Appointments, and Revenue updated live from MySQL.

---

## 3. 20 Possible Viva Questions & Simple Answers

1. **Why did you use Java Swing instead of JavaFX or a web app?**
   Swing is built into the standard JDK, requires no extra framework setup, and cleanly demonstrates desktop event-driven OOP.
2. **What is the architecture of your project?**
   A 4-layer architecture: `View` (Swing UI), `Service` (business logic & hashing), `DAO` (JDBC SQL queries), and `Model` (OOP entities).
3. **Where is Inheritance used?**
   `Patient` and `Doctor` both extend the abstract `Person` class, inheriting `id`, `name`, `phone`, and validation methods.
4. **Where is Abstraction used?**
   `Person` is an `abstract` class with abstract methods `getRole()` and `getDetailsSummary()`, and `Displayable` is an interface with `toSummaryText()`.
5. **Where is Polymorphism used?**
   Method overriding in `Patient` and `Doctor` (`getRole()`, `getDetailsSummary()`), and method overloading in `PatientDAO.searchPatients(int)` vs `searchPatients(String)`.
6. **How is Encapsulation implemented?**
   All model fields are `private` and accessed via `public` getters/setters that validate values (e.g., 10-digit phone, age 1–130, non-negative fees).
7. **Why did you use `PreparedStatement` instead of `Statement`?**
   `PreparedStatement` pre-compiles SQL and binds parameters safely, preventing SQL injection attacks.
8. **How are passwords stored in MySQL?**
   Passwords are hashed using SHA-256 (`MessageDigest` in `AuthService`) before comparing against `users.password_hash`.
9. **What is a JDBC Transaction and where did you use it?**
   A transaction groups multiple SQL operations so all succeed or all roll back together. In `BillDAO.createBillWithAppointmentCompletion()`, inserting the bill and marking the appointment `Completed` run in one transaction (`setAutoCommit(false)`, `commit()`, `rollback()`).
10. **What happens if someone tries to bill the same appointment twice?**
    Both `BillDAO` (explicit check) and MySQL (`appointment_id UNIQUE` constraint) prevent duplicate bills.
11. **Which Java Collection did you use and why?**
    `ArrayList` (e.g., `ArrayList<Patient>`) to store dynamic lists of records returned from `ResultSet`.
12. **How do you prevent booking appointments for non-existent patients or doctors?**
    `AppointmentPanel` loads valid `Patient` and `Doctor` objects from MySQL into `JComboBox`, and `AppointmentDAO` verifies `existsById()` before inserting.
13. **What is `CardLayout` used for in `DashboardFrame`?**
    It switches between `Dashboard`, `Patients`, `Doctors`, `Appointments`, and `Billing` panels inside the same window without opening multiple frames.
14. **How does `try-with-resources` help in your DAO classes?**
    It automatically closes `Connection`, `PreparedStatement`, and `ResultSet`, preventing database connection leaks.
15. **What exceptions do you handle in the project?**
    `SQLException` (DB errors), `IllegalArgumentException` (validation/date format), `NumberFormatException` (numeric fields), and `PrinterException` (printing receipts).
16. **Why does `Person` have both default and parameterized constructors?**
    Default constructors allow creating empty objects to populate via setters, while parameterized constructors allow one-step validated object creation.
17. **What is the role of `DBConnection.java`?**
    It centralizes the JDBC URL, driver loading, and `getConnection()` method so credentials aren't duplicated across DAOs.
18. **How is the dashboard revenue calculated?**
    Using SQL `SELECT COALESCE(SUM(total_amount), 0) FROM bills` in `BillDAO.getTotalRevenue()`.
19. **What happens to `appointments` if a `patient` is deleted?**
    Because of `ON DELETE CASCADE` on the foreign key, deleting a patient cleanly removes their linked appointments and bills without orphan records.
20. **How can you print a bill from the application?**
    `BillingPanel` opens a receipt `JDialog` containing a `JTextArea` formatted by `Bill.toSummaryText()` and calls `area.print()`.

---

## 4. Common Errors & Troubleshooting

- **`ClassNotFoundException: com.mysql.cj.jdbc.Driver`**:
  Ensure `mysql-connector-j-*.jar` is inside `lib/` and you run with `-cp "out;lib/*"`.
- **`Communications link failure` / `Connection refused`**:
  Start the MySQL Windows service (`MySQL80` or XAMPP MySQL) and verify port `3306`.
- **`Access denied for user 'root'@'localhost'`**:
  Update `DB_PASSWORD` in `src/database/DBConnection.java` or pass `-Dhms.db.password=YOUR_PASSWORD`.
- **`Unknown database 'hospital_management'`**:
  Import `sql/hospital_management.sql` into MySQL first.
