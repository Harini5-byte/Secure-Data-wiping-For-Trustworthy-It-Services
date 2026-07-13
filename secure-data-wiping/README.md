# Secure Data Wiping for Trustworthy IT Systems

A full-stack IT Asset Sanitization (ITAD) management platform: register devices, submit
data-wiping jobs against recognized sanitization standards, execute and hash-verify the
erasure, route completed jobs through independent auditor verification, anchor every
verified result in a tamper-evident hash-chained ledger, and issue downloadable
Certificates of Data Erasure.

> **Scope note on the wipe engine:** the backend performs a *real* multi-pass overwrite
> (NIST SP 800-88 / DoD 5220.22-M style pass patterns) against a demo payload file inside
> a sandboxed working directory that the application creates and owns
> (`app.wipe.storage-root`, default `./wipe-sandbox`). It never touches raw disks or
> arbitrary paths. This mirrors how real ITAD platforms are architected: a physical
> wiping agent/appliance does the low-level device overwrite, and a central web
> application (this one) tracks the job, verifies the result, and produces the audit
> trail and certificate.

## Tech Stack

| Layer     | Technology |
|-----------|------------|
| Frontend  | React 18, Vite, React Router, Axios, Bootstrap 5, Recharts |
| Backend   | Java 17, Spring Boot 3, Spring Security, Spring Data JPA, JWT (jjwt), Maven |
| Database  | MySQL 8 |
| PDF       | OpenHTMLtoPDF |

## Project Structure

```
secure-data-wiping/
├── backend/                    Spring Boot application (Maven)
│   └── src/main/java/com/svbec/wiping/
│       ├── controller/         REST endpoints
│       ├── service / service/impl   Business logic
│       ├── repository/         Spring Data JPA repositories
│       ├── entity/             JPA entities + enums
│       ├── dto/                Request/response DTOs
│       ├── security/           JWT filter, UserDetails, JwtUtil
│       ├── config/             Spring Security config
│       ├── exception/          Global exception handling
│       └── util/               SHA-256 hashing + the sandboxed wipe engine
└── frontend/                   React (Vite) application
    └── src/
        ├── pages/               Login, Register, dashboards, devices, wipe jobs,
        │                        verification queue, certificates, reports
        ├── components/          Layout, Navbar, Sidebar, StatCard, etc.
        ├── services/            Axios API clients (one per module)
        ├── context/             AuthContext (JWT + user in localStorage)
        └── routes/              ProtectedRoute (role-based guarding)
```

## Roles

| Role | Capabilities |
|---|---|
| **ADMIN** | Manage/approve everything, view all devices/jobs/certificates, dashboards, reports |
| **AUDITOR** | Review completed wipe jobs, approve/reject with remarks, download certificates |
| **TECHNICIAN** | Register devices, submit wipe jobs, execute the wipe, track status |

## Database Schema

Tables (auto-created by Hibernate `ddl-auto: update` on first run):

- `users` — id, username, email, password (BCrypt), full_name, role, enabled, created_date
- `devices` — id, serial_number, device_type, manufacturer, model, capacity_gb, location, asset_owner, status, registered_by, created_date
- `wipe_jobs` — id, device_id, requested_by, wipe_standard, status, passes_completed, target_path, pre_wipe_hash, post_wipe_hash, supporting_notes, start_time, end_time, created_date
- `verification_logs` — id, wipe_job_id (1:1), verified_by, decision, remarks, verified_date
- `secure_transactions` — transaction_id, wipe_job_id (1:1), previous_hash, hash_value, timestamp
- `certificates` — id, certificate_number, wipe_job_id (1:1), issue_date, pdf_path

Relationships: one User → many Devices/WipeJobs; one Device → many WipeJobs;
one WipeJob → one VerificationLog → one SecureTransaction → one Certificate.

## Setup Instructions

### Prerequisites
- Java 17+, Maven 3.8+
- Node.js 18+, npm
- MySQL 8 running locally

### 1. Database
```sql
CREATE DATABASE secure_data_wiping;
```
The app also auto-creates the DB (`createDatabaseIfNotExist=true`) if MySQL user
permissions allow it, and seeds demo accounts/devices via `data.sql` on first boot.

