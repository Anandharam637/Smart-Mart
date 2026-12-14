# Smart Supermarket Product Arrangement System — Architecture Design Document

## 1. Executive Summary

The **Smart Supermarket Product Arrangement System** is an enterprise-grade full-stack web application designed to optimize retail shelf merchandising, customer product visibility, and store operations. The system couples a multi-factor algorithmic optimization engine with modern interactive 2D graphical shelf visualizations, real-time barcode/QR scanner integration, and real MySQL business report generation (CSV, Apache POI Excel, OpenPDF).

---

## 2. High-Level Architecture Diagram

```
+-----------------------------------------------------------------------------------+
|                                 CLIENT LAYER                                      |
|                                                                                   |
|  +-----------------------------------------------------------------------------+  |
|  |                 React 18 SPA (Vite + React Router + Axios)                  |  |
|  |  * Executive KPI Dashboard (Recharts Donut/Bar/Progress Visualizations)     |  |
|  |  * 2D Interactive Graphical Shelf Visualizer (HTML5 Drag & Drop Swapping)  |  |
|  |  * Barcode & QR Code Scanner (Live Browser Camera + USB Wedge Listener)     |  |
|  |  * Product Inventory & Category Priority Management (CRUD + Search)        |  |
|  |  * Multi-Format Report Hub (Live Data Preview + Streamed File Downloads)   |  |
|  |  * RBAC User Administration, Audit Trail & Global System Settings          |  |
|  +-----------------------------------------------------------------------------+  |
+------------------------------------------+----------------------------------------+
                                           | HTTP / HTTPS (REST API + JWT Bearer)
                                           v
+-----------------------------------------------------------------------------------+
|                             BACKEND APPLICATION LAYER                             |
|                                                                                   |
|  +-----------------------------------------------------------------------------+  |
|  |           Spring Boot 3.3.4 (Jakarta EE 10 / Tomcat 10.1 Compatible)        |  |
|  +-----------------------------------------------------------------------------+  |
|  | [1] Security & Auth: Spring Security, JWT Token Filter, BCrypt Password     |  |
|  | [2] REST Controllers: Auth, Product, Category, Shelf, Arrangement,          |  |
|  |                       Scanner, Dashboard, Report, User, Audit, Setting      |  |
|  | [3] Exception Handling: Centralized @RestControllerAdvice Global Handler    |  |
|  | [4] Business Service Layer: Transactional Service Beans (@Service)          |  |
|  | [5] Smart Arrangement Engine: Multi-Factor Scoring & Match Algorithm        |  |
|  | [6] Export Subsystem: Apache POI (.xlsx), OpenPDF (.pdf), RFC-4180 CSV      |  |
|  | [7] Persistence: Spring Data JPA + Hibernate 6.5 + HikariCP Connection Pool |  |
|  +-----------------------------------------------------------------------------+  |
+------------------------------------------+----------------------------------------+
                                           | JDBC Connection (Port 3307)
                                           v
+-----------------------------------------------------------------------------------+
|                                DATABASE LAYER                                     |
|                                                                                   |
|  +-----------------------------------------------------------------------------+  |
|  |               MySQL 8.0 Community Server (smart_supermarket DB)             |  |
|  |  * 34 Initialized Realistic Products across 8 Retail Categories             |  |
|  |  * 5 Shelves with 66 Auto-Scored Visibility Slots (Top, Eye-Level, Bottom)  |  |
|  |  * Roles (ROLE_ADMIN, ROLE_MANAGER, ROLE_STAFF) & BCrypt Users             |  |
|  |  * Historical Sales Velocity, Barcode Scans, Immutable Audit Logs, Settings |  |
|  +-----------------------------------------------------------------------------+  |
+-----------------------------------------------------------------------------------+
```

---

## 3. Layered Architectural Breakdown

### 3.1. Frontend Architecture
- **Framework**: React 18 with Vite bundling.
- **Routing**: `react-router-dom` v6 with protected route guards (`ProtectedRoute.jsx`) enforcing Role-Based Access Control (RBAC).
- **State & Context Management**:
  - `AuthContext`: Manages authenticated user session, JWT in `localStorage`, role queries (`isAdmin`, `isManager`, `isStaff`).
  - `NotificationContext`: Non-blocking global toast alerts (`showSuccess`, `showError`, `showWarning`, `showInfo`).
- **HTTP Client**: Axios with automatic request interceptors injecting `Authorization: Bearer <jwt>` and global 401 response interceptors.
- **Hardware Integration**:
  - `html5-qrcode` accessing device webcams for live QR and Barcode scanning.
  - Global `keydown` keyboard wedge listener supporting high-speed USB barcode guns.

### 3.2. Backend Architecture
- **Framework**: Spring Boot 3.3.4 using Java 21 / 25 bytecode.
- **Servlet Container**: Jakarta Servlet 6.0 (embedded Tomcat for standalone run, with `ServletInitializer` extending `SpringBootServletInitializer` producing `.war` for standalone Tomcat 10.1 deployment).
- **Security Chain**: Stateless JWT authentication with `JwtAuthenticationFilter` verifying `HMAC-SHA256` tokens.
- **Data Access**: Spring Data JPA repositories with native JPQL filtering, pagination (`PageRequest`), and transaction management (`@Transactional`).
- **Export Engine**:
  - **Apache POI 5.3.0** (`poi-ooxml`) creating structured `.xlsx` workbooks with custom header colors, bold fonts, borders, and auto-adjusted column widths.
  - **OpenPDF 2.0.3** generating landscape PDF reports with headers, metadata, tabular cell formatting, alternating row striping, and summary footers.

---

## 4. Role-Based Access Control (RBAC) Matrix

| Feature / Resource | ROLE_ADMIN | ROLE_MANAGER | ROLE_STAFF |
| :--- | :---: | :---: | :---: |
| View Dashboard & KPIs | Full Access | Full Access | Full Access |
| View Product Catalog & Shelves | Full Access | Full Access | Full Access |
| Barcode & QR Scanner | Full Access | Full Access | Full Access |
| Create / Edit / Delete Products | Full Access | Full Access | Read-Only |
| Create / Edit Categories & Priorities | Full Access | Full Access | Read-Only |
| Create / Edit Shelves & Bays | Full Access | Full Access | Read-Only |
| Execute Smart Arrangement Algorithm | Full Access | Full Access | View Active Plan |
| Drag & Drop Manual Override | Full Access | Full Access | Read-Only |
| Export Reports (CSV / Excel / PDF) | Full Access | Full Access | Restricted |
| Manage User Accounts & Roles | Full Access | Restricted | Restricted |
| View System Audit Trail Logs | Full Access | Restricted | Restricted |
| Modify System Configuration / Settings | Full Access | Restricted | Restricted |

---

## 5. Security & Authentication Flow

1. User submits credentials (`POST /api/auth/login`).
2. Spring Security `AuthenticationManager` authenticates against `CustomUserDetailsService` with BCrypt password hash comparison.
3. `JwtTokenProvider` issues a signed JWT token containing subject username and expiration timestamp.
4. Client stores the token in secure browser storage and attaches it to subsequent HTTP requests (`Authorization: Bearer <token>`).
5. `JwtAuthenticationFilter` intercepts requests, validates the signature, extracts user roles, and populates `SecurityContextHolder`.
6. Controllers enforce security constraints using `@PreAuthorize("hasRole(...)")` annotations.
