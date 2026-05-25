# PharmaSys v2 — Pharmacy Inventory & Management System

A full-stack pharmacy management system built with **Spring Boot** (backend REST API) and **Apache Wicket** (frontend), backed by **MySQL** with **Spring Security** authentication.

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Backend | Spring Boot 3.2, Spring Data JPA, Spring Security |
| Frontend | Apache Wicket 10, Spring Boot embedded Tomcat |
| Database | MySQL 8 (H2 in-memory for local dev) |
| ORM | Hibernate with auto DDL |
| Auth | Session-based, BCrypt password hashing |
| HTTP Client | Spring WebFlux WebClient |

---

## System Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                    Browser (port 8081)                       │
│                  Apache Wicket Frontend                      │
│  SignIn │ SignUp │ Dashboard │ Medicines │ Sales │ Suppliers  │
└──────────────────────┬──────────────────────────────────────┘
                       │ HTTP REST (WebClient + JSESSIONID cookie)
┌──────────────────────▼──────────────────────────────────────┐
│                Spring Boot Backend (port 8080)               │
│                                                              │
│  ┌─────────────┐  ┌──────────────┐  ┌───────────────────┐  │
│  │ Controllers │→ │   Services   │→ │  JPA Repositories │  │
│  │  /api/auth  │  │ MedicineService│ │  MedicineRepo     │  │
│  │  /api/medicines│ │ SaleService  │  │  SaleRepo         │  │
│  │  /api/sales │  │ UserService  │  │  UserRepo         │  │
│  │  /api/users │  │ ActivityLog  │  │  ActivityLogRepo  │  │
│  └─────────────┘  └──────────────┘  └───────────────────┘  │
│                                                              │
│  Spring Security — session auth, role-based endpoint guards  │
└──────────────────────┬──────────────────────────────────────┘
                       │ JDBC (HikariCP connection pool)
┌──────────────────────▼──────────────────────────────────────┐
│                     MySQL 8 Database                         │
│  app_user │ medicine │ category │ supplier │ sale │ sale_item│
│  activity_log                                                │
└─────────────────────────────────────────────────────────────┘
```

---

## User Flow

```
Open http://localhost:8081
        │
        ▼
  ┌─────────────┐     New user?     ┌──────────────┐
  │  Sign In    │ ─────────────────▶│  Sign Up     │
  │  Page       │                   │  Page        │
  └──────┬──────┘                   └──────┬───────┘
         │ Authenticated                   │ First user = ADMIN
         │                                 │ Others = PHARMACIST
         ▼                                 ▼
  ┌──────────────────────────────────────────────┐
  │                  Dashboard                    │
  │  Live stats │ Low stock │ Expiring │ Activity │
  └──────┬───────────────────────────────────────┘
         │
         ├── ADMIN & PHARMACIST ──────────────────────────┐
         │   ┌────────────┐  ┌────────┐                   │
         │   │ Medicines  │  │ Sales  │                   │
         │   │ List/Add/  │  │  POS   │                   │
         │   │ Edit/Delete│  │  Cart  │                   │
         │   └────────────┘  └───┬────┘                   │
         │                       │                        │
         │                       ▼                        │
         │               ┌──────────────┐                 │
         │               │ Payment Page │                 │
         │               │ Cash │ Card  │                 │
         │               │ Insurance    │                 │
         │               └──────────────┘                 │
         │                                                │
         └── ADMIN ONLY ──────────────────────────────────┘
             ┌───────────┐  ┌────────────┐  ┌───────┐
             │ Suppliers │  │ Categories │  │ Users │
             └───────────┘  └────────────┘  └───────┘
