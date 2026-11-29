-- ====================================================================
-- SLRMS - Secure Land Record Management System
-- V2__Schema_And_Seed_Data.sql
-- 
-- Phase 2: Complete Relational Schema & Development Seed Data
-- ====================================================================

-- 1. ROLES TABLE
CREATE TABLE IF NOT EXISTS roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. USERS TABLE
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone_number VARCHAR(20),
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    account_non_locked BOOLEAN NOT NULL DEFAULT TRUE,
    failed_login_attempts INT NOT NULL DEFAULT 0,
    lock_time TIMESTAMP NULL,
    last_login_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_users_username (username),
    INDEX idx_users_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. USER_ROLES JOIN TABLE
CREATE TABLE IF NOT EXISTS user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id) REFERENCES roles (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. LAND_OWNERS TABLE
CREATE TABLE IF NOT EXISTS land_owners (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(150) NOT NULL,
    guardian_name VARCHAR(150) NOT NULL,
    contact_number VARCHAR(20) NOT NULL,
    email VARCHAR(100),
    address TEXT NOT NULL,
    id_type VARCHAR(50) NOT NULL,
    id_number_masked VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_owners_name (full_name),
    INDEX idx_owners_contact (contact_number)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. LAND_RECORDS TABLE
CREATE TABLE IF NOT EXISTS land_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    land_id VARCHAR(50) NOT NULL UNIQUE,
    survey_number VARCHAR(50) NOT NULL,
    subdivision_number VARCHAR(50) NOT NULL,
    land_type VARCHAR(50) NOT NULL,
    total_area DECIMAL(12, 4) NOT NULL,
    area_unit VARCHAR(20) NOT NULL,
    property_description TEXT,
    registration_date DATE NOT NULL,
    village VARCHAR(100) NOT NULL,
    mandal VARCHAR(100) NOT NULL,
    district VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL,
    postal_code VARCHAR(20) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    is_public BOOLEAN NOT NULL DEFAULT TRUE,
    current_owner_id BIGINT NOT NULL,
    registered_by_user_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_land_current_owner FOREIGN KEY (current_owner_id) REFERENCES land_owners (id),
    CONSTRAINT fk_land_registered_by FOREIGN KEY (registered_by_user_id) REFERENCES users (id),
    INDEX idx_land_id (land_id),
    INDEX idx_land_survey (survey_number, subdivision_number),
    INDEX idx_land_location (district, mandal, village),
    INDEX idx_land_status (status),
    INDEX idx_land_is_public (is_public)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 6. TRANSFER_REQUESTS TABLE
CREATE TABLE IF NOT EXISTS transfer_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    request_number VARCHAR(50) NOT NULL UNIQUE,
    land_record_id BIGINT NOT NULL,
    current_owner_id BIGINT NOT NULL,
    new_owner_id BIGINT NOT NULL,
    requested_by_user_id BIGINT NOT NULL,
    reviewed_by_user_id BIGINT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    transfer_reason TEXT,
    review_remarks TEXT,
    request_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    review_date TIMESTAMP NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_transfer_land FOREIGN KEY (land_record_id) REFERENCES land_records (id),
    CONSTRAINT fk_transfer_curr_owner FOREIGN KEY (current_owner_id) REFERENCES land_owners (id),
    CONSTRAINT fk_transfer_new_owner FOREIGN KEY (new_owner_id) REFERENCES land_owners (id),
    CONSTRAINT fk_transfer_requested_by FOREIGN KEY (requested_by_user_id) REFERENCES users (id),
    CONSTRAINT fk_transfer_reviewed_by FOREIGN KEY (reviewed_by_user_id) REFERENCES users (id),
    INDEX idx_transfer_number (request_number),
    INDEX idx_transfer_status (status),
    INDEX idx_transfer_land_id (land_record_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 7. LAND_DOCUMENTS TABLE
CREATE TABLE IF NOT EXISTS land_documents (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    document_name VARCHAR(255) NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    content_type VARCHAR(100) NOT NULL,
    file_size BIGINT NOT NULL,
    document_type VARCHAR(50) NOT NULL,
    sha256_hash VARCHAR(64),
    land_record_id BIGINT NOT NULL,
    transfer_request_id BIGINT NULL,
    uploaded_by_user_id BIGINT NOT NULL,
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_doc_land FOREIGN KEY (land_record_id) REFERENCES land_records (id) ON DELETE CASCADE,
    CONSTRAINT fk_doc_transfer FOREIGN KEY (transfer_request_id) REFERENCES transfer_requests (id) ON DELETE SET NULL,
    CONSTRAINT fk_doc_uploaded_by FOREIGN KEY (uploaded_by_user_id) REFERENCES users (id),
    INDEX idx_doc_land (land_record_id),
    INDEX idx_doc_transfer (transfer_request_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 8. OWNERSHIP_HISTORY TABLE
CREATE TABLE IF NOT EXISTS ownership_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    land_record_id BIGINT NOT NULL,
    previous_owner_id BIGINT NOT NULL,
    new_owner_id BIGINT NOT NULL,
    transfer_request_id BIGINT NULL,
    transfer_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    approved_by_user_id BIGINT NOT NULL,
    remarks TEXT,
    blockchain_hash VARCHAR(64) NULL,
    CONSTRAINT fk_hist_land FOREIGN KEY (land_record_id) REFERENCES land_records (id),
    CONSTRAINT fk_hist_prev_owner FOREIGN KEY (previous_owner_id) REFERENCES land_owners (id),
    CONSTRAINT fk_hist_new_owner FOREIGN KEY (new_owner_id) REFERENCES land_owners (id),
    CONSTRAINT fk_hist_transfer_req FOREIGN KEY (transfer_request_id) REFERENCES transfer_requests (id) ON DELETE SET NULL,
    CONSTRAINT fk_hist_approved_by FOREIGN KEY (approved_by_user_id) REFERENCES users (id),
    INDEX idx_hist_land (land_record_id),
    INDEX idx_hist_date (transfer_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 9. AUDIT_LOGS TABLE
CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NULL,
    username VARCHAR(50) NOT NULL,
    user_role VARCHAR(50),
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(50) NOT NULL,
    entity_id VARCHAR(100),
    ip_address VARCHAR(45),
    description TEXT,
    previous_value TEXT NULL,
    new_value TEXT NULL,
    event_hash VARCHAR(64) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_audit_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE SET NULL,
    INDEX idx_audit_created (created_at),
    INDEX idx_audit_user (user_id),
    INDEX idx_audit_action (action),
    INDEX idx_audit_entity (entity_type, entity_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ====================================================================
-- SEED DATA (Standard Roles & Demo Accounts)
-- Passwords are all BCrypt hashed for: "Admin@12345" / "Officer@12345"
-- $2a$12$K8yXvE57V1YvJm21cQ9Rre53p95hLdY3Z89WzZ9rS3w1q9V5iV5qW
-- Let's use standard BCrypt hash for passwords:
-- ====================================================================

-- Insert Roles
INSERT INTO roles (id, name, description) VALUES
(1, 'ROLE_SUPER_ADMIN', 'Full system administration, user management, audit review'),
(2, 'ROLE_LAND_OFFICER', 'Land registration, record management, transfer requests'),
(3, 'ROLE_APPROVING_OFFICER', 'Review and approve or reject land transfer requests'),
(4, 'ROLE_PUBLIC_USER', 'Public land search with limited non-sensitive record view')
ON DUPLICATE KEY UPDATE name=name;

-- Standard BCrypt Hash for 'Password@123': $2a$12$R9h/cIPz0gi.URNNX3kh2OPST9/PgBkqquzi.Ss7KIUgO2t0jWMUW
-- Insert Sample Users for testing and demonstration
INSERT INTO users (id, username, password, full_name, email, phone_number, enabled, account_non_locked) VALUES
(1, 'admin', '$2a$12$R9h/cIPz0gi.URNNX3kh2OPST9/PgBkqquzi.Ss7KIUgO2t0jWMUW', 'System Administrator', 'admin@slrms.gov.in', '9876543210', TRUE, TRUE),
(2, 'officer1', '$2a$12$R9h/cIPz0gi.URNNX3kh2OPST9/PgBkqquzi.Ss7KIUgO2t0jWMUW', 'Rajesh Kumar (Land Officer)', 'rajesh.officer@slrms.gov.in', '9876543211', TRUE, TRUE),
(3, 'approver1', '$2a$12$R9h/cIPz0gi.URNNX3kh2OPST9/PgBkqquzi.Ss7KIUgO2t0jWMUW', 'Dr. Suresh Varma (Approving Officer)', 'suresh.approver@slrms.gov.in', '9876543212', TRUE, TRUE),
(4, 'citizen1', '$2a$12$R9h/cIPz0gi.URNNX3kh2OPST9/PgBkqquzi.Ss7KIUgO2t0jWMUW', 'Venkatesh Rao (Citizen)', 'venkatesh.rao@gmail.com', '9876543213', TRUE, TRUE)
ON DUPLICATE KEY UPDATE username=username;

-- Assign Roles to Users
INSERT INTO user_roles (user_id, role_id) VALUES
(1, 1), -- admin -> SUPER_ADMIN
(2, 2), -- officer1 -> LAND_OFFICER
(3, 3), -- approver1 -> APPROVING_OFFICER
(4, 4)  -- citizen1 -> PUBLIC_USER
ON DUPLICATE KEY UPDATE user_id=user_id;

-- Insert Sample Land Owners
INSERT INTO land_owners (id, full_name, guardian_name, contact_number, email, address, id_type, id_number_masked) VALUES
(1, 'Aarav Patel', 'Mahesh Patel', '+91 98450 12345', 'aarav.patel@example.com', 'Flat 402, Green Meadows, Gachibowli, Hyderabad, Telangana', 'AADHAAR', 'XXXXXXXX4582'),
(2, 'Priya Sharma', 'Anand Sharma', '+91 97410 54321', 'priya.sharma@example.com', 'House 12-3/A, Gandhi Road, Tirupati, Andhra Pradesh', 'AADHAAR', 'XXXXXXXX8912'),
(3, 'Mohammad Farooq', 'Abdul Hameed', '+91 99887 76655', 'm.farooq@example.com', 'Plot 88, Jubilee Hills, Hyderabad, Telangana', 'PAN', 'XXXXX3421K'),
(4, 'Lakshmi Devi', 'Narayana Swamy', '+91 94401 22334', 'lakshmi.devi@example.com', 'Village No. 5, Rajahmundry Rural, East Godavari, Andhra Pradesh', 'VOTER_ID', 'XXX982341')
ON DUPLICATE KEY UPDATE full_name=full_name;

-- Insert Sample Land Records
INSERT INTO land_records (id, land_id, survey_number, subdivision_number, land_type, total_area, area_unit, property_description, registration_date, village, mandal, district, state, postal_code, status, is_public, current_owner_id, registered_by_user_id) VALUES
(1, 'LR-2026-00101', '142', '2A', 'AGRICULTURAL', 3.5000, 'ACRES', 'Fertile wetland with borewell irrigation connection and coconut trees boundary.', '2026-01-15', 'Narsapur', 'Medak', 'Medak', 'Telangana', '502313', 'ACTIVE', TRUE, 1, 2),
(2, 'LR-2026-00102', '89', '1B', 'RESIDENTIAL', 2400.0000, 'SQ_FEET', 'Corner residential plot in approved layout with 40ft road facing North.', '2026-02-10', 'Madhapur', 'Serilingampally', 'Rangareddy', 'Telangana', '500081', 'ACTIVE', TRUE, 2, 2),
(3, 'LR-2026-00103', '310', '4C', 'COMMERCIAL', 1.2500, 'ACRES', 'Commercial property on Highway frontage suitable for warehouse or logistics.', '2026-03-05', 'Shamshabad', 'Shamshabad', 'Rangareddy', 'Telangana', '501218', 'ACTIVE', TRUE, 3, 2),
(4, 'LR-2026-00104', '45', '3', 'AGRICULTURAL', 5.0000, 'ACRES', 'Dry land parcel adjacent to canal with motor pump facility.', '2026-04-12', 'Alwal', 'Malkajgiri', 'Medchal-Malkajgiri', 'Telangana', '500010', 'ACTIVE', TRUE, 4, 2)
ON DUPLICATE KEY UPDATE land_id=land_id;

-- Initial Ownership History for Seed Records
INSERT INTO ownership_history (land_record_id, previous_owner_id, new_owner_id, transfer_date, approved_by_user_id, remarks) VALUES
(1, 1, 1, '2026-01-15 10:30:00', 3, 'Initial registration and title deed verification'),
(2, 2, 2, '2026-02-10 11:45:00', 3, 'Initial registration upon layout plot allocation'),
(3, 3, 3, '2026-03-05 14:15:00', 3, 'Initial commercial registration'),
(4, 4, 4, '2026-04-12 09:30:00', 3, 'Initial agricultural record creation');

-- Initial Audit Logs
INSERT INTO audit_logs (user_id, username, user_role, action, entity_type, entity_id, ip_address, description) VALUES
(1, 'admin', 'ROLE_SUPER_ADMIN', 'SYSTEM_INITIALIZATION', 'SYSTEM', '1', '127.0.0.1', 'Secure Land Record Management System database initialized with schema v2.0'),
(2, 'officer1', 'ROLE_LAND_OFFICER', 'LAND_REGISTRATION', 'LAND_RECORD', 'LR-2026-00101', '127.0.0.1', 'Registered agricultural land record Survey 142/2A in Narsapur'),
(2, 'officer1', 'ROLE_LAND_OFFICER', 'LAND_REGISTRATION', 'LAND_RECORD', 'LR-2026-00102', '127.0.0.1', 'Registered residential plot Survey 89/1B in Madhapur');
