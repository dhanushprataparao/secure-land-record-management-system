# Software Requirements Specification (SRS)
## Secure Land Record Management System (SLRMS)

---

### Document Information
- **Project Name:** Secure Land Record Management System (SLRMS)
- **Document Version:** 1.0.0
- **Release Date:** October 2026
- **Status:** Approved for Implementation & Delivery

---

## 1. Introduction

### 1.1 Purpose
This document specifies the software requirements for the **Secure Land Record Management System (SLRMS)**. It details functional and non-functional requirements, external interfaces, data structures, and operational constraints to provide a definitive blueprint for development, verification, and academic assessment.

### 1.2 Scope
SLRMS is an enterprise-grade Java web application designed to digitize and automate the lifecycle of land parcel records within a centralized, secure authority. Key operations include:
- Digital land registration and cadastral parcel profiling.
- Controlled ownership title transfers with multi-officer approval gates.
- Cryptographically verified supporting document repository.
- Role-Based Access Control (RBAC) across four administrative tiers.
- Tamper-evident audit logging with SHA-256 event hashing.
- Executive telemetry and regulatory report generation with CSV and PDF streaming.

### 1.3 Target Audience
- Software Engineering Academics, Evaluators, and Auditors.
- Systems Architects, Database Administrators, and DevOps Engineers.
- Land Revenue Department Administrators and Field Officers.

---

## 2. Overall Description

### 2.1 Product Perspective
SLRMS operates as an independent, multi-tiered enterprise web system backed by an industry-standard relational database (**MySQL 8.x**). It delivers server-rendered, secure, responsive web pages via Spring Boot and Thymeleaf without external single-page-application (SPA) complexity.

### 2.2 User Classes and Characteristics

```mermaid
graph TD
    User["System Users"]
    User --> Admin["SUPER ADMIN<br/>(Full system control, users, audits)"]
    User --> Officer["LAND OFFICER<br/>(Registration, transfers, search)"]
    User --> Approver["APPROVING OFFICER<br/>(Transfer review & authorization)"]
    User --> Citizen["PUBLIC USER<br/>(Read-only citizen search)"]
```

1. **SUPER ADMIN**:
   - Executive authority over user provisioning, system configuration, audit review, record deactivation, and document removal.
2. **LAND OFFICER**:
   - Field officer responsible for registering parcels, updating allowed metadata, uploading verified deeds, and submitting ownership transfer requests.
3. **APPROVING OFFICER**:
   - Statutory officer who independently evaluates submitted ownership transfer requests and legally executes or rejects title transfers.
4. **PUBLIC USER**:
   - Unauthenticated or citizen user who performs restricted searches against publicly declared active cadastral parcels without seeing private owner identities.

### 2.3 Operating Environment
- **Server OS:** Cross-platform (macOS, Linux / Ubuntu 22.04+, Windows Server).
- **Runtime Environment:** Java SE Runtime Environment (JRE) 21 LTS or newer.
- **Relational Database:** MySQL Community Server 8.0+.
- **Client Browsers:** Modern evergreen web browsers (Chrome, Edge, Firefox, Safari) with JavaScript enabled.

---

## 3. Functional Requirements

### 3.1 Module 1: Authentication & Session Security
- **FR-1.1**: The system shall provide a form-based login interface secured by Spring Security.
- **FR-1.2**: User passwords shall be salted and hashed using **BCrypt (cost factor 12)** prior to persistence. Plaintext passwords shall never be logged or stored.
- **FR-1.3**: The system shall automatically redirect authenticated users to their designated role dashboard:
  - Super Admin → `/admin/dashboard`
  - Land Officer → `/officer/dashboard`
  - Approving Officer → `/approvals/dashboard`
  - Public User → `/public/search`
- **FR-1.4**: The system shall enforce an **Account Lockout Policy**: 5 consecutive failed login attempts will lock the account.
- **FR-1.5**: The system shall invalidate HTTP sessions upon logout and clear authentication cookies.
- **FR-1.6**: CSRF synchronizer tokens shall be generated for every session and validated on all state-altering requests.

### 3.2 Module 2: Land Registration
- **FR-2.1**: The system shall generate a globally unique Land ID formatted as `LR-YYYY-XXXXX`.
- **FR-2.2**: The system shall enforce unique survey and subdivision numbers within a given village, mandal, and district.
- **FR-2.3**: Land area must be validated as a positive numeric value with a standardized unit (`ACRES`, `HECTARES`, `SQ_YARDS`, `SQ_FEET`, `GUNTAS`, `CENTS`).
- **FR-2.4**: Owner identification details (Aadhaar, PAN, Voter ID) must be automatically masked before persistence (`XXXXXXXX1234`).
- **FR-2.5**: The registering officer and exact timestamp shall be permanently bound to the record.
- **FR-2.6**: An initial `OwnershipHistory` record shall be created atomically with the land parcel.

### 3.3 Module 3: Land Record Management & Search
- **FR-3.1**: The system shall allow authorized officers to browse parcels with multi-criteria filtering by District, Village, Land Type, and Status.
- **FR-3.2**: Free-text keyword search shall match across Land ID, Survey Number, Owner Name, Village, Mandal, and District.
- **FR-3.3**: Search results shall support server-side pagination and sorting.
- **FR-3.4**: Land Officers may update permitted descriptive metadata (Property Description, Total Area) but cannot modify legal title owner directly.
- **FR-3.5**: Deactivation of a parcel requires Super Admin credentials and a mandatory justification statement.