```

---

## Role-Based Access

| Page / Feature | Admin | Pharmacist |
|----------------|:-----:|:----------:|
| Dashboard (all stats + activity log) | ✓ | ✓ (no activity log) |
| Medicines — view, add, edit, delete | ✓ | ✓ |
| Sales & dispensing | ✓ | ✓ |
| Payment processing | ✓ | ✓ |
| Suppliers — add, delete | ✓ | ✗ |
| Categories — add, delete | ✓ | ✗ |
| User management | ✓ | ✗ |
| Activity log | ✓ | ✗ |

> **First account created is always Admin.** Subsequent accounts default to Pharmacist unless Admin selects otherwise.

---

## Prerequisites

| Tool | Version | Download |
|------|---------|----------|
| Java JDK | 17+ | https://adoptium.net |
| Maven | 3.9+ | https://maven.apache.org |
| MySQL | 8.0+ | https://dev.mysql.com/downloads |
| MySQL Workbench | Any | https://dev.mysql.com/downloads/workbench |

---

## Database Setup

**1. Create the database in MySQL Workbench:**

```sql
CREATE DATABASE pharmacydb CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'pharmacyuser'@'localhost' IDENTIFIED BY 'YourStrongPassword!';
GRANT ALL PRIVILEGES ON pharmacydb.* TO 'pharmacyuser'@'localhost';
FLUSH PRIVILEGES;
```

**2. Set environment variables in IntelliJ IDEA:**

Go to `Run → Edit Configurations → Environment variables` and add:

```
DB_URL=jdbc:mysql://localhost:3306/pharmacydb?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
DB_USERNAME=pharmacyuser
DB_PASSWORD=YourStrongPassword!
```

> Credentials live in environment variables — never hardcoded in files.

---

## How to Run

**Terminal 1 — Start the backend (port 8080):**
```bash
cd backend
mvn spring-boot:run
```

**Terminal 2 — Start the frontend (port 8081):**
```bash
cd frontend
mvn spring-boot:run
```

Open your browser: **http://localhost:8081**

On first run, Hibernate automatically creates all tables. The `data.sql` seeds categories, suppliers and medicines using `INSERT IGNORE` so restarts are safe.

---

## First-Time Setup

```
1. Go to http://localhost:8081
2. Click "Create account" on the sign-in page
3. Fill in your details — first account is automatically Admin
4. Sign in with your new credentials
5. Add more users from the Users page (Admin only)
```

---

## Pages & URLs

| URL | Access | Description |
|-----|--------|-------------|
| `/` | Public | Sign-in page (default landing) |
| `/signin` | Public | Sign in |
| `/signup` | Public | Create account |
| `/dashboard` | All roles | Live stats, alerts, recent sales, activity log |
| `/medicines` | All roles | Inventory list with live Ajax search |
| `/medicines/add` | All roles | Add medicine — dropdowns from DB |
| `/medicines/edit/{id}` | All roles | Edit medicine — pre-filled from DB |
| `/sales` | All roles | POS cart — select medicines, add to cart |
| `/payment` | All roles | Payment processing — cash, card, insurance |
| `/suppliers` | Admin only | Add and delete suppliers |
| `/categories` | Admin only | Add and delete categories |
| `/users` | Admin only | View all user accounts |

---

## What's Dynamic (nothing hardcoded)

- **Dashboard stats** — total medicines, low stock count, expiring soon, today's revenue and transaction count — all live DB queries
- **Low stock alerts** — medicines below 50 units, pulled fresh from DB
- **Expiring soon** — medicines expiring within 30 days from today's date
- **Recent sales** — last 10 sales from DB
- **Activity log** — every system action recorded and displayed live
- **Medicine form dropdowns** — category and supplier lists loaded from DB; add a new one and it appears immediately
- **Sales medicine selector** — shows live stock count next to each medicine name
- **Stock validation** — checkout blocked if quantity requested exceeds actual DB stock

---

## Activity Log — Actions Tracked

| Action | Triggered by |
|--------|-------------|
| `MEDICINE_ADDED` | Adding a new medicine |
| `MEDICINE_UPDATED` | Editing a medicine |
| `MEDICINE_DELETED` | Deleting a medicine |
| `SUPPLIER_ADDED` | Adding a supplier |
| `SUPPLIER_UPDATED` | Editing a supplier |
| `SUPPLIER_DELETED` | Deleting a supplier |
| `CATEGORY_ADDED` | Adding a category |
| `CATEGORY_DELETED` | Deleting a category |
| `SALE_PROCESSED` | Completing a sale |
| `STOCK_LOW` | Any medicine drops below 50 units |
| `USER_REGISTERED` | New account created |
| `SYSTEM_START` | Application initialised |

---

## REST API Reference

### Auth
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/signup` | Create account |
| POST | `/api/auth/signin` | Sign in |
| POST | `/api/auth/signout` | Sign out |
| GET | `/api/auth/me` | Current user info |

### Medicines
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/medicines` | All medicines |
| GET | `/api/medicines/{id}` | Single medicine |
| GET | `/api/medicines/search?name=` | Search by name |
| GET | `/api/medicines/low-stock?threshold=50` | Low stock items |
| GET | `/api/medicines/expiring-soon` | Expiring within 30 days |
| GET | `/api/medicines/stats` | Counts for dashboard |
| POST | `/api/medicines` | Add medicine |
| PUT | `/api/medicines/{id}` | Update medicine |
| DELETE | `/api/medicines/{id}` | Delete medicine |

### Sales
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/sales` | All sales |
| GET | `/api/sales/recent` | Last 10 sales |
| POST | `/api/sales` | Process sale (deducts stock) |
| GET | `/api/sales/stats` | Today's revenue and count |

### Suppliers & Categories
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/suppliers` | All suppliers |
| POST | `/api/suppliers` | Add supplier |
| DELETE | `/api/suppliers/{id}` | Delete supplier |
| GET | `/api/categories` | All categories |
| POST | `/api/categories` | Add category |
| DELETE | `/api/categories/{id}` | Delete category |

### Users (Admin only)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/users` | All users |
| DELETE | `/api/users/{id}` | Deactivate user |

---

## Security

- Passwords hashed with **BCrypt (strength 12)** — one-way, never stored as plain text
- Session-based authentication via Spring Security
- Role-based endpoint guards — PHARMACIST cannot access admin endpoints
- DB credentials stored in **environment variables**, not in source code
- CORS configured to allow only `localhost:8081`

---

## Project Structure

```
pharmacy-v2/
├── backend/                          ← Spring Boot REST API (port 8080)
│   └── src/main/java/com/pharmacy/
│       ├── entity/                   ← JPA entities
│       ├── repository/               ← Spring Data repositories
│       ├── service/                  ← Business logic + activity logging
│       ├── controller/               ← REST controllers
│       └── config/                   ← Security, CORS, Jackson
│
└── frontend/                         ← Apache Wicket UI (port 8081)
    └── src/main/java/com/pharmacy/wicket/
        ├── pages/                    ← Wicket page classes + HTML templates
        ├── panels/                   ← NavigationPanel
        ├── client/                   ← ApiClient (WebClient calls to backend)
        ├── dto/                      ← Data transfer objects
        └── PharmacySession.java      ← Custom Wicket session (stores role + cookie)
```

---

## Known Limitations & Future Improvements

- Suppliers and categories support add/delete but not edit — edit can be added following the same pattern as medicines
- Payment processing is for UI demonstration — no real payment gateway is integrated
- Reports page is not yet implemented — sales export and stock reports can be added
- No email notifications for low stock or expiry alerts — can be added with Spring Mail
- Single pharmacy only — multi-branch support would require a `branch` field on users and medicines