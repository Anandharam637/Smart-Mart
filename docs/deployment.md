# Smart Supermarket System — Deployment & Setup Guide

## 1. Prerequisites & Environment

- **Java Development Kit (JDK)**: JDK 21+ or JDK 25 LTS
- **Build Tool**: Apache Maven 3.9+
- **Database**: MySQL 8.0+ Community Server
- **Web / App Server**: Apache Tomcat 10.1+ (Jakarta EE 10) OR Standalone Spring Boot
- **Node.js**: Node.js v20+ LTS & npm 10+

---

## 2. Database Initialization (MySQL 8.0)

1. Connect to your MySQL 8 instance:
   ```bash
   mysql -u root -p
   ```
2. Execute the database initialization scripts located in `database/`:
   ```sql
   source /path/to/supermarket/database/schema.sql;
   source /path/to/supermarket/database/data.sql;
   ```
3. Verify table counts:
   ```sql
   USE smart_supermarket;
   SELECT COUNT(*) FROM products;    -- 34 items
   SELECT COUNT(*) FROM shelf_slots; -- 66 slots
   SELECT COUNT(*) FROM users;       -- 3 seed accounts
   ```

---

## 3. Backend Deployment

### Option A: Standalone Spring Boot Application
1. Navigate to `backend/`:
   ```bash
   cd backend
   ```
2. Run directly via Maven:
   ```bash
   mvn spring-boot:run
   ```
   Or run the packaged `.war`:
   ```bash
   java -jar target/smart-supermarket.war
   ```
3. The backend REST API will be active at `http://localhost:8080`.

### Option B: Apache Tomcat 10.1 Deployment
1. Build the production WAR package:
   ```bash
   mvn clean package -DskipTests
   ```
2. Copy `backend/target/smart-supermarket.war` to Tomcat's `webapps` directory:
   ```bash
   cp backend/target/smart-supermarket.war /opt/tomcat/webapps/ROOT.war
   ```
3. Start or restart Apache Tomcat 10.1:
   ```bash
   bin/startup.sh   # On Linux / macOS
   bin/startup.bat  # On Windows
   ```

---

## 4. Frontend Deployment

1. Navigate to `frontend/`:
   ```bash
   cd frontend
   ```
2. Install npm dependencies:
   ```bash
   npm install
   ```
3. Development mode with hot-reloading:
   ```bash
   npm run dev
   ```
   Access the frontend at `http://localhost:3000`.

4. Production Build:
   ```bash
   npm run build
   ```
   Serve the resulting `dist/` directory via Nginx, Apache HTTP Server, or embed into Spring Boot's `src/main/resources/static/`.

---

## 5. Seed User Credentials

| Username | Password | Role | Description |
| :--- | :--- | :--- | :--- |
| `admin` | `admin123` | `ROLE_ADMIN` | Full administrative control, user management, audit logs, settings |
| `manager` | `manager123` | `ROLE_MANAGER` | Store floor manager, arrangement generator, drag & drop, report exports |
| `staff` | `staff123` | `ROLE_STAFF` | Floor staff associate, barcode & QR scanner, catalog browser |
