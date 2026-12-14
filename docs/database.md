# Smart Supermarket System — Database Schema & Data Dictionary

## 1. Database Specifications

- **Database Engine**: MySQL 8.0 Community Server
- **Port**: `3307`
- **Default Database Name**: `smart_supermarket`
- **Character Set / Collation**: `utf8mb4` / `utf8mb4_unicode_ci`
- **Connection URL**: `jdbc:mysql://127.0.0.1:3307/smart_supermarket?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`

---

## 2. Entity Relational Model & Tables

```
+---------------+        +------------------+        +--------------------+
|     roles     | 1    N |      users       | 1    N |     audit_logs     |
|---------------+--------+------------------+--------+--------------------|
| id            |        | id               |        | id                 |
| role_name     |        | username         |        | user_id (FK)       |
| description   |        | email            |        | username           |
+---------------+        | password (BCrypt)|        | action             |
                         | full_name        |        | entity_type        |
                         | role_id (FK)     |        | entity_id          |
                         | active           |        | description        |
                         +------------------+        | ip_address         |
                                  |                  | timestamp          |
                                  |                  +--------------------+
                                  | 1
                                  | N
+--------------------+   +------------------+        +--------------------+
|     categories     |   |   arrangements   | 1    N | arrangement_items  |
|--------------------|   |------------------+--------+--------------------|
| id                 |   | id               |        | id                 |
| category_name      |   | arrangement_name |        | arrangement_id (FK)|
| priority (1-100)   |   | created_by (FK)  |        | product_id (FK)    |
| description        |   | status           |        | shelf_id (FK)      |
| color_code         |   | algorithm_type   |        | slot_id (FK)       |
| icon               |   | popularity_weight|        | priority_score     |
| active             |   | profit_weight    |        | slot_vis_score     |
+--------------------+   | category_weight  |        | assignment_score   |
          | 1            | demand_weight    |        | position_index     |
          |              | expiry_weight    |        | placement_reason   |
          | N            | notes            |        +--------------------+
+--------------------+   +------------------+
|      products      |            |
|--------------------|            |
| id                 |            |
| barcode (UNIQUE)   |            |
| qr_code            |            |
| product_name       |            |
| category_id (FK)   |            |
| brand              |            |
| cost_price         |            |
| selling_price      |            |
| stock_quantity     |            |
| popularity_score   |            |
| category_priority  |            |
| expiry_date        |            |
| image_url          |            |
| active             |            |
+--------------------+            |
          | 1                     |
          |                       |
          | 0..1                  |
+--------------------+ 1        N |
|    shelf_slots     |------------+
|--------------------|
| id                 |
| shelf_id (FK)      |
| slot_code (UNIQUE) |
| row_number         |
| column_number      |
| visibility_score   |
| capacity           |
| current_product_id | (FK to products)
+--------------------+
          | N
          | 1
+--------------------+
|      shelves       |
|--------------------|
| id                 |
| shelf_code (UNIQUE)|
| shelf_name         |
| aisle              |
| section            |
| number_of_rows     |
| number_of_columns  |
| total_slots        |
| width              |
| height             |
| active             |
+--------------------+
```

---

## 3. Detailed Data Dictionary

### Table: `products`
| Column Name | Type | Modifiers | Description |
| :--- | :--- | :--- | :--- |
| `id` | `BIGINT` | `PK, AUTO_INCREMENT` | Unique product record ID |
| `barcode` | `VARCHAR(64)` | `NOT NULL, UNIQUE` | Standard EAN/UPC barcode number |
| `qr_code` | `VARCHAR(128)` | `NULL` | Encoded 2D QR identifier |
| `product_name` | `VARCHAR(150)` | `NOT NULL` | Full item display title |
| `category_id` | `BIGINT` | `NOT NULL, FK` | References `categories.id` |
| `brand` | `VARCHAR(100)` | `NULL` | Brand manufacturer name |
| `cost_price` | `DECIMAL(10,2)` | `NOT NULL` | Acquisition wholesale price |
| `selling_price` | `DECIMAL(10,2)` | `NOT NULL` | Retail price charged to customer |
| `stock_quantity` | `INT` | `NOT NULL` | Units currently on inventory |
| `popularity_score`| `DOUBLE` | `NOT NULL` | Historical purchase velocity (0-100) |
| `category_priority`| `INT` | `NOT NULL` | Inherited category baseline priority |
| `expiry_date` | `DATE` | `NOT NULL` | Batch perishable expiration date |
| `image_url` | `VARCHAR(500)`| `NULL` | Unsplash or product CDN image link |
| `active` | `BOOLEAN` | `DEFAULT TRUE` | Soft-deletion flag |

### Table: `shelf_slots`
| Column Name | Type | Modifiers | Description |
| :--- | :--- | :--- | :--- |
| `id` | `BIGINT` | `PK, AUTO_INCREMENT` | Unique shelf slot ID |
| `shelf_id` | `BIGINT` | `NOT NULL, FK` | References `shelves.id` |
| `slot_code` | `VARCHAR(50)` | `NOT NULL, UNIQUE` | E.g. `SH-A1-R2-C3` |
| `row_number` | `INT` | `NOT NULL` | Tier row (1 = Top, 2 = Eye-Level, 3 = Bottom) |
| `column_number` | `INT` | `NOT NULL` | Horizontal bay column index |
| `visibility_score`| `DOUBLE` | `NOT NULL` | Customer eye-level visibility percentage (0-100) |
| `capacity` | `INT` | `DEFAULT 25` | Max physical units capacity |
| `current_product_id`| `BIGINT`| `NULL, FK` | Currently stationed product |

---

## 4. Default Seeded Data Summary

- **Categories (8)**: Dairy & Refrigerated, Fresh Produce, Bakery & Pastry, Beverages & Juices, Snacks & Confectionery, Grains, Pasta & Staples, Meat & Seafood, Organic & Health Foods.
- **Products (34)**: Realistic supermarket inventory items across all 8 departments with varied profit margins, popularity scores, and expiration dates.
- **Shelves (5)**:
  - `SH-A1`: Dairy & Cold Cooler Rack (15 slots)
  - `SH-B1`: Fresh Produce Island Bay (12 slots)
  - `SH-C1`: Bakery & Snack Gondola (15 slots)
  - `SH-D1`: Beverages & Juices Bay (12 slots)
  - `SH-E1`: Pantry, Grains & Health Rack (12 slots)
  - **Total active slots**: 66 slots with eye-level tier assignments.
