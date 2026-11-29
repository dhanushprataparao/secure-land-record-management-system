# SLRMS Codebase & Project Structure Guide

This document provides a comprehensive structural guide to the **Secure Land Record Management System (SLRMS)** codebase, detailing every directory, package, and component across the layered architecture.

---

## 1. Top-Level Directory Layout

```text
secure-land-record-management-system/
├── pom.xml                     # Maven project descriptor (Spring Boot 3.2.5, Java 21, dependencies)
├── mvnw                        # Cross-platform Maven Wrapper script (macOS/Linux)
├── .mvn/                       # Maven wrapper binaries and configurations
├── run.sh                      # One-click shell launcher for the application
├── README.md                   # Primary system documentation, architecture diagrams & user guide
├── PROJECT_PROGRESS.md         # Comprehensive checklist of completed phases & verification
├── database/                   # MySQL schema definitions and standalone database exports
├── docs/                       # Formal engineering project documentation (SRS, ERD, Architecture)
├── scripts/                    # Automation scripts (start, stop, build, test, database setup)
├── uploads/                    # Server-side physical document storage for cadastral deeds
├── src/                        # Complete Java 21 application source code and resources
└── target/                     # Compiled bytecode and final executable JAR archive
```

---

## 2. Java Package Architecture (`src/main/java/com/slrms`)

The application follows a clean **Enterprise Layered Architecture**, strictly separating concerns:

