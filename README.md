# 🛒 Smart Supermarket Product Arrangement System

An enterprise-grade, production-style full-stack retail management web application that utilizes multi-factor optimization algorithms, interactive 2D graphical shelf visualizations, real-time barcode/QR scanner integration, and automated multi-format business reporting (CSV, Apache POI Excel `.xlsx`, OpenPDF).

---

## 🌟 Key Features

1. **Intelligent Shelf Arrangement Engine**:
   - Multi-factor scoring model: **Priority Score = (Popularity × 0.35) + (Profit Margin × 0.25) + (Category Priority × 0.20) + (Stock Demand × 0.10) + (Expiry Urgency × 0.10)**.
   - Assignment matching model: **Assignment Score = (Product Priority × 0.70) + (Shelf Slot Visibility × 0.30)**.
   - Presets: *Weighted Priority*, *Profit-Driven Focus*, *Popularity Velocity*, *Category Clustered*, *Expiry-Urgent Clearance*.
   - Transparent explainability drawer displaying the formula breakdown and justification for each placed item.

2. **2D Interactive Graphical Shelf Visualizer**:
   - Real-time 2D grid matrix mapping aisles, bays, tiers (Top, Prime Eye-Level, Bottom), and slot positions.
   - HTML5 drag-and-drop support allowing store managers to manually swap product positions with persistent database overrides.

3. **Barcode & QR Code Scanning System**:
   - Live browser camera scanning via `html5-qrcode`.
   - Global keyboard wedge auto-listener supporting high-speed hardware USB barcode scanning guns.
   - Instant product identification with current vs. recommended shelf placement guidance.

4. **Executive Dashboard & Analytics**:
   - Real-time KPIs: inventory counts, slot utilization %, low stock warnings, expiring soon alerts, high-priority counts.
   - Interactive charts powered by Recharts (Category Donut, Top 5 Popular Bar Chart, Top 5 Profitable Bar Chart, Shelf Bay Occupancy Progress Bars).

5. **Multi-Format Reports & Streaming Exports**:
   - Real database-driven document generation (Product Inventory, Shelf Utilization, Arrangement Plans, Sales Performance, Expiry Urgency, Audit Logs).
   - Real streaming exports in **RFC-4180 CSV**, **Apache POI Excel (.xlsx)** with formatted headers/borders/widths, and **OpenPDF (.pdf)** with styled tables and headers.

6. **Role-Based Access Control (RBAC) & Security**:
   - Stateless JWT Authentication with BCrypt password hashing.
   - Roles: `ROLE_ADMIN`, `ROLE_MANAGER`, `ROLE_STAFF`.
   - Immutable audit logging tracking all administrative, arrangement, scanning, and authentication events.

---

## 🏗️ Technology Stack

| Layer | Technologies |
| :--- | :--- |
| **Frontend** | React 18, Vite, React Router v6, Axios, Recharts, Lucide React, HTML5-QRCode, Canvas-Confetti, Vanilla CSS Design System |
| **Backend** | Java 21/25, Spring Boot 3.3.4, Spring Web REST API, Spring Data JPA, Spring Security, Jakarta Validation, Maven, Tomcat 10.1 (`.war`) |
| **Database** | MySQL 8.0 Community Server (port `3307`, database `smart_supermarket`) |
| **Export Engines** | Apache POI 5.3.0 (`poi-ooxml`), OpenPDF 2.0.3, OpenCSV / RFC-4180 |

---

## 🚀 Quick Start Guide

### 1. Database Setup
Ensure MySQL 8.0 is running on port `3307` and initialize the schema and seed data:
```bash
mysql -u root -p -P 3307 < database/schema.sql
mysql -u root -p -P 3307 < database/data.sql
```

### 2. Run Backend
```bash
cd backend
mvn spring-boot:run
```
*The REST API will be active at `http://localhost:8080` with Swagger UI at `http://localhost:8080/swagger-ui.html`.*

### 3. Run Frontend
```bash
cd frontend
npm install
npm run dev
```
*The web dashboard will be active at `http://localhost:3000`.*

---

## 🔑 Default Login Profiles

| Role | Username | Password | Access Capabilities |
| :--- | :--- | :--- | :--- |
| **Administrator** | `admin` | `admin123` | Full access: user management, audit logs, system settings, arrangement, reports |
| **Store Manager** | `manager` | `manager123` | Operational access: product CRUD, shelf configuration, arrangement algorithm, exports |
| **Floor Staff** | `staff` | `staff123` | Floor access: catalog browsing, shelf viewing, live barcode/QR scanner |

---

## 📁 Repository Structure

```
smart-supermarket/
├── database/
│   ├── schema.sql              # MySQL 8 DDL tables, constraints, foreign keys, indexes
│   └── data.sql                # 34 products, 8 categories, 5 shelves (66 slots), users, audits
├── backend/
│   ├── pom.xml                 # Maven POM with Spring Boot 3.3.4, POI, OpenPDF, JJWT
│   ├── src/main/java/com/smartsupermarket/
│   │   ├── algorithm/          # Scoring engine, weights, explanation generator
│   │   ├── config/             # Security, CORS, OpenAPI, DataInitializer
│   │   ├── controller/         # REST Controllers (Auth, Product, Shelf, Arrangement, Report, etc.)
│   │   ├── dto/                # Request & Response DTOs
│   │   ├── entity/             # JPA Entities (Product, Shelf, Slot, Arrangement, User, etc.)
│   │   ├── exception/          # Custom exceptions & Centralized @RestControllerAdvice
│   │   ├── repository/         # Spring Data JPA Repositories
│   │   ├── security/           # JWT Token Provider, UserDetailsService, Auth Filter
│   │   └── service/            # Business & Export Services (CSV, POI Excel, OpenPDF)
│   └── src/main/resources/
│       └── application.properties # DB connection, JWT secrets, CORS settings
├── frontend/
│   ├── package.json            # React 18, Vite, React Router, Recharts, Lucide
│   ├── vite.config.js          # Port 3000 with /api proxy to 8080
│   ├── src/
│   │   ├── components/         # Navbar, Sidebar, ProtectedRoute, ShelfVisualizer, Modals
│   │   ├── context/            # AuthContext (RBAC), NotificationContext (Toasts)
│   │   ├── pages/              # Login, Dashboard, Products, Shelves, Arrangement, Scanner, Reports
│   │   ├── services/           # Axios API services
│   │   └── styles/             # Vanilla CSS design system & shelf visualizer styles
└── docs/
    ├── architecture.md         # System design & layered architecture diagram
    ├── database.md             # Schema data dictionary & relational models
    ├── api.md                  # REST API endpoints specification & examples
    ├── algorithm.md            # Mathematical formulation & placement algorithms
    ├── deployment.md           # Tomcat 10.1 & standalone deployment guide
    └── testing.md              # Automated JUnit 5 & verification guide
```

---

## 📜 Documentation Index
- [Architecture & Layered Design](file:///d:/supermarket/docs/architecture.md)
- [Database Schema & Data Dictionary](file:///d:/supermarket/docs/database.md)
- [REST API Documentation](file:///d:/supermarket/docs/api.md)
- [Product Arrangement Algorithm](file:///d:/supermarket/docs/algorithm.md)
- [Deployment Guide (Tomcat 10.1 & Spring Boot)](file:///d:/supermarket/docs/deployment.md)
- [Testing & Verification Guide](file:///d:/supermarket/docs/testing.md)
