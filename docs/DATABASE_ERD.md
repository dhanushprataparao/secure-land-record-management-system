# Database Schema & Entity Relationship Diagram (ERD)
## Secure Land Record Management System (SLRMS)

---

## 1. Entity-Relationship Diagram (ERD)

```mermaid
erDiagram
    ROLES ||--o{ USER_ROLES : "assigned to"
    USERS ||--o{ USER_ROLES : "has"
    USERS ||--o{ LAND_RECORDS : "registers"
    USERS ||--o{ LAND_DOCUMENTS : "uploads"
    USERS ||--o{ TRANSFER_REQUESTS : "submits"
    USERS ||--o{ TRANSFER_REQUESTS : "reviews"
    USERS ||--o{ OWNERSHIP_HISTORIES : "approves"
    USERS ||--o{ AUDIT_LOGS : "triggers"
    
    LAND_OWNERS ||--o{ LAND_RECORDS : "owns"
    LAND_OWNERS ||--o{ TRANSFER_REQUESTS : "current title"
    LAND_OWNERS ||--o{ TRANSFER_REQUESTS : "proposed title"
    LAND_OWNERS ||--o{ OWNERSHIP_HISTORIES : "previous owner"
    LAND_OWNERS ||--o{ OWNERSHIP_HISTORIES : "new owner"

    LAND_RECORDS ||--o{ LAND_DOCUMENTS : "supported by"
    LAND_RECORDS ||--o{ TRANSFER_REQUESTS : "subject of"
    LAND_RECORDS ||--o{ OWNERSHIP_HISTORIES : "history of"
    
    TRANSFER_REQUESTS ||--o{ LAND_DOCUMENTS : "attached to"
```

---

## 2. Table Specifications

### 2.1 Table: `roles`
Stores system permission roles.
| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Unique Role ID |
| `name` | VARCHAR(50) | NOT NULL, UNIQUE | Role Name (e.g. `ROLE_SUPER_ADMIN`) |
| `description` | VARCHAR(255) | NULL | Descriptive summary of permissions |
| `created_at` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Creation timestamp |

---

### 2.2 Table: `users`
Stores authenticated personnel accounts.
| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Unique User ID |
| `username` | VARCHAR(50) | NOT NULL, UNIQUE | Alphanumeric account username |
| `password` | VARCHAR(255) | NOT NULL | BCrypt hashed password (work factor 12) |
| `full_name` | VARCHAR(100) | NOT NULL | User's legal full name |
| `email` | VARCHAR(100) | NOT NULL, UNIQUE | Official email address |
| `phone_number` | VARCHAR(20) | NULL | 10-digit mobile number |
| `enabled` | BOOLEAN | NOT NULL, DEFAULT TRUE | Account active / inactive flag |
| `account_non_locked` | BOOLEAN | NOT NULL, DEFAULT TRUE | Lock state flag |
| `failed_login_attempts` | INT | NOT NULL, DEFAULT 0 | Failed login attempt counter |
| `lock_time` | DATETIME | NULL | Timestamp of account lock |
| `last_login_at` | DATETIME | NULL | Timestamp of most recent login |
| `created_at` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Creation timestamp |
| `updated_at` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP ON UPDATE | Last modification timestamp |

---

### 2.3 Table: `user_roles`
Junction table mapping users to roles.
| Column | Type | Constraints | Description |
|---|---|---|---|
| `user_id` | BIGINT | NOT NULL, FK $\to$ `users.id` | Reference to User |
| `role_id` | BIGINT | NOT NULL, FK $\to$ `roles.id` | Reference to Role |
- **Primary Key:** `(user_id, role_id)`

---

### 2.4 Table: `land_owners`
Stores cadastral title deed owners.
| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Unique Owner ID |
| `full_name` | VARCHAR(100) | NOT NULL | Owner's full legal name |
| `guardian_name` | VARCHAR(100) | NULL | Father / Mother / Guardian name |
| `contact_number`| VARCHAR(20) | NOT NULL | Contact telephone / mobile |
| `email` | VARCHAR(100) | NULL | Owner email address |
| `address` | TEXT | NOT NULL | Physical residential address |
| `id_type` | VARCHAR(30) | NOT NULL | Identification document type |
| `id_number_masked` | VARCHAR(50) | NOT NULL | Masked identity number (`XXXXXXXX1234`) |
| `created_at` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Registration timestamp |
| `updated_at` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP ON UPDATE | Last modification timestamp |

---

### 2.5 Table: `land_records`
Stores cadastral land parcels.
| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Internal parcel ID |
| `land_id` | VARCHAR(30) | NOT NULL, UNIQUE | Unique identifier (`LR-YYYY-XXXXX`) |
| `survey_number` | VARCHAR(50) | NOT NULL | Cadastral survey number |
| `subdivision_number` | VARCHAR(50) | NULL | Parcel subdivision identifier |
| `land_type` | VARCHAR(30) | NOT NULL | Land use category |
| `total_area` | DECIMAL(15, 4) | NOT NULL | Total surface area |
| `area_unit` | VARCHAR(20) | NOT NULL | Unit of area |
| `property_description` | TEXT | NULL | Cadastral physical description |
| `registration_date` | DATE | NOT NULL | Statutory registration date |
| `village` | VARCHAR(100) | NOT NULL | Revenue village |
| `mandal` | VARCHAR(100) | NOT NULL | Mandal / Tehsil |
| `district` | VARCHAR(100) | NOT NULL | Administrative district |
| `state` | VARCHAR(100) | NOT NULL | State jurisdiction |
| `postal_code` | VARCHAR(10) | NOT NULL | Postal index number |
| `status` | VARCHAR(30) | NOT NULL, DEFAULT 'ACTIVE' | Record status |
| `current_owner_id` | BIGINT | NOT NULL, FK $\to$ `land_owners.id` | Current legal title holder |
| `registered_by_user_id` | BIGINT | NOT NULL, FK $\to$ `users.id` | Registering Land Officer |
| `is_public` | BOOLEAN | NOT NULL, DEFAULT TRUE | Citizen visibility flag |
| `created_at` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Parcel record timestamp |
| `updated_at` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP ON UPDATE | Last modification timestamp |

