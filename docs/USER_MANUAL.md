# Comprehensive User Manual
## Secure Land Record Management System (SLRMS)

---

## 1. Getting Started & Portal Access

### 1.1 Web Portal Access
Open your preferred web browser (Google Chrome, Mozilla Firefox, Microsoft Edge, or Apple Safari) and navigate to the application URL:
```
http://localhost:8080
```
- If you are not authenticated, the system will redirect you to the **Public Land Search** page or prompt you to sign in.

### 1.2 Authentication Screen
Navigate to:
```
http://localhost:8080/login
```

```
+-------------------------------------------------------------+
|               SECURE LAND RECORD MANAGEMENT SYSTEM           |
|                     Government of Cadastral                 |
+-------------------------------------------------------------+
|                                                             |
|  [Username] : _________________________                     |
|  [Password] : _________________________                     |
|                                                             |
|  [ SIGN IN SECURELY ]                                       |
|                                                             |
|  ---------------------------------------------------------  |
|  Don't have an account?                                     |
|  [ Create Account (Public User) ]                           |
|                                                             |
|  Public Land Search (No Login Required)                     |
+-------------------------------------------------------------+
```

### 1.3 Citizen / Public User Registration (`/register`)
Citizens and external users who require an authenticated profile to browse and verify cadastral records can create a public account:
1. Click **Create Account (Public User)** on the sign-in screen.
2. Complete the required details:
   - **Full Legal Name** (e.g., Ramesh Kumar)
   - **Desired Username** (unique alphanumeric handle)
   - **Mobile Phone Number** (10 digits)
   - **Email Address** (official or personal email)
   - **Password & Password Confirmation** (minimum 8 characters)
3. Click **Create Citizen Account**.
4. The system validates the inputs, hashes the password via BCrypt, assigns `ROLE_PUBLIC_USER`, and registers an immutable audit event.
5. The citizen is redirected to `/login` to sign in. Government officer accounts (Land Officer, Approving Officer, Super Admin) are strictly provisioned by the Administrator.

> [!IMPORTANT]
> **Account Lockout Policy:** Entering an incorrect password 5 consecutive times will immediately lock your account for security. If locked, you must contact a Super Admin to reset your credentials.

---

## 2. Super Admin Guide

As a **Super Admin**, you have complete administrative authority over system personnel, operational parameters, audit trails, and global telemetry.

### 2.1 Executive Dashboard (`/admin/dashboard`)
Upon signing in, you are greeted with the Executive Administration Dashboard:
1. **Key Performance Indicators (KPIs):**
   - Total Registered Land Parcels
   - Total Registered Landowners
   - Active System Users
   - Pending Transfer Requests
   - Approved Transfers
   - Rejected Transfers
2. **Interactive Chart.js Visualizations:**
   - **Monthly Registration Trends:** Line chart visualizing registrations over the past 6 months.
   - **Land Type Distribution:** Doughnut chart breaking down residential, commercial, agricultural, industrial, and government parcels.
   - **Parcels by District:** Bar chart displaying geographic land distribution.
3. **Recent Activity Tables:** View the 5 most recent land registrations and transfer submissions with one-click navigation.

### 2.2 User & Role Management (`/admin/users`)
To provision, inspect, or manage authorized system personnel:
1. Click **User Management** in the left sidebar.
2. **Provision New User:**
   - Click the blue **Provision New User** button (`/admin/users/create`).
   - Enter Username (alphanumeric), Full Name, Official Email, Phone Number, and Temporary Password (minimum 8 characters).
   - Select the Assigned Role: `ROLE_SUPER_ADMIN`, `ROLE_LAND_OFFICER`, `ROLE_APPROVING_OFFICER`, or `ROLE_PUBLIC_USER`.
   - Toggle Account Active status.
   - Click **Create Account**. The action is recorded in the immutable audit log.
3. **Edit User Parameters:** Click the pencil icon on any user row to modify their name, email, phone, or delegated role.
4. **Deactivate User:** Click the red person icon to immediately deactivate an officer. Inactive users are instantly blocked from accessing the system.
5. **Reset User Password:** Click the key icon on any user row, enter a new password (min. 8 characters), and confirm. This resets their credentials and unlocks any locked accounts.

