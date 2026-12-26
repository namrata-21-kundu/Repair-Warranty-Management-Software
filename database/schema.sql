
CREATE DATABASE IF NOT EXISTS repair_warranty_db;

USE repair_warranty_db;

-- 1. CUSTOMERS
CREATE TABLE IF NOT EXISTS customers (
    customer_id INT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    phone VARCHAR(15) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    address VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. EMPLOYEES
CREATE TABLE IF NOT EXISTS employees (
    employee_id INT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'TECHNICIAN', 'EMPLOYEE')
         NOT NULL DEFAULT 'EMPLOYEE',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

ALTER TABLE employees
    ADD COLUMN IF NOT EXISTS is_active BOOLEAN NOT NULL DEFAULT TRUE;

-- 3. DEVICES
CREATE TABLE IF NOT EXISTS devices (
    device_id INT PRIMARY KEY AUTO_INCREMENT,
    customer_id INT NOT NULL,
    device_type VARCHAR(50) NOT NULL,
    brand VARCHAR(60) NOT NULL,
    model VARCHAR(100) NOT NULL,
    serial_number VARCHAR(100) UNIQUE,
    purchase_date DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (customer_id)
        REFERENCES customers(customer_id)
);

-- 4. WARRANTIES
CREATE TABLE IF NOT EXISTS warranties (
    warranty_id INT PRIMARY KEY AUTO_INCREMENT,
    device_id INT NOT NULL UNIQUE,
    warranty_start DATE NOT NULL,
    warranty_end DATE NOT NULL,
    coverage_details VARCHAR(500),
    warranty_provider VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (device_id)
        REFERENCES devices(device_id),

    CONSTRAINT chk_warranty_dates
        CHECK (warranty_end >= warranty_start)
);

-- 5. REPAIR REQUESTS
CREATE TABLE IF NOT EXISTS repair_requests (
    repair_id INT PRIMARY KEY AUTO_INCREMENT,
    repair_code VARCHAR(30) NOT NULL UNIQUE,
    customer_id INT NOT NULL,
    device_id INT NOT NULL,
    issue_description TEXT NOT NULL,
    status ENUM(
        'REQUESTED',
        'UNDER_INSPECTION',
        'DIAGNOSED',
        'AWAITING_APPROVAL',
        'APPROVED',
        'REJECTED',
        'UNDER_REPAIR',
        'COMPLETED',
        'READY_FOR_PICKUP',
        'CLOSED',
        'CANCELLED'
    ) NOT NULL DEFAULT 'REQUESTED',
    estimated_cost DECIMAL(10,2) DEFAULT 0.00,
    final_cost DECIMAL(10,2) DEFAULT 0.00,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (customer_id)
        REFERENCES customers(customer_id),

    FOREIGN KEY (device_id)
        REFERENCES devices(device_id),

    CONSTRAINT chk_repair_costs
        CHECK (estimated_cost >= 0 AND final_cost >= 0)
);

-- 6. DIAGNOSES
CREATE TABLE IF NOT EXISTS diagnoses (
    diagnosis_id INT PRIMARY KEY AUTO_INCREMENT,
    repair_id INT NOT NULL,
    employee_id INT NOT NULL,
    problem_found TEXT NOT NULL,
    recommended_solution TEXT,
    parts_required TEXT,
    estimated_cost DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    diagnosed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (repair_id)
        REFERENCES repair_requests(repair_id),

    FOREIGN KEY (employee_id)
        REFERENCES employees(employee_id),

    CONSTRAINT chk_diagnosis_cost
        CHECK (estimated_cost >= 0)
);

-- 7. REPAIR STATUS HISTORY
CREATE TABLE IF NOT EXISTS repair_updates (
    update_id INT PRIMARY KEY AUTO_INCREMENT,
    repair_id INT NOT NULL,
    employee_id INT,
    previous_status VARCHAR(30),
    new_status VARCHAR(30) NOT NULL,
    remarks VARCHAR(500),
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (repair_id)
        REFERENCES repair_requests(repair_id),

    FOREIGN KEY (employee_id)
        REFERENCES employees(employee_id)
);

-- 8. PAYMENTS
CREATE TABLE IF NOT EXISTS payments (
    payment_id INT PRIMARY KEY AUTO_INCREMENT,
    repair_id INT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    payment_method ENUM(
        'CASH',
        'UPI',
        'CARD',
        'BANK_TRANSFER'
    ) NOT NULL,
    payment_reference VARCHAR(100),
    payment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (repair_id)
        REFERENCES repair_requests(repair_id),

    CONSTRAINT chk_payment_amount
        CHECK (amount > 0)
);
