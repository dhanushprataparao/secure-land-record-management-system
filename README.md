# Secure Land Record Management System (SLRMS)
### Enterprise-Grade Java Web Application for Digital Cadastral Registry, Ownership Transfers & Tamper-Evident Auditing

[![Java](https://img.shields.io/badge/Java-21%20LTS-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.5-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Spring Security](https://img.shields.io/badge/Spring%20Security-6.x-blue.svg)](https://spring.io/projects/spring-security)
[![Database](https://img.shields.io/badge/MySQL-8.x-blue.svg)](https://www.mysql.com/)
[![Flyway](https://img.shields.io/badge/Flyway-9.22.3-red.svg)](https://flywaydb.org/)
[![License](https://img.shields.io/badge/License-Proprietary%20Academic-lightgrey.svg)]()

---

## 1. Project Overview & Problem Statement

### 1.1 The Challenge
Traditional land registry systems and municipal cadastral archives frequently suffer from:
- **Paper-based degradation & vulnerability**: physical deeds lost, mutilated, or illegally altered.
- **Title disputes & conflicting claims**: fraudulent double-selling of parcels due to lack of real-time validation.
- **Uncontrolled modifications**: unauthorized changes to title owner details without non-repudiation.
- **Lack of transparency**: citizens unable to verify cadastral authenticity without manual, slow departmental visits.

### 1.2 The SLRMS Solution
The **Secure Land Record Management System (SLRMS)** is a comprehensive, production-grade Java web application engineered to modernize cadastral record administration. It establishes a centralized, authenticated, tamper-evident digital authority where land parcels can be registered, indexed, transferred, and audited under strict Role-Based Access Control (RBAC).

> [!NOTE]
> **Version 1 Scope Architecture**:
> In Version 1, SLRMS strictly relies on a robust relational **MySQL 8.x** database engine and application-layer cryptographic mechanisms (SHA-256 integrity hash chaining on ownership titles, document verification checksums, and audit logs). The system is intentionally architected to be 100% blockchain-free for Version 1, while preserving cryptographic hash trees and state models so **Hyperledger Fabric or Ethereum consortium blockchain verification can be plugged into Version 2 without rewriting the core application**.

---

## 2. Technology Stack

| Layer | Technologies |
|---|---|
| **Backend Framework** | Java 21 LTS, Spring Boot 3.2.5, Spring MVC, Spring Data JPA, Hibernate ORM 6.4 |
| **Security & Auth** | Spring Security 6, BCrypt Password Hashing, Session Management, CSRF Protection |
| **Frontend UI/UX** | Thymeleaf 3, Thymeleaf Layout Dialect, Bootstrap 5.3.3, Bootstrap Icons, Chart.js 4.4.1 |
| **Persistence & DB** | MySQL 8.x (`slrms_db`), HikariCP Connection Pool, Flyway Database Migrations |
| **Document Processing**| OpenPDF 1.3.30 (vector PDF generation), OpenCSV 5.9 (streaming tabular exports) |
| **Testing Suite** | JUnit 5, Mockito, Spring Boot Test, Spring Security Test, MockMvc, H2 in-memory DB |
| **Build & Tooling** | Apache Maven 3.9+, Maven Wrapper (`mvnw`), Java 21+ compiler |

---

## 3. System Architecture & Workflows

SLRMS adheres to a strict multi-tier Enterprise Layered Architecture:

```
+-----------------------------------------------------------------------------------+
|                            CLIENT & PRESENTATION TIER                             |
|  Thymeleaf Server-Rendered HTML5 + Bootstrap 5.3.3 + Chart.js Telemetry + CSS3    |
+-----------------------------------------+-----------------------------------------+
                                          | HTTPS / HTTP
                                          v
+-----------------------------------------------------------------------------------+
|                             SECURITY & ROUTING LAYER                              |
|  Spring Security Filter Chain: CSRF, BCrypt, Session Guard, Role-Based Access     |
+-----------------------------------------+-----------------------------------------+
                                          |
                                          v
+-----------------------------------------------------------------------------------+
|                                CONTROLLER TIER                                    |
|  HomeController, PublicController, DashboardController, LandRecordController,    |
|  LandRegistrationController, TransferController, DocumentController,             |
|  UserController, ProfileController, ReportController                              |
+-----------------------------------------+-----------------------------------------+
                                          | DTOs & Command Objects
                                          v
+-----------------------------------------------------------------------------------+
|                                 SERVICE TIER                                      |
|  LandService, TransferService, DocumentService, DashboardService, ReportService,  |
|  UserService, AuditService, FileStorageService, CustomUserDetailsService          |
+-----------------------------------------+-----------------------------------------+
                                          | Domain Entities & Spring Data Transactions
                                          v
+-----------------------------------------------------------------------------------+
|                               REPOSITORY LAYER                                    |
|  LandRecordRepository, LandOwnerRepository, TransferRequestRepository,            |
|  LandDocumentRepository, UserRepository, RoleRepository, AuditLogRepository       |
+-----------------------------------------+-----------------------------------------+
                                          | Hibernate 6 ORM Dialect
                                          v
+-----------------------------------------------------------------------------------+
|                               DATABASE STORAGE                                    |
|  MySQL 8.x Engine (slrms_db) + Encrypted Local Storage (/uploads/documents)       |
+-----------------------------------------------------------------------------------+
```

### 3.1 Controlled Ownership Transfer Workflow

```mermaid
sequenceDiagram
    autonumber
    actor Officer as Land Officer
    participant Sys as SLRMS Application
    participant DB as MySQL Database
    actor Approver as Approving Officer

    Officer->>Sys: 1. Submit Ownership Transfer Form (Land ID, Proposed Owner, Deed Docs)
    Sys->>DB: Check for existing active PENDING transfers on parcel
    alt Parcel already has pending transfer
        Sys-->>Officer: Reject: Conflict - Parcel has existing pending transfer
    else No conflicts
        Sys->>DB: Store TransferRequest with status 'PENDING'
        Sys->>DB: Record AuditLog (TRANSFER_REQUESTED, SHA-256)
        Sys-->>Officer: Confirmation: TR-YYYY-XXXXX submitted
    end

    Approver->>Sys: 2. Access Pending Approvals Queue
    Sys->>DB: Fetch PENDING requests
    Approver->>Sys: 3. Review Cadastral Data, Deeds, & Identity Proofs

    alt Approver Rejects Transfer
        Approver->>Sys: Submit Rejection with Mandatory Reason
        Sys->>DB: Update TransferRequest status to 'REJECTED'
        Sys->>DB: Ownership remains UNCHANGED
        Sys->>DB: Record AuditLog (TRANSFER_REJECTED)
        Sys-->>Approver: Transfer rejected confirmation
    else Approver Approves Transfer
        Note over Approver,Sys: Self-Approval Prevention Check:<br/>Approver cannot be the same officer who submitted request!
        Approver->>Sys: Authorize Title Deed Transfer with Remarks
        Sys->>DB: Begin Atomic Database Transaction
        Sys->>DB: Update LandRecord current_owner_id to new owner
        Sys->>DB: Insert new OwnershipHistory entry with SHA-256 hash
        Sys->>DB: Update TransferRequest status to 'APPROVED'
        Sys->>DB: Record AuditLog (TRANSFER_APPROVED)
        Sys->>DB: Commit Database Transaction
        Sys-->>Approver: Legal Ownership Title Transferred Successfully!
    end
```

---

## 4. Role-Based Access Control (RBAC) Matrix

| Feature / URL Pattern | Super Admin | Land Officer | Approving Officer | Public User |
|---|:---:|:---:|:---:|:---:|
| **Public Search** (`/public/**`) | ✅ | ✅ | ✅ | ✅ |
| **Login / Logout** (`/login`, `/logout`) | ✅ | ✅ | ✅ | ✅ |
| **Personal Profile** (`/profile/**`) | ✅ | ✅ | ✅ | ✅ |
| **Executive Dashboard** (`/admin/dashboard`) | ✅ | ❌ (403) | ❌ (403) | ❌ (403) |
| **User Administration** (`/admin/users/**`) | ✅ | ❌ (403) | ❌ (403) | ❌ (403) |
| **Audit Logs Viewer** (`/admin/audit-logs/**`) | ✅ | ❌ (403) | ❌ (403) | ❌ (403) |
| **Deactivate Land Record** (`/land/deactivate/**`) | ✅ | ❌ (403) | ❌ (403) | ❌ (403) |
| **Delete Document** (`/documents/delete/**`) | ✅ | ❌ (403) | ❌ (403) | ❌ (403) |
| **Officer Dashboard** (`/officer/dashboard`) | ✅ | ✅ | ❌ (403) | ❌ (403) |
| **Register Land Record** (`/land/register/**`) | ✅ | ✅ | ❌ (403) | ❌ (403) |
| **Edit Land Metadata** (`/land/edit/**`) | ✅ | ✅ | ❌ (403) | ❌ (403) |
| **Submit Transfer Request** (`/transfers/create/**`) | ✅ | ✅ | ❌ (403) | ❌ (403) |
| **Upload Document** (`/documents/upload/**`) | ✅ | ✅ | ❌ (403) | ❌ (403) |
| **Approver Dashboard** (`/approvals/dashboard`) | ✅ | ❌ (403) | ✅ | ❌ (403) |
| **Pending Approvals Queue** (`/approvals/pending`) | ✅ | ❌ (403) | ✅ | ❌ (403) |
| **Approve / Reject Transfer** (`/transfers/approve/**`, `/reject/**`) | ✅ | ❌ (403) | ✅ | ❌ (403) |
| **Reports & CSV/PDF Export** (`/reports/**`) | ✅ | ✅ | ✅ | ❌ (403) |
| **View Land Parcels** (`/land/records`, `/land/view/**`) | ✅ | ✅ | ✅ | ❌ (403) |

---

## 5. Database Schema & Seed Data

The schema is provisioned automatically through Flyway versioned migrations:
- `V1__Initial_Schema.sql`
- `V2__Schema_And_Seed_Data.sql`

### Core Database Tables:
1. `roles`: Master table of system roles (`ROLE_SUPER_ADMIN`, `ROLE_LAND_OFFICER`, `ROLE_APPROVING_OFFICER`, `ROLE_PUBLIC_USER`).
2. `users`: System personnel accounts with credentials, lock states, failed attempt counters.
3. `user_roles`: Many-to-many junction binding users to roles.
4. `land_owners`: Cadastral title holders with masked identity reference numbers (`XXXXXXXX1234`).
5. `land_records`: Cadastral parcels with auto-generated Land IDs (`LR-YYYY-XXXXX`), survey numbers, area, and status.
6. `land_documents`: Supporting legal deeds with MIME verification and SHA-256 checksums.
7. `transfer_requests`: Formal title transfer requests (`TR-YYYY-XXXXX`) with full approval workflow state.
8. `ownership_histories`: Immutable chronological title ownership chain with SHA-256 record integrity hashes.
9. `audit_logs`: Append-only, tamper-evident security event logs containing IP addresses, user roles, state diffs, and SHA-256 event hashes.

### Seed Accounts (Pre-configured for demonstration):
| Role | Username | Password | Email | Purpose |
|---|---|---|---|---|
| **Super Admin** | `admin` | `Admin@12345` | `admin@slrms.gov` | Complete administration & user management |
| **Land Officer** | `officer1` | `Password@123` | `rajesh.officer@slrms.gov.in` | Land registration & transfer submissions |
| **Approving Officer** | `approver1` | `Password@123` | `suresh.approver@slrms.gov.in` | Legal review & transfer authorization |
| **Public User** | `citizen1` | `Password@123` | `venkatesh.rao@gmail.com` | Public cadastral parcel lookups |

---

## 6. Installation & Execution Guide

### Prerequisites
- **Java Development Kit (JDK)**: Java 21 LTS or newer.
- **MySQL Database Server**: MySQL 8.x running on port `3306`.
- **Operating System**: macOS, Linux, or Windows.

### Step 1: Configure MySQL Database
Log into MySQL and execute:
```sql
CREATE DATABASE IF NOT EXISTS slrms_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'slrms_user'@'localhost' IDENTIFIED BY 'slrms_password';
GRANT ALL PRIVILEGES ON slrms_db.* TO 'slrms_user'@'localhost';
FLUSH PRIVILEGES;
```

### Step 2: Clone or Navigate to Project
```bash
cd "/Users/vanjithkumar/academic projects /java project/secure-land-record-management-system"
```

### Step 3: Run Automated Test Suite
To verify that all 58 unit, integration, and security tests pass:
```bash
./mvnw test -Dspring.profiles.active=test
```

### Step 4: Build Executable JAR
```bash
./mvnw clean package
```

### Step 5: Start the Application
```bash
java -jar target/secure-land-record-management-system-1.0.0.jar
```
*The embedded Tomcat server will initialize on port 8080.*

### Step 6: Access the Application
Open your web browser and navigate to:
- **Application Portal**: [http://localhost:8080](http://localhost:8080)
- **Login Screen**: [http://localhost:8080/login](http://localhost:8080/login)
- **Public Search**: [http://localhost:8080/public/search](http://localhost:8080/public/search)

---

## 7. Security Architecture

1. **Authentication & Brute-Force Defense**:
   - Passwords encoded with **BCrypt (work factor 12)**.
   - **Account Lockout Policy**: 5 consecutive failed login attempts automatically lock the user account.
   - Admin unlock & reset capabilities.
2. **Session Security & CSRF**:
   - Spring Security Synchronizer Token Pattern enforced on all POST/PUT/DELETE requests.
   - Concurrent session control (maximum 2 active sessions per user).
   - Strict HTTP response headers (`X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY`, `X-XSS-Protection`).
3. **Defense Against Injections**:
   - Spring Data JPA and Hibernate parameterized queries exclusively (immune to SQL Injection).
   - Thymeleaf HTML entity escaping (immune to Cross-Site Scripting / XSS).
4. **File Storage Safeguards**:
   - Whitelisted MIME types (`application/pdf`, `image/jpeg`, `image/png`).
   - Maximum upload size capped at 10MB.
   - Storage outside web root with randomized UUID filenames to prevent path traversal attacks.
   - Cryptographic SHA-256 checksum calculation for tamper verification.
5. **Business Logic Integrity**:
   - Self-approval prevention: Land Officers cannot approve transfer requests they submitted.
   - Duplicate prevention on survey numbers and cadastral parcels.
   - Conflicting pending transfer prevention on active parcels.
   - Primary `admin` account is protected against accidental deactivation, deletion, or demotion.

---

## 8. API & Controller Endpoints

### Public Endpoints
- `GET /` — Entry point with role-based redirection.
- `GET /login` — Authentication screen with demo credentials assistance.
- `GET /public/search` — Citizen cadastral search by Land ID, Survey Number, or District.
- `GET /public/view/{id}` — Non-sensitive parcel detail lookup.

### Administration Endpoints (SUPER_ADMIN)
- `GET /admin/dashboard` — Executive telemetry, Chart.js metrics, recent activities.
- `GET /admin/users` — User administration listing with keyword search & pagination.
- `GET /admin/users/create` — Provision new personnel accounts.
- `POST /admin/users/create` — Persist new user with role delegation.
- `GET /admin/users/edit/{id}` — Edit user details.
- `POST /admin/users/edit/{id}` — Update user profile & role.
- `POST /admin/users/toggle-status/{id}` — Activate / deactivate account.
- `POST /admin/users/reset-password/{id}` — Administrative password reset.
- `GET /admin/audit-logs` — Tamper-evident event audit trail with SHA-256 hashes and state diff modal.

### Land Registry Endpoints (SUPER_ADMIN, LAND_OFFICER)
- `GET /officer/dashboard` — Operational metrics, recent registrations, quick action tiles.
- `GET /land/register` — Cadastral registration form with owner and deed document upload.
- `POST /land/register` — Atomic parcel creation with unique Land ID generation (`LR-YYYY-XXXXX`).
- `GET /land/records` — Search, filter, and browse land parcels with pagination and sorting.
- `GET /land/view/{id}` — Detailed cadastral record with owner details, documents, and ownership timeline.
- `GET /land/edit/{id}` — Permitted parcel metadata update form.
- `POST /land/edit/{id}` — Save permitted updates with audit logging.
- `POST /land/deactivate/{id}` — Super Admin controlled deactivation with mandatory justification.

### Ownership Transfer Endpoints
- `GET /transfers` — Listing of all transfer requests with status badges.
- `GET /transfers/create` — Initiate title deed transfer request.
- `POST /transfers/create` — Submit transfer with proposed owner information and supporting deeds.
- `GET /transfers/review/{id}` — Comprehensive transfer review page.
- `POST /transfers/approve/{id}` — Approving Officer approval decision (atomic title transfer).
- `POST /transfers/reject/{id}` — Approving Officer rejection decision with justification remarks.
- `GET /transfers/history/{landId}` — Complete historical chain of title ownership.

### Document Management Endpoints
- `GET /documents` — Document inventory with SHA-256 hash previews.
- `GET /documents/download/{id}` — Secure document streaming with Content-Disposition headers.
- `POST /documents/upload` — Attach verified deed documents to existing parcels.
- `POST /documents/delete/{id}` — Super Admin controlled document deletion with audit logging.

### Reports & Analytics Endpoints
- `GET /reports` — Interactive reporting dashboard with multi-criteria filtering.
- `GET /reports/export/csv` — Streaming CSV report generation via OpenCSV.
- `GET /reports/export/pdf` — Vector PDF certificate/report generation via OpenPDF.

---

## 9. Version 2 Roadmap: Blockchain Integrity Verification

While Version 1 deliberately implements an enterprise relational architecture without blockchain overhead, the system is engineered to integrate blockchain verification in Version 2:

1. **Pre-Engineered Hash Fields**:
   - `ownership_histories.transaction_hash`: Currently records SHA-256 title transfer digests. In Version 2, this will store Hyperledger transaction IDs.
   - `land_documents.sha256_hash`: In Version 2, document hashes will be anchored to IPFS (InterPlanetary File System).
   - `audit_logs.event_hash`: Forms a cryptographic hash chain ready for Merkle tree anchoring.
2. **Pluggable Architecture**:
   - `BlockchainVerificationService` interface can be implemented to write state proofs to a consortium blockchain network concurrently with MySQL transactional commits.

---

## 10. Project Documentation Index

Detailed documentation files are available in the [`docs/`](file:///Users/vanjithkumar/academic%20projects%20/java%20project/secure-land-record-management-system/docs) directory:
- [Software Requirements Specification (SRS)](file:///Users/vanjithkumar/academic%20projects%20/java%20project/secure-land-record-management-system/docs/SRS.md)
- [System Architecture Specification](file:///Users/vanjithkumar/academic%20projects%20/java%20project/secure-land-record-management-system/docs/ARCHITECTURE.md)
- [Database Schema & Entity Relationship Diagram (ERD)](file:///Users/vanjithkumar/academic%20projects%20/java%20project/secure-land-record-management-system/docs/DATABASE_ERD.md)
- [Comprehensive User Manual](file:///Users/vanjithkumar/academic%20projects%20/java%20project/secure-land-record-management-system/docs/USER_MANUAL.md)

---
*Developed for Secure Land Record Management System (SLRMS) — Academic Software Engineering Project.*
