-- ============================================================================
-- Hospital Management System - MySQL Database Schema & Sample Data
-- Database: hospital_management
-- ============================================================================

CREATE DATABASE IF NOT EXISTS hospital_management;
USE hospital_management;

-- Drop tables in reverse dependency order for clean re-import
DROP TABLE IF EXISTS bills;
DROP TABLE IF EXISTS appointments;
DROP TABLE IF EXISTS doctors;
DROP TABLE IF EXISTS patients;
DROP TABLE IF EXISTS users;

-- ----------------------------------------------------------------------------
-- 1. Users Table (Authentication)
-- ----------------------------------------------------------------------------
CREATE TABLE users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(64) NOT NULL
);

-- ----------------------------------------------------------------------------
-- 2. Patients Table (Scoped per user_id)
-- ----------------------------------------------------------------------------
CREATE TABLE patients (
    patient_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL DEFAULT 1,
    name VARCHAR(100) NOT NULL,
    age INT NOT NULL,
    gender VARCHAR(15) NOT NULL,
    phone VARCHAR(15) NOT NULL,
    address VARCHAR(255) NOT NULL,
    disease VARCHAR(150) NOT NULL,
    CONSTRAINT chk_patient_age CHECK (age > 0 AND age <= 130),
    CONSTRAINT fk_patient_user
        FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON DELETE CASCADE ON UPDATE CASCADE
);

-- ----------------------------------------------------------------------------
-- 3. Doctors Table (Scoped per user_id)
-- ----------------------------------------------------------------------------
CREATE TABLE doctors (
    doctor_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL DEFAULT 1,
    name VARCHAR(100) NOT NULL,
    specialization VARCHAR(100) NOT NULL,
    phone VARCHAR(15) NOT NULL,
    consultation_fee DECIMAL(10, 2) NOT NULL,
    CONSTRAINT chk_doctor_fee CHECK (consultation_fee >= 0),
    CONSTRAINT fk_doctor_user
        FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON DELETE CASCADE ON UPDATE CASCADE
);

-- ----------------------------------------------------------------------------
-- 4. Appointments Table (Scoped per user_id)
-- ----------------------------------------------------------------------------
CREATE TABLE appointments (
    appointment_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL DEFAULT 1,
    patient_id INT NOT NULL,
    doctor_id INT NOT NULL,
    appointment_date DATE NOT NULL,
    appointment_time VARCHAR(20) NOT NULL,
    status ENUM('Scheduled', 'Completed', 'Cancelled') NOT NULL DEFAULT 'Scheduled',
    CONSTRAINT fk_appointment_user
        FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_appointment_patient
        FOREIGN KEY (patient_id) REFERENCES patients(patient_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_appointment_doctor
        FOREIGN KEY (doctor_id) REFERENCES doctors(doctor_id)
        ON DELETE CASCADE ON UPDATE CASCADE
);

-- ----------------------------------------------------------------------------
-- 5. Bills Table (Scoped per user_id)
-- ----------------------------------------------------------------------------
CREATE TABLE bills (
    bill_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL DEFAULT 1,
    patient_id INT NOT NULL,
    appointment_id INT NOT NULL UNIQUE,
    consultation_fee DECIMAL(10, 2) NOT NULL,
    additional_charges DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    total_amount DECIMAL(10, 2) NOT NULL,
    bill_date DATE NOT NULL,
    CONSTRAINT fk_bill_user
        FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_bill_patient
        FOREIGN KEY (patient_id) REFERENCES patients(patient_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_bill_appointment
        FOREIGN KEY (appointment_id) REFERENCES appointments(appointment_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT chk_bill_amounts CHECK (
        consultation_fee >= 0 AND additional_charges >= 0 AND total_amount >= 0
    )
);

-- ============================================================================
-- Sample Data for Default Admin Account (user_id = 1)
-- ============================================================================

INSERT INTO users (username, password_hash) VALUES
('admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9'),
('staff', '10176e7b7b24d317acfcf8d2064cfd2f24e154f7b5a96603077d5ef813d6a6b6');

INSERT INTO patients (user_id, name, age, gender, phone, address, disease) VALUES
(1, 'Aarav Sharma', 28, 'Male', '9876543210', '12 MG Road, Bengaluru', 'Seasonal Fever & Cough'),
(1, 'Priya Nair', 34, 'Female', '9845012345', '45 Indiranagar, Bengaluru', 'Migraine'),
(1, 'Rohan Verma', 45, 'Male', '9900112233', '78 Jayanagar, Bengaluru', 'Hypertension Checkup'),
(1, 'Sneha Reddy', 22, 'Female', '9741234567', '23 Koramangala, Bengaluru', 'Skin Allergy'),
(1, 'Karthik Rao', 60, 'Male', '9611223344', '9 Malleshwaram, Bengaluru', 'Knee Joint Pain');

INSERT INTO doctors (user_id, name, specialization, phone, consultation_fee) VALUES
(1, 'Dr. Ananya Kulkarni', 'General Physician', '9880112201', 500.00),
(1, 'Dr. Vikram Mehta', 'Cardiologist', '9880112202', 900.00),
(1, 'Dr. Meera Iyer', 'Dermatologist', '9880112203', 650.00),
(1, 'Dr. Arjun Deshmukh', 'Orthopedic', '9880112204', 800.00);

INSERT INTO appointments (user_id, patient_id, doctor_id, appointment_date, appointment_time, status) VALUES
(1, 1, 1, '2026-12-18', '10:00 AM', 'Completed'),
(1, 2, 1, '2026-12-18', '11:30 AM', 'Completed'),
(1, 3, 2, '2026-12-19', '09:30 AM', 'Scheduled'),
(1, 4, 3, '2026-12-19', '02:00 PM', 'Scheduled'),
(1, 5, 4, '2026-12-20', '04:00 PM', 'Cancelled');

INSERT INTO bills (user_id, patient_id, appointment_id, consultation_fee, additional_charges, total_amount, bill_date) VALUES
(1, 1, 1, 500.00, 250.00, 750.00, '2026-12-18'),
(1, 2, 2, 500.00, 150.00, 650.00, '2026-12-18');