### 2.3 Audit Trail & Tamper-Evident Security Logs (`/admin/audit-logs`)
To monitor system security and forensic event logs:
1. Click **Audit Logs** in the left sidebar.
2. **Filter Events:** Filter by Action (e.g. `TRANSFER_APPROVED`, `DOCUMENT_UPLOADED`), Entity Type, Username, or Date Range.
3. **Inspect Tamper-Evident SHA-256 Hashes:** Monospace badges display the beginning of each cryptographic event hash. Hover over the badge to inspect the full 64-character hash.
4. **Inspect State Transitions (Diffs):** Click the eye icon next to any log entry to view the modal containing the exact previous state vs new state JSON transition.

### 2.4 Controlled Parcel Deactivation (`/land/view/{id}`)
Super Admins possess the exclusive privilege to deactivate a land record:
1. Open the parcel details page (`/land/view/{landId}`).
2. Click the red **Deactivate Record** button in the header.
3. Enter a mandatory justification statement explaining the statutory or legal grounds for deactivation.
4. Confirm deactivation. The record status transitions to `DEACTIVATED`, citizen search is disabled, and an audit event is registered.

---

## 3. Land Officer Guide

As a **Land Officer**, you are responsible for cadastral parcel registrations, maintaining permitted descriptive metadata, attaching verified legal deeds, and submitting ownership transfer requests.

### 3.1 Land Officer Dashboard (`/officer/dashboard`)
Displays operational shortcuts and your personal productivity:
- Quick Action buttons: Register Land, Search Lands, New Transfer, Upload Documents.
- Personal KPI counters: Parcels registered by you, transfers submitted by you, and system-wide totals.
- Table of your recently registered land parcels.

### 3.2 Registering a New Land Parcel (`/land/register`)
1. Click **Register Land** in the sidebar.
2. **Cadastral & Parcel Details:**
   - Survey Number and Subdivision Number (validated against duplicate entries in the same locality).
   - Land Type: Agricultural, Residential, Commercial, Industrial, Institutional, Forest, or Government.
   - Total Area and Area Unit (Acres, Hectares, Sq. Yards, Sq. Feet, Guntas, Cents).
   - Property Description: Physical boundaries and landmark descriptions.
   - Administrative Jurisdiction: Village, Mandal, District, State, and Postal PIN Code.
3. **Current Owner Information:**
   - Owner Full Name and Guardian / Parent Name.
   - Contact Mobile Number and Email Address.
   - Residential Address.
   - Identification Document Type (Aadhaar, PAN, Voter ID, Passport) and ID Number. *(Note: The system automatically masks all but the trailing 4 digits on persistence).*
4. **Supporting Legal Deed Document:**
   - Upload verified PDF, JPEG, or PNG title deed proof (max 10MB).
5. Click **Submit Land Registration**.
6. On success, the system presents the official **Land Registration Certificate** displaying your newly allocated permanent Land ID (`LR-YYYY-XXXXX`) and cryptographic document checksum.

### 3.3 Initiating an Ownership Transfer Request (`/transfers/create`)
When a parcel is legally sold, gifted, or partitioned:
1. Click **New Transfer** in the sidebar.
2. Select or enter the existing Land ID (e.g. `LR-2024-00101`).
3. The system automatically retrieves and verifies the existing title owner.
4. Enter the Proposed New Owner's information (Full Name, Guardian, Contact Number, Email, Address, Identification Type & Number).
5. Enter the formal Transfer Justification Reason (e.g. "Sale Deed No. 4521/2026 registered at SRO Madhapur").
6. Upload the signed transfer deed document proof.
7. Click **Submit Transfer Request**. The system generates a tracking number (`TR-YYYY-XXXXX`) and places the parcel in `PENDING` transfer status awaiting Approving Officer evaluation.

---

## 4. Approving Officer Guide

As an **Approving Officer**, you hold statutory legal responsibility for evaluating ownership transfer requests.

### 4.1 Approving Officer Dashboard (`/approvals/dashboard`)
Displays:
- **Pending Approvals Queue Size** (highlighted warning badge).
- Total historical approvals and rejections.
- Real-time queue table showing pending requests with direct **Review & Decide** buttons.

