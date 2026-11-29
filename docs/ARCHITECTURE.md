# System Architecture Specification
## Secure Land Record Management System (SLRMS)

---

## 1. Architectural Style & Design Principles

SLRMS is engineered following the **Domain-Driven Layered Enterprise Architecture** pattern. The application strictly segregates responsibilities across five distinct tiers to guarantee high cohesion, loose coupling, testability, and enterprise maintainability.

```mermaid
flowchart TD
    Client["Client Web Browser<br/>(Thymeleaf HTML5, CSS3, Bootstrap 5, Chart.js)"]
    
    subgraph SpringBoot["Spring Boot Application Context"]
        Sec["Spring Security Filter Chain<br/>(CSRF, BCrypt, Session Guard, RBAC)"]
        Ctrl["Controller Layer<br/>(HTTP Endpoint Routing & Form Binding)"]
        DTO["DTO & Validation Layer<br/>(Jakarta Validation Constraints)"]
        Serv["Service Layer<br/>(Business Logic & ACID Transactions)"]
        Repo["Repository Layer<br/>(Spring Data JPA & Dynamic Queries)"]
        Entity["Entity Layer<br/>(Hibernate ORM Mappings)"]
    end
    
    subgraph Storage["Persistent Storage Tier"]
        DB[("MySQL 8.x Database<br/>slrms_db")]
        Disk[("File System Storage<br/>/uploads/documents")]
    end

    Client -->|HTTPS / HTTP Requests| Sec
    Sec --> Ctrl
    Ctrl --> DTO
    DTO --> Serv
    Serv --> Repo
    Repo --> Entity
    Entity --> DB
    Serv -->|File I/O & SHA-256| Disk
```

### Core Design Principles:
1. **Separation of Concerns:** Controllers handle only request mapping, input validation, and view resolution. Services contain all business rules and transaction orchestration. Repositories handle database operations.
2. **ACID Transaction Boundaries:** Multi-table operations (such as approving an ownership transfer, updating the parcel owner, and creating an ownership history entry) are wrapped in `@Transactional` to prevent partial state transitions.
3. **Defense in Depth:** Security is enforced at multiple layers:
   - Network / HTTP level via Spring Security Filter Chain.
   - Controller level via `@PreAuthorize`.
   - Business service layer via programmatic authorization checks (e.g. self-approval prevention).
   - Database level via foreign key constraints, unique indexes, and non-nullable columns.

---

## 2. Spring Security Architecture & Filter Chain

```mermaid
flowchart TD
    Req["Incoming HTTP Request"] --> FilterChain["SecurityFilterChain"]
    FilterChain --> Csrf["CsrfFilter<br/>(Validate Token)"]
    Csrf --> AuthFilter["UsernamePasswordAuthenticationFilter<br/>(Form Login /login)"]
    AuthFilter --> AuthProvider["DaoAuthenticationProvider<br/>(BCrypt PasswordEncoder 12)"]
    AuthProvider --> UserDetails["CustomUserDetailsService<br/>(Load User & Roles)"]
    UserDetails --> AuthSuccess["CustomAuthenticationSuccessHandler<br/>(Role-Based Redirection)"]
    UserDetails --> AuthFail["CustomAuthenticationFailureHandler<br/>(Failed Attempts & Account Lockout)"]
    AuthSuccess --> RoleFilter["AuthorizationFilter<br/>(Match Request URL with Roles)"]
    RoleFilter --> TargetController["Target Controller Handler"]
```

### Role Redirection Logic
- `ROLE_SUPER_ADMIN` $\to$ `/admin/dashboard`
- `ROLE_LAND_OFFICER` $\to$ `/officer/dashboard`
- `ROLE_APPROVING_OFFICER` $\to$ `/approvals/dashboard`
- `ROLE_PUBLIC_USER` $\to$ `/public/search`

---

## 3. Finite State Machines (FSM)

### 3.1 Land Record Lifecycle State Diagram