```text
com.slrms/
│
├── SecureLandRecordApplication.java    # Spring Boot Main Entry Point
│
├── config/                             # Framework & Security Configuration
│   ├── SecurityConfig.java             # Spring Security 6 FilterChain, RBAC URLs, CSRF & PasswordEncoder
│   ├── DataInitializer.java            # Seed initial admin, roles, and default configuration on startup
│   └── ThymeleafConfig.java            # Thymeleaf Layout Dialect and template resolver configuration
│
├── controller/                         # Spring MVC Controllers (HTTP endpoints & view routing)
│   ├── HomeController.java             # Root redirection, /login, /register, and /error/access-denied
│   ├── PublicController.java           # Unrestricted citizen land parcel search
│   ├── DashboardController.java        # Role-specific dashboards (Admin, Officer, Approver)
│   ├── LandRecordController.java       # Land records listing, detail view (/land/view/{id}), and edit
│   ├── LandRegistrationController.java # Multi-field land parcel registration wizard & validation
│   ├── TransferController.java         # Controlled ownership transfer initiation & approval workflows
│   ├── DocumentController.java         # Secure document upload, listing, and streaming download
│   ├── UserController.java             # Administrator user CRUD & account status management
│   ├── ProfileController.java          # User profile view and self-service password update
│   ├── AuditController.java            # Tamper-evident SHA-256 audit log viewer & filter
│   └── ReportController.java           # Analytical reporting with PDF (OpenPDF) and CSV (OpenCSV) exports
│
├── dto/                                # Data Transfer Objects (Form binding & input validation)
│   ├── PublicRegisterDTO.java          # Citizen public registration form data & confirm password check
│   ├── LandRegistrationDTO.java        # Cadastral land parcel details & owner identity information
│   ├── LandEditDTO.java                # Permitted property description & visibility metadata updates
│   ├── TransferRequestDTO.java         # Ownership transfer submission form & proposed new owner data
│   ├── DocumentUploadDTO.java          # File upload parameters, document type, and file bounds
│   ├── UserCreateDTO.java              # Administrative user provisioning command object
│   ├── UserEditDTO.java                # User profile update command object
│   ├── PasswordChangeDTO.java          # Authenticated user password change with current password check
│   ├── ProfileUpdateDTO.java           # Profile metadata update
│   ├── ReportFilterDTO.java            # Date-range, district, and status filters for reports
│   ├── AdminDashboardDTO.java          # Aggregated dashboard telemetry for Super Admin
│   ├── OfficerDashboardDTO.java        # Officer personal registration metrics
│   └── ApprovalDashboardDTO.java       # Approving officer pending queue statistics
│
├── entity/                             # JPA / Hibernate 6 Domain Entities (MySQL Tables)
│   ├── User.java                       # System users, authentication state, failed attempts & lockouts
│   ├── Role.java                       # Security roles (ROLE_SUPER_ADMIN, ROLE_LAND_OFFICER, etc.)
│   ├── LandRecord.java                 # Cadastral parcel title, survey number, area, district, status
│   ├── LandOwner.java                  # Legal property title holder details & masked identity number
│   ├── LandDocument.java               # Attached deed/certificate metadata, file path & SHA-256 hash
│   ├── TransferRequest.java            # Ownership mutation application, status, review notes & officers
│   ├── OwnershipHistory.java           # Permanent historical ledger of transfers with integrity proof
│   ├── AuditLog.java                   # Tamper-evident audit trail with SHA-256 event chaining
│   ├── RecordStatus.java               # Enum: ACTIVE, INACTIVE, UNDER_REVIEW
│   ├── TransferStatus.java             # Enum: PENDING, UNDER_REVIEW, APPROVED, REJECTED
│   ├── LandType.java                   # Enum: AGRICULTURAL, RESIDENTIAL, COMMERCIAL, INDUSTRIAL
│   ├── AreaUnit.java                   # Enum: ACRES, HECTARES, SQ_YARDS, SQ_FEET, GUNTAS
│   ├── DocumentType.java               # Enum: TITLE_DEED, REGISTRATION_CERTIFICATE, IDENTITY_PROOF, etc.
│   └── IdType.java                     # Enum: AADHAAR, PAN, VOTER_ID, PASSPORT
│
├── repository/                         # Spring Data JPA Repositories (Database Access)
│   ├── UserRepository.java             # User lookups, authentication credentials, username/email exists
│   ├── RoleRepository.java             # Security role resolution
│   ├── LandRecordRepository.java       # Cadastral parcel searching, district aggregation, report queries
│   ├── LandOwnerRepository.java        # Property owner lookups & contact searches
│   ├── LandDocumentRepository.java     # Document attachments by parcel or transfer request
│   ├── TransferRequestRepository.java  # Pending transfer queue, conflict detection, history queries
│   ├── OwnershipHistoryRepository.java # Chronological title transfer history for parcel
│   └── AuditLogRepository.java         # Paginated audit trail retrieval & entity activity filtering
│
├── security/                           # Custom Spring Security Authentication Infrastructure
│   ├── CustomUserDetails.java          # UserDetails adapter wrapping domain User entity
│   ├── CustomUserDetailsService.java   # Database-driven authentication user loader
│   ├── CustomAuthenticationSuccessHandler.java  # Role-based dashboard redirection & audit logging
│   ├── CustomAuthenticationFailureHandler.java  # 5-attempt brute-force lockout & failure audit logging
│   └── CustomLogoutSuccessHandler.java          # Secure session destruction & audit logging
│
└── service/                            # Service Interfaces & Transactional Implementations
    ├── UserService.java & UserServiceImpl.java             # User lifecycle, citizen self-registration
    ├── LandService.java & LandServiceImpl.java             # Parcel registration, duplicate validation, edits
    ├── TransferService.java & TransferServiceImpl.java     # Mutation workflow, atomic approval, title transfer
    ├── DocumentService.java & FileStorageServiceImpl.java  # File disk storage, SHA-256 integrity calculation
    ├── DashboardService.java & DashboardServiceImpl.java   # Aggregated analytics for Chart.js dashboards
    ├── ReportService.java & ReportServiceImpl.java         # Multi-format reporting (PDF, CSV streaming)
    └── AuditService.java & AuditServiceImpl.java           # Cryptographic SHA-256 tamper-evident event logging
```

---

## 3. Web & Presentation Resources (`src/main/resources`)

