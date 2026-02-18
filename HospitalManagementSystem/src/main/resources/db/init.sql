-- Hospital Management System Database Initialization Script
-- This script creates the database and initial tables

-- Create database if it doesn't exist
CREATE DATABASE IF NOT EXISTS hospital;
USE hospital;

-- Create users table
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    full_name VARCHAR(255) NOT NULL,
    phone VARCHAR(20),
    role ENUM('PATIENT', 'DOCTOR', 'RECEPTIONIST', 'ADMIN') NOT NULL,
    specialization VARCHAR(255),
    age INT,
    gender VARCHAR(10),
    blood_group VARCHAR(3),
    enabled BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Create appointment table
CREATE TABLE IF NOT EXISTS appointment (
    appointment_id INT AUTO_INCREMENT PRIMARY KEY,
    patient_name VARCHAR(255) NOT NULL,
    doctor_name VARCHAR(255) NOT NULL,
    appointment_date VARCHAR(50) NOT NULL,
    prescription VARCHAR(255) DEFAULT 'Not prescribed',
    confirmed VARCHAR(50) DEFAULT 'Not yet confirmed',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create prescription table
CREATE TABLE IF NOT EXISTS prescription (
    prescriptionID INT AUTO_INCREMENT PRIMARY KEY,
    patient_name VARCHAR(255) NOT NULL,
    appointmentID INT,
    description TEXT,
    doctor_name VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (appointmentID) REFERENCES appointment(appointment_id) ON DELETE SET NULL
);

-- Create invoice table
CREATE TABLE IF NOT EXISTS invoice (
    invoiceID INT AUTO_INCREMENT PRIMARY KEY,
    patient_name VARCHAR(255) NOT NULL,
    appointmentID INT,
    invoice_amount DECIMAL(10,2) NOT NULL,
    invoice_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status ENUM('PENDING', 'PAID', 'CANCELLED') DEFAULT 'PENDING',
    FOREIGN KEY (appointmentID) REFERENCES appointment(appointment_id) ON DELETE SET NULL
);

-- Create events table for calendar functionality
CREATE TABLE IF NOT EXISTS events (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP NOT NULL,
    description TEXT,
    created_by VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Insert sample users for testing
INSERT INTO users (username, password, email, full_name, role, specialization, age, gender, blood_group) VALUES
-- Sample Doctor (password: test123)
('dr.smith', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'dr.smith@hospital.com', 'Dr. John Smith', 'DOCTOR', 'Cardiology', 45, 'Male', 'A+'),

-- Sample Receptionist (password: test123)
('reception.mary', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'mary@hospital.com', 'Mary Johnson', 'RECEPTIONIST', NULL, 32, 'Female', 'O+'),

-- Sample Admin (password: admin123)
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'admin@hospital.com', 'System Administrator', 'ADMIN', NULL, 35, 'Male', 'B+')

ON DUPLICATE KEY UPDATE
    updated_at = CURRENT_TIMESTAMP;

-- Insert sample appointments
INSERT INTO appointment (patient_name, doctor_name, appointment_date, confirmed) VALUES
('John Doe', 'Dr. John Smith', '2025-01-15', 'confirmed'),
('Jane Smith', 'Dr. John Smith', '2025-01-16', 'Not yet confirmed'),
('Mike Johnson', 'Dr. John Smith', '2025-01-17', 'confirmed')

ON DUPLICATE KEY UPDATE
    updated_at = CURRENT_TIMESTAMP;

-- Create indexes for better performance
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_role ON users(role);
CREATE INDEX idx_appointment_doctor ON appointment(doctor_name);
CREATE INDEX idx_appointment_patient ON appointment(patient_name);
CREATE INDEX idx_appointment_date ON appointment(appointment_date);
CREATE INDEX idx_prescription_patient ON prescription(patient_name);
CREATE INDEX idx_prescription_doctor ON prescription(doctor_name);

-- Create views for common queries
CREATE OR REPLACE VIEW active_appointments AS
SELECT 
    a.appointment_id,
    a.patient_name,
    a.doctor_name,
    a.appointment_date,
    a.confirmed,
    a.prescription,
    u.email as patient_email,
    u.phone as patient_phone
FROM appointment a
LEFT JOIN users u ON a.patient_name = u.username
WHERE a.confirmed = 'confirmed';

CREATE OR REPLACE VIEW doctor_schedule AS
SELECT 
    a.appointment_id,
    a.patient_name,
    a.appointment_date,
    a.confirmed,
    u.full_name as patient_full_name,
    u.phone as patient_phone
FROM appointment a
LEFT JOIN users u ON a.patient_name = u.username
WHERE a.doctor_name = ? AND a.appointment_date >= CURDATE()
ORDER BY a.appointment_date;

-- Grant permissions (adjust as needed for your MySQL setup)
-- GRANT ALL PRIVILEGES ON hospital.* TO 'your_username'@'localhost';
-- FLUSH PRIVILEGES;

-- Show created tables
SHOW TABLES;

-- Show sample data
SELECT 'Users' as table_name, COUNT(*) as count FROM users
UNION ALL
SELECT 'Appointments', COUNT(*) FROM appointment
UNION ALL
SELECT 'Prescriptions', COUNT(*) FROM prescription
UNION ALL
SELECT 'Invoices', COUNT(*) FROM invoice;