Update credentials in `backend/src/main/resources/application.yml` if not using
`root`/`root`:
```yaml
spring:
  datasource:
    username: root
    password: root
```

### 2. Backend
```bash
cd backend
mvn spring-boot:run
```
Runs on `http://localhost:8080`.

### 3. Frontend
```bash
cd frontend
npm install
npm run dev
```
Runs on `http://localhost:5173` and talks to the backend via `VITE_API_BASE_URL`
in `frontend/.env` (defaults to `http://localhost:8080/api`).

### Demo accounts (seeded, password for all: `Password123`)
| Username | Role |
|---|---|
| `admin` | ADMIN |
| `auditor1` | AUDITOR |
| `tech1` | TECHNICIAN |

### Typical workflow to try end-to-end
1. Log in as `tech1` → **Devices** → Register a device (or use a seeded one).
2. **Wipe Jobs** → Submit a job against that device, choose a standard.
3. Click **Execute Wipe** on the PENDING job → engine overwrites the sandboxed
   demo payload and marks the job COMPLETED with pre/post hashes.
4. Log out, log in as `auditor1` → **Verification Queue** → Approve or Reject.
5. On approval the app writes a hash-chained `secure_transactions` entry and
   issues a certificate.
6. **Certificates** → Download the PDF Certificate of Data Erasure.
7. Log in as `admin` to see aggregate dashboards and **Reports**.

## API Documentation

Base URL: `http://localhost:8080/api`. All endpoints except `/auth/**` require
`Authorization: Bearer <jwt>`.

### Auth
| Method | Endpoint | Access | Body |
|---|---|---|---|
| POST | `/auth/register` | public | `{username, email, password, fullName, role}` |
| POST | `/auth/login` | public | `{username, password}` → `{token, username, role, userId}` |

### Devices
| Method | Endpoint | Access |
|---|---|---|
| GET | `/devices?search=` | any authenticated user |
| GET | `/devices/{id}` | any authenticated user |
| POST | `/devices` | ADMIN, TECHNICIAN |
| PUT | `/devices/{id}` | ADMIN, TECHNICIAN |
| DELETE | `/devices/{id}` | ADMIN |

### Wipe Jobs
| Method | Endpoint | Access |
|---|---|---|
| POST | `/wipe-jobs` | ADMIN, TECHNICIAN — submit a job (PENDING) |
| POST | `/wipe-jobs/{id}/execute` | ADMIN, TECHNICIAN — runs the wipe engine, → COMPLETED |
| GET | `/wipe-jobs?status=` | any authenticated user |
| GET | `/wipe-jobs/mine` | any authenticated user |
| GET | `/wipe-jobs/{id}` | any authenticated user |

### Verification
| Method | Endpoint | Access |
|---|---|---|
| GET | `/verification/queue` | AUDITOR — lists COMPLETED jobs |
| PUT | `/verification/{jobId}` | AUDITOR — `{decision: APPROVED\|REJECTED, remarks}` |

### Certificates
| Method | Endpoint | Access |
|---|---|---|
| GET | `/certificates` | any authenticated user |
| GET | `/certificates/job/{jobId}` | any authenticated user |
| GET | `/certificates/{id}/pdf` | any authenticated user — downloads the PDF |

### Dashboard
| Method | Endpoint | Access |
|---|---|---|
| GET | `/dashboard/summary` | any authenticated user — response shape depends on role |

## Notes on the security model

- Passwords are hashed with BCrypt (Spring Security's `BCryptPasswordEncoder`).
- JWT is signed HS256, 24h expiry by default (`app.jwt.expiration-ms`).
- Method-level `@PreAuthorize` enforces role checks per endpoint in addition to
  the URL-pattern rules in `SecurityConfig`.
- The **secure_transactions** ledger hash-chains each verified job's record hash
  together with the previous entry's hash (`SHA-256(payload + previousHash)`), so
  altering any historical record invalidates every hash computed after it —
  a simplified, legitimate tamper-evidence mechanism (not a distributed
  blockchain network).

## Testing with Postman

Import the base URL as an environment variable `{{baseUrl}} = http://localhost:8080/api`.
Typical sequence: `POST /auth/login` → copy `token` → set `Authorization: Bearer {{token}}`
on subsequent requests → exercise devices → wipe-jobs → execute → verification → certificates.