```text
src/main/resources/
│
├── application.properties              # Main Spring Boot configuration (MySQL, HikariCP, JPA, OSIV)
│
├── db/migration/                       # Flyway Incremental Database Migrations
│   ├── V1__Initial_Schema.sql          # Base metadata & initial table structures
│   └── V2__Schema_And_Seed_Data.sql    # Complete tables, foreign keys, constraints & 2026 seed data
│
├── static/                             # Client-side Static Web Assets
│   ├── css/
│   │   └── style.css                   # Custom SLRMS theme styles, cards, badges, and layout rules
│   └── js/
│       └── app.js                      # Chart.js initialization, print slip formatting, dynamic UI
│
└── templates/                          # Thymeleaf Server-Side Rendered HTML5 Views
    ├── layout.html                     # Master layout wrapper with responsive navbar, sidebar & alerts
    ├── error.html                      # Standard HTTP error page (404, 500, etc.)
    │
    ├── auth/                           # Authentication & Onboarding
    │   ├── login.html                  # Secure sign-in portal with session recovery
    │   └── register.html               # Public citizen self-service registration portal
    │
    ├── fragments/                      # Reusable UI Partial Components
    │   ├── navbar.html                 # Top navigation bar with active user profile badge
    │   ├── sidebar.html                # Left navigation sidebar with role-aware menu visibility
    │   └── footer.html                 # Standardized system footer with current year (2026)
    │
    ├── admin/                          # Administrative Views
    │   ├── dashboard.html              # Executive system telemetry, analytics & Chart.js widgets
    │   ├── users/                      # User administration (list.html, create.html, edit.html)
    │   └── audit/                      # Audit trail viewer (list.html)
    │
    ├── land/                           # Land Parcel Registry
    │   ├── records.html                # Cadastral record search, filter & paginated catalog
    │   ├── register.html               # Comprehensive land parcel registration form
    │   ├── registration-success.html   # Official title registration receipt & confirmation
    │   ├── view.html                   # Complete cadastral title details, attached documents & timeline
    │   └── edit.html                   # Permitted metadata editor (property description, visibility)
    │
    ├── transfer/                       # Ownership Mutation System
    │   ├── list.html                   # All transfer requests with status badges
    │   ├── create.html                 # New ownership transfer application wizard
    │   ├── review.html                 # Formal approving officer verification & adjudication view
    │   └── history.html                # Parcel ownership title transfer timeline
    │
    ├── approvals/                      # Approving Officer Workspaces
    │   ├── dashboard.html              # Pending approvals telemetry & statistics
    │   └── pending.html                # Dedicated priority review queue
    │
    ├── documents/                      # Legal Document Center
    │   └── list.html                   # Uploaded deeds, survey blueprints & SHA-256 integrity hashes
    │
    ├── reports/                        # Reporting & Analytics
    │   └── index.html                  # Interactive reporting portal with CSV & PDF export triggers
    │
    ├── profile/                        # User Self-Service
    │   └── view.html                   # Personal account details & password change dialog
    │
    ├── public/                         # Public Citizen Portal
    │   └── search.html                 # Public unauthenticated land parcel search portal
    │
    └── error/                          # Security Error Views
        └── access-denied.html          # Custom HTTP 403 Forbidden page with navigation recovery
```

---

## 4. Test Architecture (`src/test/java/com/slrms`)

61 automated test suites validating functionality across backend and security layers:

```text
src/test/
├── resources/
│   └── application-test.properties     # Isolated test configuration using H2 in-memory MySQL mode
│
└── java/com/slrms/
    ├── AuthenticationSecurityTests.java    # Login, lockout, CSRF, citizen self-registration
    ├── LandRegistrationTests.java         # Parcel registration validation, duplicate ID rejection
    ├── LandRecordManagementTests.java     # Search, filter, edit permitted metadata, view details
    ├── OwnershipTransferTests.java        # Transfer initiation, approvals, atomic title reassignment
    ├── DocumentManagementTests.java       # Secure file uploads, MIME type restrictions, SHA-256 hash
    ├── UserManagementAndAuditTests.java   # Admin user CRUD, password hashing, audit log creation
    ├── DashboardAndReportsTests.java      # Dashboard metrics, CSV streaming, vector PDF generation
    ├── RepositoryTests.java               # Spring Data JPA repository queries, custom JPQL filters
    └── SecureLandRecordApplicationTests.java # Spring Boot context loading sanity check
```
