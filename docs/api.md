# Smart Supermarket System — REST API Specification

All REST endpoints accept and produce `application/json` unless otherwise specified for binary report streams. Authentication is performed via standard HTTP `Authorization: Bearer <jwt_token>` header.

Swagger / OpenAPI 3.0 interactive documentation is accessible at:
- **UI**: `http://localhost:8080/swagger-ui.html`
- **JSON Spec**: `http://localhost:8080/v3/api-docs`

---

## 1. Authentication Endpoints

### 1.1. Login
- **Endpoint**: `POST /api/auth/login`
- **Public Access**: Yes
- **Request Body**:
```json
{
  "username": "admin",
  "password": "admin123"
}
```
- **Response `200 OK`**:
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "id": 1,
    "username": "admin",
    "email": "admin@supermarket.com",
    "fullName": "System Administrator",
    "role": "ADMIN"
  }
}
```

### 1.2. Get Current Authenticated Profile
- **Endpoint**: `GET /api/auth/me`
- **Roles**: `STAFF`, `MANAGER`, `ADMIN`

---

## 2. Product Inventory Endpoints

### 2.1. Get Paginated & Filtered Products
- **Endpoint**: `GET /api/products`
- **Query Parameters**:
  - `keyword`: String search across product name, barcode, and brand
  - `categoryId`: Long category filter
  - `lowStock`: Boolean (`true` filters stock <= threshold)
  - `expiringSoon`: Boolean (`true` filters expiry <= threshold)
  - `page`: Integer (default 0)
  - `size`: Integer (default 10)
  - `sortBy`: String (`id`, `productName`, `sellingPrice`, `popularityScore`)
  - `sortDir`: String (`asc`, `desc`)

### 2.2. Create Product
- **Endpoint**: `POST /api/products`
- **Roles**: `MANAGER`, `ADMIN`
- **Request Body**:
```json
{
  "barcode": "890101",
  "qrCode": "QR-890101",
  "productName": "Farm Fresh Whole Milk 1L",
  "categoryId": 1,
  "brand": "Dairy Pure",
  "costPrice": 2.20,
  "sellingPrice": 3.49,
  "stockQuantity": 45,
  "popularityScore": 95.0,
  "categoryPriority": 90,
  "expiryDate": "2026-09-08",
  "imageUrl": "https://images.unsplash.com/photo-1550583724-b2692b85b150?w=200"
}
```

### 2.3. Update Product
- **Endpoint**: `PUT /api/products/{id}`
- **Roles**: `MANAGER`, `ADMIN`

### 2.4. Deactivate Product
- **Endpoint**: `DELETE /api/products/{id}`
- **Roles**: `MANAGER`, `ADMIN`

---

## 3. Shelves & Bays Endpoints

### 3.1. Get All Shelves with Slot States
- **Endpoint**: `GET /api/shelves`
- **Response**: Array of shelves with auto-scored slot coordinates and current product occupant details.

### 3.2. Create Shelf Bay
- **Endpoint**: `POST /api/shelves`
- **Roles**: `MANAGER`, `ADMIN`
- **Request Body**:
```json
{
  "shelfCode": "SH-A1",
  "shelfName": "Dairy & Cold Cooler Rack",
  "aisle": "Aisle A",
  "section": "Section 1 (Front)",
  "numberOfRows": 3,
  "numberOfColumns": 5,
  "width": 150.0,
  "height": 180.0
}
```

---

## 4. Smart Product Arrangement Engine

### 4.1. Execute Smart Placement Algorithm
- **Endpoint**: `POST /api/arrangements/generate`
- **Roles**: `MANAGER`, `ADMIN`
- **Request Body**:
```json
{
  "arrangementName": "Q3 Balanced Optimization Plan",
  "algorithmType": "WEIGHTED_PRIORITY",
  "popularityWeight": 35.0,
  "profitWeight": 25.0,
  "categoryWeight": 20.0,
  "demandWeight": 10.0,
  "expiryWeight": 10.0,
  "notes": "Automated run"
}
```

### 4.2. Get Active Plan
- **Endpoint**: `GET /api/arrangements/active`

### 4.3. Update Arrangement (Drag & Drop Manual Overrides)
- **Endpoint**: `PUT /api/arrangements/{id}`
- **Roles**: `MANAGER`, `ADMIN`
- **Request Body**:
```json
{
  "assignments": [
    { "slotId": 12, "productId": 4 },
    { "slotId": 13, "productId": 1 }
  ]
}
```

---

## 5. Barcode & QR Scanner Endpoints

### 5.1. Process Code Scan
- **Endpoint**: `POST /api/scanner/scan`
- **Request Body**:
```json
{
  "code": "890101",
  "scanType": "BARCODE"
}
```
- **Response**:
```json
{
  "success": true,
  "data": {
    "found": true,
    "productId": 1,
    "barcode": "890101",
    "productName": "Farm Fresh Whole Milk 1L",
    "currentSlotCode": "SH-A1-R2-C3",
    "recommendedSlotCode": "SH-A1-R2-C3",
    "recommendationReason": "Currently stationed at optimal slot SH-A1-R2-C3 matching priority score 89.2"
  }
}
```

---

## 6. Reports & Data Streaming Exports

### 6.1. Stream CSV Export
- **Endpoint**: `GET /api/reports/export/csv?reportType=INVENTORY`
- **Content-Type**: `text/csv`

### 6.2. Stream Apache POI Excel Export (.xlsx)
- **Endpoint**: `GET /api/reports/export/excel?reportType=INVENTORY`
- **Content-Type**: `application/vnd.openxmlformats-officedocument.spreadsheetml.sheet`

### 6.3. Stream OpenPDF Document Export (.pdf)
- **Endpoint**: `GET /api/reports/export/pdf?reportType=INVENTORY`
- **Content-Type**: `application/pdf`