### 3.4 Module 4: Controlled Ownership Transfer
- **FR-4.1**: An authorized Land Officer may submit an ownership transfer request for any active land parcel.
- **FR-4.2**: The system shall generate a unique Request Number (`TR-YYYY-XXXXX`).
- **FR-4.3**: Conflicting transfers: No parcel may have more than one concurrent `PENDING` transfer request.
- **FR-4.4**: **Self-Approval Prevention**: The system shall reject any attempt by an Approving Officer to approve or reject a transfer request they personally submitted.
- **FR-4.5**: Approval workflow:
  - When approved: System updates parcel's `currentOwner` inside a database transaction, appends a new `OwnershipHistory` entry with SHA-256 hash, and sets status to `APPROVED`.
  - When rejected: Existing owner remains unchanged, status becomes `REJECTED`, and rejection remarks are recorded.

### 3.5 Module 5: Document Management
- **FR-5.1**: The system shall accept deed uploads in PDF, JPEG, and PNG formats up to 10MB.
- **FR-5.2**: The system shall compute a SHA-256 cryptographic hash of every uploaded file for tamper verification.
- **FR-5.3**: Uploaded files shall be saved with randomized UUID filenames outside the public web root.
- **FR-5.4**: Document download shall stream securely through an authorized controller endpoint with Content-Disposition headers.
- **FR-5.5**: Document deletion is restricted to Super Admin with mandatory justification and audit logging.

### 3.6 Module 6: User & Role Administration
- **FR-6.1**: Super Admin can provision new users, specify roles, and set temporary passwords.
- **FR-6.2**: Usernames and email addresses must be unique.
- **FR-6.3**: Super Admin can deactivate or activate accounts.
- **FR-6.4**: The primary `admin` account is permanently protected against deactivation, deletion, or demotion.
- **FR-6.5**: Users can view and update their profile and change their password with current password verification.

### 3.7 Module 7: Audit Trail & Security Logging
- **FR-7.1**: The system shall log all security-relevant events (`USER_CREATED`, `LOGIN_SUCCESS`, `LAND_REGISTERED`, `LAND_UPDATED`, `TRANSFER_REQUESTED`, `TRANSFER_APPROVED`, `TRANSFER_REJECTED`, `DOCUMENT_UPLOADED`, `DOCUMENT_DELETED`).
- **FR-7.2**: Every audit log must capture: User ID, Username, Role, Action, Entity Type, Entity ID, IP Address, Description, Previous State, New State, Timestamp, and SHA-256 Event Hash.
- **FR-7.3**: Audit logs are append-only and cannot be altered or purged through the application.

### 3.8 Module 8: Dashboards, Reports & Telemetry
- **FR-8.1**: Super Admin dashboard displays real-time MySQL counts for parcels, owners, users, and transfer states.
- **FR-8.2**: Dashboard includes interactive Chart.js charts: Monthly Registration Trends, Land Type Distribution, and Records by District.
- **FR-8.3**: Report module provides filtered data views: Land Registrations, Transfers, Officer Activity, and District Summaries.
- **FR-8.4**: Reports can be exported as streaming CSV files via OpenCSV or vector PDF documents via OpenPDF.

---

## 4. Non-Functional Requirements

### 4.1 Security Requirements
- **NFR-1 (Confidentiality):** Sensitive citizen identity numbers masked on retrieval and storage.
- **NFR-2 (Integrity):** SHA-256 cryptographic hashes generated for all audit events, document uploads, and ownership history transitions.
- **NFR-3 (Non-Repudiation):** All transactions record the originating user principal and client IP address.
- **NFR-4 (Authorization):** Backend `@PreAuthorize` annotations enforced on every service and controller method.

### 4.2 Performance Requirements
- **NFR-5 (Response Time):** Database queries optimized with compound indexes; search queries execute in under 100ms for 10,000+ parcels.
- **NFR-6 (Concurrent Capacity):** Connection pool managed by HikariCP supporting 100+ concurrent connections.

### 4.3 Reliability & Availability
- **NFR-7 (Database Consistency):** ACID-compliant transactional boundaries (`@Transactional`) guarantee zero partial writes during title transfers.
- **NFR-8 (Graceful Degradation):** Custom error controllers present user-friendly error views without exposing stack traces.

---

## 5. System Scope Boundaries (Version 1 vs Version 2)

| Requirement Dimension | Version 1 (Current Delivery) | Version 2 (Future Expansion) |
|---|---|---|
| **Database Engine** | MySQL 8.x Relational Engine | Relational DB + Hyperledger Fabric Ledger |
| **Title Integrity** | SHA-256 Hash Chain in Relational DB | Smart Contract State Anchoring |
| **Document Storage** | Local Encrypted Filesystem | IPFS Decentralized Storage |
| **Verification Method**| Database Hash Verification | Blockchain Consensus Verification |
| **Cryptocurrency / Tokens**| Explicitly Excluded (No tokens) | Explicitly Excluded (Permissioned only) |
| **Artificial Intelligence**| Explicitly Excluded | Machine Learning Cadastral Valuation |
