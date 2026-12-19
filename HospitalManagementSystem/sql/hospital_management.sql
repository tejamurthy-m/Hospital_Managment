-- ============================================================================
-- Hospital Management System - MySQL Database Schema & Sample Data
-- Database: hospital_management
-- Compatible with MySQL 5.7+ and MySQL 8.0+
-- ============================================================================

CREATE DATABASE IF NOT EXISTS hospital_management
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE hospital_management;

-- Drop tables in reverse dependency order for clean re-import
DROP TABLE IF EXISTS bills;
DROP TABLE IF EXISTS appointments;
DROP TABLE IF EXISTS doctors;
DROP TABLE IF EXISTS patients;
DROP TABLE IF EXISTS users;

-- ============================================================================
-- 1. USERS TABLE (Authentication)
-- Passwords are stored as SHA-256 hex hashes (64 characters).
-- ============================================================================
CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(64) NOT NULL
) ENGINE=InnoDB;

-- ============================================================================
-- 2. PATIENTS TABLE
-- ============================================================================
CREATE TABLE patients (
    patient_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    age INT NOT NULL,
    gender VARCHAR(15) NOT NULL,
    phone VARCHAR(15) NOT NULL,
    address VARCHAR(255) NOT NULL,
    disease VARCHAR(150) NOT NULL
) ENGINE=InnoDB;

-- ============================================================================
-- 3. DOCTORS TABLE
-- ============================================================================
CREATE TABLE doctors (
    doctor_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    specialization VARCHAR(100) NOT NULL,
    phone VARCHAR(15) NOT NULL,
    consultation_fee DECIMAL(10, 2) NOT NULL
) ENGINE=InnoDB;

-- ============================================================================
-- 4. APPOINTMENTS TABLE
-- Links patients and doctors with date, time, and status.
-- ============================================================================
CREATE TABLE appointments (
    appointment_id INT AUTO_INCREMENT PRIMARY KEY,
    patient_id INT NOT NULL,
    doctor_id INT NOT NULL,
    appointment_date DATE NOT NULL,
    appointment_time TIME NOT NULL,
    status ENUM('Scheduled', 'Completed', 'Cancelled') NOT NULL DEFAULT 'Scheduled',
    CONSTRAINT fk_appointment_patient
        FOREIGN KEY (patient_id) REFERENCES patients(patient_id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_appointment_doctor
        FOREIGN KEY (doctor_id) REFERENCES doctors(doctor_id)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

-- ============================================================================
-- 5. BILLS TABLE
-- Stores billing details linked to a patient and an appointment.
-- ============================================================================
CREATE TABLE bills (
    bill_id INT AUTO_INCREMENT PRIMARY KEY,
    patient_id INT NOT NULL,
    appointment_id INT NOT NULL,
    consultation_fee DECIMAL(10, 2) NOT NULL,
    additional_charges DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    total_amount DECIMAL(10, 2) NOT NULL,
    bill_date DATE NOT NULL,
    CONSTRAINT fk_bill_patient
        FOREIGN KEY (patient_id) REFERENCES patients(patient_id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_bill_appointment
        FOREIGN KEY (appointment_id) REFERENCES appointments(appointment_id)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

-- ============================================================================
-- SAMPLE DATA FOR DEMONSTRATION
-- ============================================================================

-- Default users:
--   admin / admin123
--   staff / staff123
INSERT INTO users (username, password_hash) VALUES
('admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9'),
('staff', '10176e7b7b24d317acfcf8d2064cfd2f24e154f7b5a96603077d5ef813d6a6b6');

INSERT INTO patients (name, age, gender, phone, address, disease) VALUES
('Aarav Sharma', 29, 'Male', '9876543210', 'MG Road, Bengaluru', 'Seasonal Fever'),
('Priya Nair', 34, 'Female', '9845012345', 'Indiranagar, Bengaluru', 'Migraine'),
('Rohan Verma', 45, 'Male', '9900112233', 'Jayanagar, Bengaluru', 'Hypertension'),
('Sneha Kulkarni', 22, 'Female', '9741258963', 'Koramangala, Bengaluru', 'Allergic Rhinitis'),
('Vikram Rao', 56, 'Male', '9632587410', 'Malleshwaram, Bengaluru', 'Knee Joint Pain');

INSERT INTO doctors (name, specialization, phone, consultation_fee) VALUES
('Dr. Ananya Mehta', 'General Medicine', '9880011223', 500.00),
('Dr. Karthik Reddy', 'Cardiology', '9880044556', 900.00),
('Dr. Divya Iyer', 'Neurology', '9880077889', 850.00),
('Dr. Arjun Menon', 'Orthopedics', '9880099001', 750.00);

INSERT INTO appointments (patient_id, doctor_id, appointment_date, appointment_time, status) VALUES
(1, 1, '2026-12-18', '10:00:00', 'Completed'),
(2, 3, '2026-12-18', '11:30:00', 'Completed'),
(3, 2, '2026-12-20', '09:30:00', 'Scheduled'),
(4, 1, '2026-12-20', '14:00:00', 'Scheduled'),
(5, 4, '2026-12-17', '16:00:00', 'Cancelled');

INSERT INTO bills (patient_id, appointment_id, consultation_fee, additional_charges, total_amount, bill_date) VALUES
(1, 1, 500.00, 250.00, 750.00, '2026-12-18'),
(2, 2, 850.00, 400.00, 1250.00, '2026-12-18');
