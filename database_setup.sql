-- Final SQL Setup Script for Electricity Billing System
-- Database Setup
CREATE DATABASE IF NOT EXISTS ebs;
USE ebs;

-- 1. Login Table
CREATE TABLE IF NOT EXISTS login (
    username VARCHAR(100),
    password VARCHAR(100)
);

-- 2. Customer Table (emp)
CREATE TABLE IF NOT EXISTS emp (
    name VARCHAR(100), 
    meter_number VARCHAR(100), 
    address VARCHAR(200), 
    state VARCHAR(100), 
    city VARCHAR(100), 
    email VARCHAR(100), 
    phone VARCHAR(100)
);

-- 3. Tax Table
CREATE TABLE IF NOT EXISTS tax (
    meter_location VARCHAR(50), 
    meter_type VARCHAR(50), 
    phase_code VARCHAR(50), 
    bill_type VARCHAR(50), 
    days VARCHAR(20), 
    meter_rent VARCHAR(20), 
    mcb_rent VARCHAR(20), 
    service_rent VARCHAR(20), 
    gst VARCHAR(20)
);

-- 4. Bills Table (Detailed History)
CREATE TABLE IF NOT EXISTS bills (
    bill_id INT PRIMARY KEY AUTO_INCREMENT,
    meter_number VARCHAR(20),
    consumer_name VARCHAR(100),
    month VARCHAR(20),
    year INT,
    units INT,
    amount DOUBLE,
    status VARCHAR(20) DEFAULT 'Not Paid',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (meter_number, month, year)
) ENGINE=InnoDB;

-- 5. Paid Bills Table (Payment History)
CREATE TABLE IF NOT EXISTS paid_bills (
    payment_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(100),
    meter_number VARCHAR(20),
    month VARCHAR(20),
    year INT,
    amount DOUBLE,
    upi_id VARCHAR(100),
    payment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- Default Data Seeding
-- Insert Default Admin
INSERT INTO login (username, password) VALUES ('admin', 'admin');

-- Insert Dummy Customers for demo (1001-1012)
INSERT INTO emp (name, meter_number, address, state, city, email, phone) VALUES 
('Customer 1001', '1001', 'Address 1', 'State 1', 'City 1', 'c1@test.com', '1234567890'),
('Customer 1012', '1012', 'Address 12', 'State 12', 'City 12', 'c12@test.com', '1234567801');

-- Insert Base Tax Configurations
INSERT INTO tax VALUES ('Outside', 'Indoor', '011', 'Normal', '30', '250', '200', '150', '100');