- **Compound Unique Index:** `(survey_number, subdivision_number, village, mandal, district)` — Prevents duplicate parcel creation for identical survey boundaries.

---

### 2.6 Table: `land_documents`
Stores supporting legal deeds and proofs.
| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Unique document ID |
| `document_name` | VARCHAR(150) | NOT NULL | User-provided deed title |
| `file_name` | VARCHAR(255) | NOT NULL | Randomized UUID filename on storage disk |
| `file_path` | VARCHAR(500) | NOT NULL | Relative disk storage path |
| `content_type` | VARCHAR(100) | NOT NULL | Verified MIME type |
| `file_size` | BIGINT | NOT NULL | File size in bytes (max 10MB) |
| `document_type` | VARCHAR(50) | NOT NULL | Category of legal deed |
| `sha256_hash` | VARCHAR(64) | NOT NULL | Cryptographic SHA-256 file checksum |
| `land_record_id` | BIGINT | NOT NULL, FK $\to$ `land_records.id` | Associated land parcel |
| `transfer_request_id` | BIGINT | NULL, FK $\to$ `transfer_requests.id` | Associated transfer request (if deed) |
| `uploaded_by_user_id` | BIGINT | NOT NULL, FK $\to$ `users.id` | Uploading officer |
| `uploaded_at` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Upload timestamp |

---

### 2.7 Table: `transfer_requests`
Stores title ownership transfer workflow requests.
| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Internal request ID |
| `request_number` | VARCHAR(30) | NOT NULL, UNIQUE | Formal Request ID (`TR-YYYY-XXXXX`) |
| `land_record_id` | BIGINT | NOT NULL, FK $\to$ `land_records.id` | Target land parcel |
| `current_owner_id` | BIGINT | NOT NULL, FK $\to$ `land_owners.id` | Existing title owner |
| `new_owner_id` | BIGINT | NOT NULL, FK $\to$ `land_owners.id` | Proposed new title owner |
| `requested_by_user_id` | BIGINT | NOT NULL, FK $\to$ `users.id` | Submitting Land Officer |
| `reviewed_by_user_id` | BIGINT | NULL, FK $\to$ `users.id` | Deciding Approving Officer |
| `status` | VARCHAR(30) | NOT NULL, DEFAULT 'PENDING' | Workflow status |
| `transfer_reason` | TEXT | NULL | Justification for transfer |
| `review_remarks` | TEXT | NULL | Statutory review remarks |
| `request_date` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Submission timestamp |
| `review_date` | DATETIME | NULL | Approval / rejection timestamp |
| `updated_at` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP ON UPDATE | Last modification timestamp |

---

### 2.8 Table: `ownership_histories`
Immutable chronological ledger of title ownership.
| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | BIGINT | PRIMARY KEY, AUTO_INCREMENT | History entry ID |
| `land_record_id` | BIGINT | NOT NULL, FK $\to$ `land_records.id` | Associated land parcel |
| `previous_owner_id` | BIGINT | NULL, FK $\to$ `land_owners.id` | Previous title holder (NULL for first reg) |
| `new_owner_id` | BIGINT | NOT NULL, FK $\to$ `land_owners.id` | New title holder |
| `transfer_date` | DATETIME | NOT NULL | Date title legally transferred |
| `approved_by_user_id` | BIGINT | NOT NULL, FK $\to$ `users.id` | Authorizing Approving Officer |
| `transfer_reason` | TEXT | NULL | Regulatory reason / deed details |
| `transaction_hash` | VARCHAR(64) | NULL | SHA-256 digest (V2 blockchain ready) |
| `created_at` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Record timestamp |

---

### 2.9 Table: `audit_logs`
Append-only tamper-evident security audit trail.
| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Audit entry ID |
| `user_id` | BIGINT | NULL, FK $\to$ `users.id` | Operating user (NULL for anonymous) |
| `username` | VARCHAR(50) | NOT NULL | Captured username |
| `user_role` | VARCHAR(50) | NULL | Operating role |
| `action` | VARCHAR(100) | NOT NULL | Event action name |
| `entity_type` | VARCHAR(50) | NOT NULL | Target entity type |
| `entity_id` | VARCHAR(100) | NULL | Target entity primary key |
| `ip_address` | VARCHAR(45) | NULL | Client IPv4 / IPv6 address |
| `description` | TEXT | NULL | Event human description |
| `previous_value` | TEXT | NULL | Serialized state before mutation |
| `new_value` | TEXT | NULL | Serialized state after mutation |
| `event_hash` | VARCHAR(64) | NULL | Cryptographic SHA-256 event digest |
| `created_at` | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Event timestamp |