### 4.2 Reviewing and Authorizing a Transfer (`/transfers/review/{id}`)
1. Click **Pending Approvals** in the sidebar or click **Review & Decide** from the dashboard.
2. **Inspect the Transfer Dossier:**
   - Cadastral Parcel Details: Land ID, Survey Number, Location, Area, Land Type.
   - Current Title Owner vs Proposed New Title Owner side-by-side comparison.
   - Submitting Land Officer credentials and submission timestamp.
   - Supporting Legal Documents: Click download links to verify uploaded sale deeds and identity proofs.
3. **Decision Gate:**
   - **To Approve Title Deed Transfer:**
     - Enter Statutory Approval Remarks (e.g. "Verified registered sale deed and identity proofs against registry archives. Transfer authorized.").
     - Click **Authorize Transfer**.
     - *The system atomically re-assigns legal parcel ownership to the new owner, updates the parcel's history ledger with a SHA-256 hash, and logs the decision.*
   - **To Reject Transfer:**
     - Enter a mandatory rejection reason explaining the legal deficiency or discrepancy.
     - Click **Reject Request**.
     - *The transfer status changes to `REJECTED`, the existing owner remains 100% unchanged, and the rejection reason is preserved.*

> [!NOTE]
> **Self-Approval Prevention Rule:** If you were the Land Officer who originally submitted a transfer request, the system strictly forbids you from approving or rejecting that same request. Another independent Approving Officer must review it.

---

## 5. Public / Citizen User Guide

Citizens and external users can search and verify land parcels without logging into the restricted administrative portal.

### 5.1 Public Land Search (`/public/search`)
1. Navigate to: [http://localhost:8080/public/search](http://localhost:8080/public/search)
2. Enter a search query:
   - Search by Unique Land ID (e.g. `LR-2024-00101`).
   - Search by Cadastral Survey Number (e.g. `142/2A`).
   - Filter by District.
3. Click **Search Land Records**.

### 5.2 Public Record Verification (`/public/view/{id}`)
- Click **View Public Details** on any search result.
- Displays non-sensitive cadastral information: Land ID, Survey Number, Subdivision, Village, Mandal, District, Land Type, Total Area, and Current Registration Status.
- Private owner contact details, identity proofs, and administrative audit histories are suppressed to preserve citizen privacy.

---

## 6. Reports & Data Exports Guide (`/reports`)

Available to Super Admins, Land Officers, and Approving Officers:
1. Click **Reports** in the left sidebar.
2. Select your desired Report Type:
   - **Land Registrations Report**
   - **Ownership Transfers Report**
   - **Officer System Activity Report**
   - **District-wise Land Distribution Summary**
3. Apply filter criteria: Start Date, End Date, District, Land Type, or Status.
4. Click **Filter** to generate the dynamic table.
5. **Exporting Data:**
   - Click **Export CSV** to stream a comma-separated values file compatible with Microsoft Excel and Google Sheets.
   - Click **Export PDF** to generate an official, print-ready PDF document complete with government header, metadata, alternating colored tables, and verification footer.
   - Click **Print** to open the browser print dialog; navigation sidebars and filter bars are automatically stripped for clean paper output.

---

## 7. Frequently Asked Questions (FAQ) & Troubleshooting

| Issue / Question | Solution |
|---|---|
| **Login fails with "Invalid username or password"** | Verify your credentials. Demo passwords are case-sensitive: `Admin@12345` or `Password@123`. |
| **Account shows "Account is locked"** | 5 failed attempts triggered the lockout safeguard. Contact a Super Admin to reset your password via the User Management interface. |
| **"Self-approval is forbidden" error during transfer review** | By design, an officer cannot approve their own transfer submission. Have an independent Approving Officer sign in to complete the review. |
| **"Duplicate land record detected" on registration** | A land parcel with the same Survey Number, Subdivision, Village, Mandal, and District already exists in the registry. |
| **File upload fails with "File size exceeds 10MB"** | Upload documents smaller than 10MB in PDF, PNG, or JPEG format. |