```mermaid
stateDiagram-v2
    [*] --> ACTIVE: Register Land (Officer)
    ACTIVE --> UNDER_DISPUTE: Dispute Raised (Legal Notice)
    UNDER_DISPUTE --> ACTIVE: Dispute Resolved (Court Decree)
    ACTIVE --> DEACTIVATED: Controlled Deactivation (Super Admin Only)
    UNDER_DISPUTE --> DEACTIVATED: Controlled Deactivation (Super Admin Only)
    DEACTIVATED --> [*]
```

### 3.2 Ownership Transfer Request State Diagram

```mermaid
stateDiagram-v2
    [*] --> PENDING: Submit Transfer Request (Land Officer)
    PENDING --> UNDER_REVIEW: Review Initiated (Approving Officer)
    UNDER_REVIEW --> APPROVED: Authorized by Approving Officer
    UNDER_REVIEW --> REJECTED: Rejected with Justification
    PENDING --> CANCELLED: Cancelled by Submitting Officer
    APPROVED --> [*]: Title Transferred in MySQL & OwnershipHistory Recorded
    REJECTED --> [*]: Title Preserved Unchanged
    CANCELLED --> [*]: Request Voided
```

---

## 4. Tamper-Evident Integrity Design

Every critical state mutation in SLRMS computes and permanently stores a cryptographic SHA-256 digest:

$$\text{EventHash} = \text{SHA-256}(\text{Username} \parallel \text{Action} \parallel \text{EntityType} \parallel \text{EntityID} \parallel \text{Timestamp} \parallel \text{PrevState} \parallel \text{NewState})$$

$$\text{DocumentHash} = \text{SHA-256}(\text{Raw File Bytes})$$

$$\text{HistoryHash} = \text{SHA-256}(\text{LandID} \parallel \text{PrevOwnerID} \parallel \text{NewOwnerID} \parallel \text{TransferDate} \parallel \text{ApproverID})$$

These cryptographic digests ensure:
1. **Bit-Level Tamper Evidence:** Any direct SQL modification outside the application alters the hash consistency, exposing the anomaly during automated verification.
2. **Non-Repudiation:** Actions cannot be denied by the user whose authenticated principal and IP address generated the hash.

---

## 5. Version 2 Blockchain Integration Roadmap

SLRMS Version 1 was intentionally designed without blockchain complexity while laying the exact architectural foundation for Version 2:

```mermaid
flowchart LR
    subgraph V1["Version 1 (Delivered)"]
        App["SLRMS Core Engine"]
        MySQL[("MySQL 8.x<br/>Relational DB")]
        App -->|ACID SQL Queries| MySQL
    end

    subgraph V2["Version 2 (Planned Upgrade)"]
        LedgerAdapter["BlockchainVerificationService<br/>(Hyperledger Fabric / Ethereum)"]
        IPFS["IPFS Storage<br/>(Decentralized Deeds)"]
        Chain[("Consortium Blockchain<br/>Distributed Ledger")]
        
        App -.->|Asynchronous Event| LedgerAdapter
        App -.->|Document Upload| IPFS
        LedgerAdapter -->|Commit State Proof| Chain
    end
```

### Upgrade Steps for Version 2:
1. **Preserved Entity Schemas:**
   - Table `ownership_histories` already contains `transaction_hash` (CHAR 64). In Version 2, this will record the blockchain transaction hash returned by the ledger network.
   - Table `land_documents` already contains `sha256_hash` (CHAR 64). In Version 2, this will record the IPFS CID (Content Identifier).
2. **Interface-Based Adapter Pattern:**
   - Define a `BlockchainLedgerService` interface in the service layer.
   - In Version 1, the implementation is `NoOpBlockchainService` or internal hash verification.
   - In Version 2, replace with `HyperledgerFabricLedgerServiceImpl` utilizing the Hyperledger Fabric Java Gateway SDK.
   - Zero modifications to controllers, entities, or Thymeleaf UI templates will be required.
