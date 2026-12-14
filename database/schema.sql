-- Smart Supermarket Product Arrangement System
-- Database Schema DDL (MySQL 8.x)

DROP DATABASE IF EXISTS smart_supermarket;
CREATE DATABASE smart_supermarket;
USE smart_supermarket;

-- 1. Roles Table
CREATE TABLE `roles` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `role_name` VARCHAR(50) NOT NULL UNIQUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. Users Table
CREATE TABLE `users` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `username` VARCHAR(50) NOT NULL UNIQUE,
    `email` VARCHAR(100) NOT NULL UNIQUE,
    `password` VARCHAR(255) NOT NULL,
    `full_name` VARCHAR(100) NOT NULL,
    `role_id` BIGINT NOT NULL,
    `active` BOOLEAN NOT NULL DEFAULT TRUE,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT `fk_users_role` FOREIGN KEY (`role_id`) REFERENCES `roles`(`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE INDEX `idx_users_username` ON `users`(`username`);
CREATE INDEX `idx_users_email` ON `users`(`email`);

-- 3. Categories Table
CREATE TABLE `categories` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `category_name` VARCHAR(100) NOT NULL UNIQUE,
    `priority` INT NOT NULL DEFAULT 50, -- 1 to 100
    `description` VARCHAR(255),
    `color_code` VARCHAR(20) DEFAULT '#4f46e5',
    `icon` VARCHAR(50) DEFAULT 'Layers',
    `active` BOOLEAN NOT NULL DEFAULT TRUE,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE INDEX `idx_categories_name` ON `categories`(`category_name`);

-- 4. Shelves Table
CREATE TABLE `shelves` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `shelf_code` VARCHAR(50) NOT NULL UNIQUE,
    `shelf_name` VARCHAR(100) NOT NULL,
    `aisle` VARCHAR(50) NOT NULL,
    `section` VARCHAR(100) NOT NULL,
    `number_of_rows` INT NOT NULL DEFAULT 3,
    `number_of_columns` INT NOT NULL DEFAULT 4,
    `total_slots` INT NOT NULL DEFAULT 12,
    `width` DOUBLE DEFAULT 120.0,
    `height` DOUBLE DEFAULT 180.0,
    `active` BOOLEAN NOT NULL DEFAULT TRUE,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE INDEX `idx_shelves_code` ON `shelves`(`shelf_code`);
CREATE INDEX `idx_shelves_aisle` ON `shelves`(`aisle`);

-- 5. Products Table
CREATE TABLE `products` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `barcode` VARCHAR(100) NOT NULL UNIQUE,
    `qr_code` VARCHAR(255),
    `product_name` VARCHAR(150) NOT NULL,
    `description` TEXT,
    `category_id` BIGINT NOT NULL,
    `brand` VARCHAR(100),
    `cost_price` DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    `selling_price` DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    `profit` DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    `stock_quantity` INT NOT NULL DEFAULT 0,
    `popularity_score` DOUBLE NOT NULL DEFAULT 50.0,
    `category_priority` INT NOT NULL DEFAULT 50,
    `expiry_date` DATE,
    `image_url` VARCHAR(500),
    `active` BOOLEAN NOT NULL DEFAULT TRUE,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT `fk_products_category` FOREIGN KEY (`category_id`) REFERENCES `categories`(`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE INDEX `idx_products_barcode` ON `products`(`barcode`);
CREATE INDEX `idx_products_name` ON `products`(`product_name`);
CREATE INDEX `idx_products_category` ON `products`(`category_id`);
CREATE INDEX `idx_products_expiry` ON `products`(`expiry_date`);

-- 6. Shelf Slots Table
CREATE TABLE `shelf_slots` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `shelf_id` BIGINT NOT NULL,
    `slot_code` VARCHAR(50) NOT NULL UNIQUE,
    `row_number` INT NOT NULL,
    `column_number` INT NOT NULL,
    `visibility_score` DOUBLE NOT NULL DEFAULT 50.0,
    `capacity` INT NOT NULL DEFAULT 20,
    `current_product_id` BIGINT NULL,
    `active` BOOLEAN NOT NULL DEFAULT TRUE,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT `fk_slots_shelf` FOREIGN KEY (`shelf_id`) REFERENCES `shelves`(`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_slots_product` FOREIGN KEY (`current_product_id`) REFERENCES `products`(`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE INDEX `idx_slots_shelf_id` ON `shelf_slots`(`shelf_id`);
CREATE INDEX `idx_slots_slot_code` ON `shelf_slots`(`slot_code`);

-- 7. Arrangements Table
CREATE TABLE `arrangements` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `arrangement_name` VARCHAR(150) NOT NULL,
    `created_by` BIGINT NULL,
    `status` VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    `algorithm_type` VARCHAR(50) NOT NULL DEFAULT 'WEIGHTED_PRIORITY',
    `popularity_weight` DOUBLE NOT NULL DEFAULT 35.0,
    `profit_weight` DOUBLE NOT NULL DEFAULT 25.0,
    `category_weight` DOUBLE NOT NULL DEFAULT 20.0,
    `demand_weight` DOUBLE NOT NULL DEFAULT 10.0,
    `expiry_weight` DOUBLE NOT NULL DEFAULT 10.0,
    `notes` TEXT,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT `fk_arrangements_user` FOREIGN KEY (`created_by`) REFERENCES `users`(`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 8. Arrangement Items Table
CREATE TABLE `arrangement_items` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `arrangement_id` BIGINT NOT NULL,
    `product_id` BIGINT NOT NULL,
    `shelf_id` BIGINT NOT NULL,
    `slot_id` BIGINT NOT NULL,
    `priority_score` DOUBLE NOT NULL DEFAULT 0.0,
    `slot_visibility_score` DOUBLE NOT NULL DEFAULT 0.0,
    `assignment_score` DOUBLE NOT NULL DEFAULT 0.0,
    `position_index` INT NOT NULL DEFAULT 0,
    `placement_reason` TEXT,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT `fk_arr_items_arr` FOREIGN KEY (`arrangement_id`) REFERENCES `arrangements`(`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_arr_items_product` FOREIGN KEY (`product_id`) REFERENCES `products`(`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_arr_items_shelf` FOREIGN KEY (`shelf_id`) REFERENCES `shelves`(`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_arr_items_slot` FOREIGN KEY (`slot_id`) REFERENCES `shelf_slots`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE INDEX `idx_arr_items_arr_id` ON `arrangement_items`(`arrangement_id`);
CREATE INDEX `idx_arr_items_product` ON `arrangement_items`(`product_id`);

-- 9. Sales Data Table
CREATE TABLE `sales_data` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `product_id` BIGINT NOT NULL,
    `quantity_sold` INT NOT NULL DEFAULT 1,
    `sales_date` DATE NOT NULL,
    `revenue` DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    `profit_generated` DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT `fk_sales_product` FOREIGN KEY (`product_id`) REFERENCES `products`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE INDEX `idx_sales_product_id` ON `sales_data`(`product_id`);
CREATE INDEX `idx_sales_date` ON `sales_data`(`sales_date`);

-- 10. Product Scans Table
CREATE TABLE `product_scans` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `product_id` BIGINT NULL,
    `barcode` VARCHAR(100) NOT NULL,
    `scanned_by` BIGINT NULL,
    `scan_type` VARCHAR(30) NOT NULL DEFAULT 'BARCODE',
    `scanned_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT `fk_scans_product` FOREIGN KEY (`product_id`) REFERENCES `products`(`id`) ON DELETE SET NULL,
    CONSTRAINT `fk_scans_user` FOREIGN KEY (`scanned_by`) REFERENCES `users`(`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE INDEX `idx_scans_barcode` ON `product_scans`(`barcode`);
CREATE INDEX `idx_scans_time` ON `product_scans`(`scanned_at`);

-- 11. Audit Logs Table
CREATE TABLE `audit_logs` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT NULL,
    `username` VARCHAR(50),
    `action` VARCHAR(100) NOT NULL,
    `entity_type` VARCHAR(100) NOT NULL,
    `entity_id` VARCHAR(100),
    `description` TEXT,
    `ip_address` VARCHAR(50),
    `timestamp` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT `fk_audit_user` FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE INDEX `idx_audit_action` ON `audit_logs`(`action`);
CREATE INDEX `idx_audit_timestamp` ON `audit_logs`(`timestamp`);

-- 12. System Settings Table
CREATE TABLE `system_settings` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `setting_key` VARCHAR(100) NOT NULL UNIQUE,
    `setting_value` VARCHAR(255) NOT NULL,
    `description` VARCHAR(255),
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
