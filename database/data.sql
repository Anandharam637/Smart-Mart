-- Smart Supermarket Product Arrangement System
-- Initial Seed Dataset (MySQL 8.x)

USE smart_supermarket;

-- Clear previous data in correct order
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE `audit_logs`;
TRUNCATE TABLE `product_scans`;
TRUNCATE TABLE `sales_data`;
TRUNCATE TABLE `arrangement_items`;
TRUNCATE TABLE `arrangements`;
TRUNCATE TABLE `shelf_slots`;
TRUNCATE TABLE `shelves`;
TRUNCATE TABLE `products`;
TRUNCATE TABLE `categories`;
TRUNCATE TABLE `users`;
TRUNCATE TABLE `roles`;
TRUNCATE TABLE `system_settings`;
SET FOREIGN_KEY_CHECKS = 1;

-- 1. ROLES
INSERT INTO `roles` (`id`, `role_name`) VALUES
(1, 'ROLE_ADMIN'),
(2, 'ROLE_MANAGER'),
(3, 'ROLE_STAFF');

-- 2. USERS (BCrypt hashes for 'admin123', 'manager123', 'staff123')
INSERT INTO `users` (`id`, `username`, `email`, `password`, `full_name`, `role_id`, `active`, `created_at`) VALUES
(1, 'admin', 'admin@supermarket.com', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', 'System Administrator', 1, TRUE, NOW()),
(2, 'manager', 'manager@supermarket.com', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', 'Store Operations Manager', 2, TRUE, NOW()),
(3, 'staff', 'staff@supermarket.com', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', 'Floor Staff Associate', 3, TRUE, NOW());

-- 3. CATEGORIES
INSERT INTO `categories` (`id`, `category_name`, `priority`, `description`, `color_code`, `icon`) VALUES
(1, 'Dairy & Eggs', 90, 'Fresh milk, butter, cheese, yogurt, and eggs', '#3b82f6', 'Milk'),
(2, 'Bakery & Bread', 85, 'Artisan bread, buns, pastries, and cakes', '#f59e0b', 'Cake'),
(3, 'Beverages', 80, 'Soft drinks, fruit juices, tea, coffee, and water', '#06b6d4', 'Coffee'),
(4, 'Snacks & Confectionery', 75, 'Chips, biscuits, chocolates, and nuts', '#ec4899', 'Cookie'),
(5, 'Staples & Groceries', 70, 'Rice, flour, cooking oil, spices, and grains', '#10b981', 'ShoppingBag'),
(6, 'Personal Care', 60, 'Soaps, shampoos, oral care, and deodorants', '#8b5cf6', 'Sparkles'),
(7, 'Household & Cleaning', 55, 'Detergents, cleaners, paper towels, and dishwash', '#64748b', 'Home'),
(8, 'Frozen Foods', 50, 'Frozen vegetables, ready meals, and ice creams', '#0284c7', 'Snowflake');

-- 4. SHELVES (5 Shelves across aisles)
INSERT INTO `shelves` (`id`, `shelf_code`, `shelf_name`, `aisle`, `section`, `number_of_rows`, `number_of_columns`, `total_slots`, `width`, `height`, `active`) VALUES
(1, 'SH-A1', 'Aisle A - Front Display (Eye-Level Prime)', 'Aisle A', 'A1-Dairy & Bakery', 3, 5, 15, 150.0, 180.0, TRUE),
(2, 'SH-A2', 'Aisle A - Beverages & Quick Pick', 'Aisle A', 'A2-Beverages', 3, 5, 15, 150.0, 180.0, TRUE),
(3, 'SH-B1', 'Aisle B - Snacks & Sweets Rack', 'Aisle B', 'B1-Snacks', 3, 4, 12, 120.0, 180.0, TRUE),
(4, 'SH-B2', 'Aisle B - Staples & Essentials', 'Aisle B', 'B2-Groceries', 3, 4, 12, 120.0, 180.0, TRUE),
(5, 'SH-C1', 'Aisle C - Home & Personal Care', 'Aisle C', 'C1-Care', 3, 4, 12, 120.0, 180.0, TRUE);

-- 5. SHELF SLOTS
INSERT INTO `shelf_slots` (`id`, `shelf_id`, `slot_code`, `row_number`, `column_number`, `visibility_score`, `capacity`, `active`) VALUES
-- Shelf SH-A1 (15 slots)
(1, 1, 'SH-A1-R1-C1', 1, 1, 72.0, 25, TRUE),
(2, 1, 'SH-A1-R1-C2', 1, 2, 75.0, 25, TRUE),
(3, 1, 'SH-A1-R1-C3', 1, 3, 75.0, 25, TRUE),
(4, 1, 'SH-A1-R1-C4', 1, 4, 73.0, 25, TRUE),
(5, 1, 'SH-A1-R1-C5', 1, 5, 70.0, 25, TRUE),
(6, 1, 'SH-A1-R2-C1', 2, 1, 92.0, 25, TRUE),
(7, 1, 'SH-A1-R2-C2', 2, 2, 98.0, 25, TRUE),
(8, 1, 'SH-A1-R2-C3', 2, 3, 98.0, 25, TRUE),
(9, 1, 'SH-A1-R2-C4', 2, 4, 94.0, 25, TRUE),
(10, 1, 'SH-A1-R2-C5', 2, 5, 90.0, 25, TRUE),
(11, 1, 'SH-A1-R3-C1', 3, 1, 45.0, 30, TRUE),
(12, 1, 'SH-A1-R3-C2', 3, 2, 50.0, 30, TRUE),
(13, 1, 'SH-A1-R3-C3', 3, 3, 50.0, 30, TRUE),
(14, 1, 'SH-A1-R3-C4', 3, 4, 48.0, 30, TRUE),
(15, 1, 'SH-A1-R3-C5', 3, 5, 42.0, 30, TRUE),

-- Shelf SH-A2 (15 slots)
(16, 2, 'SH-A2-R1-C1', 1, 1, 70.0, 20, TRUE),
(17, 2, 'SH-A2-R1-C2', 1, 2, 74.0, 20, TRUE),
(18, 2, 'SH-A2-R1-C3', 1, 3, 74.0, 20, TRUE),
(19, 2, 'SH-A2-R1-C4', 1, 4, 72.0, 20, TRUE),
(20, 2, 'SH-A2-R1-C5', 1, 5, 68.0, 20, TRUE),
(21, 2, 'SH-A2-R2-C1', 2, 1, 91.0, 20, TRUE),
(22, 2, 'SH-A2-R2-C2', 2, 2, 96.0, 20, TRUE),
(23, 2, 'SH-A2-R2-C3', 2, 3, 97.0, 20, TRUE),
(24, 2, 'SH-A2-R2-C4', 2, 4, 93.0, 20, TRUE),
(25, 2, 'SH-A2-R2-C5', 2, 5, 89.0, 20, TRUE),
(26, 2, 'SH-A2-R3-C1', 3, 1, 42.0, 25, TRUE),
(27, 2, 'SH-A2-R3-C2', 3, 2, 46.0, 25, TRUE),
(28, 2, 'SH-A2-R3-C3', 3, 3, 47.0, 25, TRUE),
(29, 2, 'SH-A2-R3-C4', 3, 4, 45.0, 25, TRUE),
(30, 2, 'SH-A2-R3-C5', 3, 5, 40.0, 25, TRUE),

-- Shelf SH-B1 (12 slots)
(31, 3, 'SH-B1-R1-C1', 1, 1, 71.0, 20, TRUE),
(32, 3, 'SH-B1-R1-C2', 1, 2, 75.0, 20, TRUE),
(33, 3, 'SH-B1-R1-C3', 1, 3, 75.0, 20, TRUE),
(34, 3, 'SH-B1-R1-C4', 1, 4, 70.0, 20, TRUE),
(35, 3, 'SH-B1-R2-C1', 2, 1, 93.0, 20, TRUE),
(36, 3, 'SH-B1-R2-C2', 2, 2, 96.0, 20, TRUE),
(37, 3, 'SH-B1-R2-C3', 2, 3, 95.0, 20, TRUE),
(38, 3, 'SH-B1-R2-C4', 2, 4, 90.0, 20, TRUE),
(39, 3, 'SH-B1-R3-C1', 3, 1, 44.0, 25, TRUE),
(40, 3, 'SH-B1-R3-C2', 3, 2, 48.0, 25, TRUE),
(41, 3, 'SH-B1-R3-C3', 3, 3, 48.0, 25, TRUE),
(42, 3, 'SH-B1-R3-C4', 3, 4, 43.0, 25, TRUE),

-- Shelf SH-B2 (12 slots)
(43, 4, 'SH-B2-R1-C1', 1, 1, 68.0, 30, TRUE),
(44, 4, 'SH-B2-R1-C2', 1, 2, 72.0, 30, TRUE),
(45, 4, 'SH-B2-R1-C3', 1, 3, 72.0, 30, TRUE),
(46, 4, 'SH-B2-R1-C4', 1, 4, 67.0, 30, TRUE),
(47, 4, 'SH-B2-R2-C1', 2, 1, 88.0, 30, TRUE),
(48, 4, 'SH-B2-R2-C2', 2, 2, 92.0, 30, TRUE),
(49, 4, 'SH-B2-R2-C3', 2, 3, 92.0, 30, TRUE),
(50, 4, 'SH-B2-R2-C4', 2, 4, 87.0, 30, TRUE),
(51, 4, 'SH-B2-R3-C1', 3, 1, 40.0, 35, TRUE),
(52, 4, 'SH-B2-R3-C2', 3, 2, 45.0, 35, TRUE),
(53, 4, 'SH-B2-R3-C3', 3, 3, 45.0, 35, TRUE),
(54, 4, 'SH-B2-R3-C4', 3, 4, 39.0, 35, TRUE),

-- Shelf SH-C1 (12 slots)
(55, 5, 'SH-C1-R1-C1', 1, 1, 65.0, 20, TRUE),
(56, 5, 'SH-C1-R1-C2', 1, 2, 70.0, 20, TRUE),
(57, 5, 'SH-C1-R1-C3', 1, 3, 70.0, 20, TRUE),
(58, 5, 'SH-C1-R1-C4', 1, 4, 64.0, 20, TRUE),
(59, 5, 'SH-C1-R2-C1', 2, 1, 86.0, 20, TRUE),
(60, 5, 'SH-C1-R2-C2', 2, 2, 90.0, 20, TRUE),
(61, 5, 'SH-C1-R2-C3', 2, 3, 90.0, 20, TRUE),
(62, 5, 'SH-C1-R2-C4', 2, 4, 85.0, 20, TRUE),
(63, 5, 'SH-C1-R3-C1', 3, 1, 38.0, 25, TRUE),
(64, 5, 'SH-C1-R3-C2', 3, 2, 42.0, 25, TRUE),
(65, 5, 'SH-C1-R3-C3', 3, 3, 42.0, 25, TRUE),
(66, 5, 'SH-C1-R3-C4', 3, 4, 36.0, 25, TRUE);

-- 6. PRODUCTS (34 Realistic Products across all 8 Categories)
INSERT INTO `products` (`id`, `barcode`, `qr_code`, `product_name`, `description`, `category_id`, `brand`, `cost_price`, `selling_price`, `profit`, `stock_quantity`, `popularity_score`, `category_priority`, `expiry_date`, `image_url`, `active`) VALUES
(1, '8901030010011', 'QR-8901030010011', 'Farm Fresh Whole Milk 1L', 'Pasteurized fresh whole milk with 3.5% fat', 1, 'DairyFresh', 1.80, 2.50, 0.70, 45, 95.0, 90, DATE_ADD(CURDATE(), INTERVAL 4 DAY), 'https://images.unsplash.com/photo-1550583724-b2692b85b150?w=300', TRUE),
(2, '8901030010028', 'QR-8901030010028', 'Greek Style Plain Yogurt 500g', 'Thick creamy Greek probiotic natural yogurt', 1, 'Olympus', 2.10, 3.49, 1.39, 30, 88.0, 90, DATE_ADD(CURDATE(), INTERVAL 12 DAY), 'https://images.unsplash.com/photo-1488477181946-6428a0291777?w=300', TRUE),
(3, '8901030010035', 'QR-8901030010035', 'Salted Pure Butter 250g', 'Traditional golden churned cream butter', 1, 'Kerrygold', 2.30, 3.80, 1.50, 25, 82.0, 90, DATE_ADD(CURDATE(), INTERVAL 60 DAY), 'https://images.unsplash.com/photo-1589985270826-4b7bb135bc9d?w=300', TRUE),
(4, '8901030010042', 'QR-8901030010042', 'Mature Cheddar Cheese 200g', 'Aged sharp English cheddar block', 1, 'Cathedral City', 2.80, 4.50, 1.70, 20, 84.0, 90, DATE_ADD(CURDATE(), INTERVAL 45 DAY), 'https://images.unsplash.com/photo-1618164435735-413d3b066c9a?w=300', TRUE),
(5, '8901030010059', 'QR-8901030010059', 'Organic Free Range Eggs 12pk', 'Grade A fresh large free-range farm eggs', 1, 'HappyHens', 2.50, 4.20, 1.70, 35, 92.0, 90, DATE_ADD(CURDATE(), INTERVAL 18 DAY), 'https://images.unsplash.com/photo-1516448620398-c5f44bf9f441?w=300', TRUE),

(6, '8901030020010', 'QR-8901030020010', 'Artisan Sourdough Loaf 600g', 'Naturally fermented crusty sourdough loaf', 2, 'BakersPride', 1.50, 3.20, 1.70, 22, 90.0, 85, DATE_ADD(CURDATE(), INTERVAL 3 DAY), 'https://images.unsplash.com/photo-1589367920969-ab8e050bbb04?w=300', TRUE),
(7, '8901030020027', 'QR-8901030020027', 'Whole Wheat Sandwich Bread 400g', 'Soft 100% whole grain sliced sandwich bread', 2, 'NatureGrain', 1.10, 2.10, 1.00, 40, 89.0, 85, DATE_ADD(CURDATE(), INTERVAL 5 DAY), 'https://images.unsplash.com/photo-1509440159596-0249088772ff?w=300', TRUE),
(8, '8901030020034', 'QR-8901030020034', 'Butter Croissants 4pk', 'Flaky golden all-butter French style croissants', 2, 'LeParisien', 1.80, 3.60, 1.80, 18, 86.0, 85, DATE_ADD(CURDATE(), INTERVAL 2 DAY), 'https://images.unsplash.com/photo-1555507036-ab1f4038808a?w=300', TRUE),
(9, '8901030020041', 'QR-8901030020041', 'Chocolate Chip Muffins 2pk', 'Moist bakery muffins with Belgian dark choc chips', 2, 'BakersPride', 1.40, 2.80, 1.40, 15, 78.0, 85, DATE_ADD(CURDATE(), INTERVAL 6 DAY), 'https://images.unsplash.com/photo-1607958996333-41aef7caefaa?w=300', TRUE),

(10, '8901030030019', 'QR-8901030030019', 'Roasted Arabica Ground Coffee 250g', 'Medium roast 100% Arabica rich blend', 3, 'Lavazza', 3.80, 6.99, 3.19, 30, 93.0, 80, DATE_ADD(CURDATE(), INTERVAL 180 DAY), 'https://images.unsplash.com/photo-1559056199-641a0ac8b55e?w=300', TRUE),
(11, '8901030030026', 'QR-8901030030026', 'English Breakfast Tea Bags 100pk', 'Full bodied premium Ceylon and Assam black tea', 3, 'Twinings', 2.90, 5.20, 2.30, 35, 91.0, 80, DATE_ADD(CURDATE(), INTERVAL 365 DAY), 'https://images.unsplash.com/photo-1597481499750-3e6b22637e12?w=300', TRUE),
(12, '8901030030033', 'QR-8901030030033', 'Pure Squeezed Orange Juice 1L', '100% freshly squeezed juice with juicy bits', 3, 'Innocent', 1.70, 3.10, 1.40, 28, 87.0, 80, DATE_ADD(CURDATE(), INTERVAL 14 DAY), 'https://images.unsplash.com/photo-1613478223719-2ab802602423?w=300', TRUE),
(13, '8901030030040', 'QR-8901030030040', 'Sparkling Mineral Water 6x500ml', 'Naturally carbonated pristine spring water', 3, 'SanPellegrino', 2.40, 4.50, 2.10, 25, 80.0, 80, DATE_ADD(CURDATE(), INTERVAL 300 DAY), 'https://images.unsplash.com/photo-1559839914-17aae19cec71?w=300', TRUE),
(14, '8901030030057', 'QR-8901030030057', 'Original Cola Can 330ml 6pk', 'Refreshing sparkling caramel soda pack', 3, 'CocaCola', 2.20, 4.20, 2.00, 50, 96.0, 80, DATE_ADD(CURDATE(), INTERVAL 240 DAY), 'https://images.unsplash.com/photo-1622483767028-3f66f32aef97?w=300', TRUE),

(15, '8901030040018', 'QR-8901030040018', 'Sea Salt & Vinegar Potato Crisps 150g', 'Hand cooked crunchy kettle potato chips', 4, 'Walkers', 1.10, 2.49, 1.39, 45, 94.0, 75, DATE_ADD(CURDATE(), INTERVAL 90 DAY), 'https://images.unsplash.com/photo-1566478989037-eec170784d0b?w=300', TRUE),
(16, '8901030040025', 'QR-8901030040025', 'Belgian Dark Chocolate 70% 100g', 'Smooth bittersweet single origin cocoa block', 4, 'Lindt', 1.60, 3.29, 1.69, 32, 92.0, 75, DATE_ADD(CURDATE(), INTERVAL 200 DAY), 'https://images.unsplash.com/photo-1511381939415-e44015466834?w=300', TRUE),
(17, '8901030040032', 'QR-8901030040032', 'Roasted Salted Cashews 200g', 'Jumbo roasted cashews lightly seasoned', 4, 'NuttyDelight', 2.50, 4.99, 2.49, 20, 85.0, 75, DATE_ADD(CURDATE(), INTERVAL 150 DAY), 'https://images.unsplash.com/photo-1536591375315-1b8384b66970?w=300', TRUE),
(18, '8901030040049', 'QR-8901030040049', 'Oat & Honey Crunchy Cookies 200g', 'Wholesome baked rolled oat biscuits', 4, 'McVities', 1.00, 1.99, 0.99, 38, 83.0, 75, DATE_ADD(CURDATE(), INTERVAL 120 DAY), 'https://images.unsplash.com/photo-1558961363-fa8fdf82db35?w=300', TRUE),

(19, '8901030050017', 'QR-8901030050017', 'Extra Virgin Olive Oil 750ml', 'Cold pressed Mediterranean first extraction oil', 5, 'FilippoBerio', 4.50, 8.99, 4.49, 24, 88.0, 70, DATE_ADD(CURDATE(), INTERVAL 365 DAY), 'https://images.unsplash.com/photo-1474979266404-7eaacbcd87c5?w=300', TRUE),
(20, '8901030050024', 'QR-8901030050024', 'Royal Basmati Rice 5kg', 'Long grain aromatic aged Himalayan basmati', 5, 'Daawat', 6.20, 11.50, 5.30, 28, 90.0, 70, DATE_ADD(CURDATE(), INTERVAL 500 DAY), 'https://images.unsplash.com/photo-1586201375761-83865001e31c?w=300', TRUE),
(21, '8901030050031', 'QR-8901030050031', 'Organic Whole Wheat Flour 2kg', 'Stone ground unbleached wholemeal flour', 5, 'KingArthur', 1.80, 3.49, 1.69, 30, 81.0, 70, DATE_ADD(CURDATE(), INTERVAL 180 DAY), 'https://images.unsplash.com/photo-1509440159596-0249088772ff?w=300', TRUE),
(22, '8901030050048', 'QR-8901030050048', 'Italian Penne Rigate Pasta 500g', 'Durum wheat semolina bronze cut pasta', 5, 'Barilla', 0.90, 1.89, 0.99, 45, 87.0, 70, DATE_ADD(CURDATE(), INTERVAL 400 DAY), 'https://images.unsplash.com/photo-1551462147-ff29053bfc14?w=300', TRUE),
(23, '8901030050055', 'QR-8901030050055', 'Pure Cane Granulated Sugar 1kg', 'Refined sparkling white cane sugar', 5, 'SilverSpoon', 0.85, 1.49, 0.64, 40, 83.0, 70, DATE_ADD(CURDATE(), INTERVAL 700 DAY), 'https://images.unsplash.com/photo-1581441363689-1f3c3c414635?w=300', TRUE),

(24, '8901030060016', 'QR-8901030060016', 'Moisturizing Cream Soap Bar 4x100g', 'Quarter moisturizing cream gentle beauty bar', 6, 'Dove', 2.10, 3.99, 1.89, 32, 89.0, 60, DATE_ADD(CURDATE(), INTERVAL 600 DAY), 'https://images.unsplash.com/photo-1607006314580-c08170c4ff43?w=300', TRUE),
(25, '8901030060023', 'QR-8901030060023', 'Anti-Dandruff Daily Shampoo 400ml', 'Clinically proven pyrithione zinc formula', 6, 'HeadShoulders', 2.90, 5.49, 2.59, 26, 86.0, 60, DATE_ADD(CURDATE(), INTERVAL 500 DAY), 'https://images.unsplash.com/photo-1535585209827-a15fcdbc4c2d?w=300', TRUE),
(26, '8901030060030', 'QR-8901030060030', 'Total Whitening Toothpaste 100ml', 'Multi-benefit cavity protection & fresh mint', 6, 'Colgate', 1.30, 2.79, 1.49, 42, 91.0, 60, DATE_ADD(CURDATE(), INTERVAL 450 DAY), 'https://images.unsplash.com/photo-1559563458-527698bf5295?w=300', TRUE),
(27, '8901030060047', 'QR-8901030060047', 'Hydrating Body Wash 500ml', 'Nourishing coconut butter & aloe vera wash', 6, 'Nivea', 2.40, 4.60, 2.20, 25, 79.0, 60, DATE_ADD(CURDATE(), INTERVAL 480 DAY), 'https://images.unsplash.com/photo-1584308666744-24d5c474f2ae?w=300', TRUE),

(28, '8901030070015', 'QR-8901030070015', 'All-in-One Liquid Laundry Detergent 2L', 'Concentrated stain removal for 40 washes', 7, 'Ariel', 4.80, 8.99, 4.19, 22, 90.0, 55, DATE_ADD(CURDATE(), INTERVAL 700 DAY), 'https://images.unsplash.com/photo-1585421514738-01798e348b17?w=300', TRUE),
(29, '8901030070022', 'QR-8901030070022', 'Ultra Concentrated Dishwashing Liquid 750ml', 'Cuts grease instantly with sparkling lemon scent', 7, 'Fairy', 1.40, 2.99, 1.59, 36, 92.0, 55, DATE_ADD(CURDATE(), INTERVAL 600 DAY), 'https://images.unsplash.com/photo-1622560480605-d83c853bc5c3?w=300', TRUE),
(30, '8901030070039', 'QR-8901030070039', 'Multi-Surface Disinfectant Spray 750ml', 'Kills 99.9% bacteria on kitchen and bath counters', 7, 'Dettol', 1.80, 3.50, 1.70, 30, 84.0, 55, DATE_ADD(CURDATE(), INTERVAL 600 DAY), 'https://images.unsplash.com/photo-1584744982491-665216d95f8b?w=300', TRUE),
(31, '8901030070046', 'QR-8901030070046', 'Quilted Toilet Tissue Rolls 9pk', 'Super soft 3-ply extra absorbent tissue', 7, 'Andrex', 3.20, 6.20, 3.00, 25, 87.0, 55, DATE_ADD(CURDATE(), INTERVAL 900 DAY), 'https://images.unsplash.com/photo-1584556812952-905ffd0c611a?w=300', TRUE),

(32, '8901030080014', 'QR-8901030080014', 'Garden Sweet Frozen Green Peas 900g', 'Picked and quick-frozen within 2.5 hours', 8, 'BirdsEye', 1.20, 2.39, 1.19, 25, 80.0, 50, DATE_ADD(CURDATE(), INTERVAL 240 DAY), 'https://images.unsplash.com/photo-1592417817098-8f3d6910985c?w=300', TRUE),
(33, '8901030080021', 'QR-8901030080021', 'Vanilla Bean Luxury Ice Cream 500ml', 'Rich dairy ice cream infused with Bourbon vanilla', 8, 'HaagenDazs', 2.80, 5.49, 2.69, 20, 89.0, 50, DATE_ADD(CURDATE(), INTERVAL 180 DAY), 'https://images.unsplash.com/photo-1570197788417-0e82375c9371?w=300', TRUE),
(34, '8901030080038', 'QR-8901030080038', 'Crispy Breaded Fish Fillets 4pk 400g', '100% wild caught cod in golden crispy batter', 8, 'Youngs', 2.50, 4.79, 2.29, 18, 77.0, 50, DATE_ADD(CURDATE(), INTERVAL 200 DAY), 'https://images.unsplash.com/photo-1534422298391-e4f8c172dddb?w=300', TRUE);

-- Update shelf_slots with initial product assignments
UPDATE `shelf_slots` SET `current_product_id` = 1 WHERE `id` = 7;  -- Milk in SH-A1-R2-C2
UPDATE `shelf_slots` SET `current_product_id` = 5 WHERE `id` = 8;  -- Eggs in SH-A1-R2-C3
UPDATE `shelf_slots` SET `current_product_id` = 6 WHERE `id` = 6;  -- Sourdough in SH-A1-R2-C1
UPDATE `shelf_slots` SET `current_product_id` = 14 WHERE `id` = 22; -- Cola in SH-A2-R2-C2
UPDATE `shelf_slots` SET `current_product_id` = 10 WHERE `id` = 23; -- Coffee in SH-A2-R2-C3
UPDATE `shelf_slots` SET `current_product_id` = 15 WHERE `id` = 36; -- Crisps in SH-B1-R2-C2
UPDATE `shelf_slots` SET `current_product_id` = 16 WHERE `id` = 37; -- Chocolate in SH-B1-R2-C3
UPDATE `shelf_slots` SET `current_product_id` = 20 WHERE `id` = 48; -- Basmati Rice in SH-B2-R2-C2
UPDATE `shelf_slots` SET `current_product_id` = 19 WHERE `id` = 49; -- Olive Oil in SH-B2-R2-C3
UPDATE `shelf_slots` SET `current_product_id` = 28 WHERE `id` = 60; -- Detergent in SH-C1-R2-C2
UPDATE `shelf_slots` SET `current_product_id` = 29 WHERE `id` = 61; -- Fairy Dishwash in SH-C1-R2-C3

-- 7. INITIAL ARRANGEMENT
INSERT INTO `arrangements` (`id`, `arrangement_name`, `created_by`, `status`, `algorithm_type`, `popularity_weight`, `profit_weight`, `category_weight`, `demand_weight`, `expiry_weight`, `notes`) VALUES
(1, 'Baseline Smart Retail Arrangement v1.0', 1, 'ACTIVE', 'WEIGHTED_PRIORITY', 35.0, 25.0, 20.0, 10.0, 10.0, 'Default optimal layout placing highest velocity dairy, bakery, and beverages at eye-level prime slots.');

INSERT INTO `arrangement_items` (`arrangement_id`, `product_id`, `shelf_id`, `slot_id`, `priority_score`, `slot_visibility_score`, `assignment_score`, `position_index`, `placement_reason`) VALUES
(1, 1, 1, 7, 92.4, 98.0, 94.1, 1, 'Highest sales velocity & high dairy category priority matched with prime eye-level slot A1-R2-C2'),
(1, 5, 1, 8, 90.8, 98.0, 93.0, 2, 'Critical household staple with high popularity placed at eye-level slot A1-R2-C3'),
(1, 6, 1, 6, 88.5, 92.0, 89.6, 3, 'High daily fresh demand bakery loaf placed at front row slot A1-R2-C1'),
(1, 14, 2, 22, 94.2, 96.0, 94.7, 4, 'Top beverage popularity score (96) and high unit margin placed at center slot A2-R2-C2'),
(1, 10, 2, 23, 91.0, 97.0, 92.8, 5, 'Premium high profit margin coffee placed at eye-level slot A2-R2-C3');

-- 8. SALES DATA
INSERT INTO `sales_data` (`product_id`, `quantity_sold`, `sales_date`, `revenue`, `profit_generated`) VALUES
(1, 42, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 105.00, 29.40),
(1, 38, DATE_SUB(CURDATE(), INTERVAL 2 DAY), 95.00, 26.60),
(1, 45, DATE_SUB(CURDATE(), INTERVAL 3 DAY), 112.50, 31.50),
(2, 18, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 62.82, 25.02),
(3, 14, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 53.20, 21.00),
(5, 32, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 134.40, 54.40),
(6, 20, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 64.00, 34.00),
(7, 35, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 73.50, 35.00),
(10, 22, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 153.78, 70.18),
(11, 25, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 130.00, 57.50),
(14, 48, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 201.60, 96.00),
(15, 36, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 89.64, 50.04),
(16, 28, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 92.12, 47.32),
(19, 15, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 134.85, 67.35),
(20, 19, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 218.50, 100.70),
(24, 20, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 79.80, 37.80),
(28, 16, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 143.84, 67.04),
(29, 30, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 89.70, 47.70);

-- 9. PRODUCT SCANS
INSERT INTO `product_scans` (`product_id`, `barcode`, `scanned_by`, `scan_type`, `scanned_at`) VALUES
(1, '8901030010011', 1, 'BARCODE', DATE_SUB(NOW(), INTERVAL 2 HOUR)),
(14, '8901030030057', 2, 'BARCODE', DATE_SUB(NOW(), INTERVAL 1 HOUR)),
(20, '8901030050024', 3, 'QR', DATE_SUB(NOW(), INTERVAL 30 MINUTE)),
(10, '8901030030019', 1, 'BARCODE', DATE_SUB(NOW(), INTERVAL 15 MINUTE));

-- 10. AUDIT LOGS
INSERT INTO `audit_logs` (`user_id`, `username`, `action`, `entity_type`, `entity_id`, `description`, `ip_address`, `timestamp`) VALUES
(1, 'admin', 'SYSTEM_INITIALIZATION', 'SYSTEM', '1', 'Initial database schema and seed dataset loaded successfully', '127.0.0.1', DATE_SUB(NOW(), INTERVAL 4 HOUR)),
(1, 'admin', 'ARRANGEMENT_GENERATED', 'ARRANGEMENT', '1', 'Generated Baseline Smart Retail Arrangement v1.0 using Weighted Priority Sorting', '127.0.0.1', DATE_SUB(NOW(), INTERVAL 3 HOUR)),
(2, 'manager', 'LOGIN', 'AUTH', '2', 'Manager logged into Supermarket Control Panel', '127.0.0.1', DATE_SUB(NOW(), INTERVAL 2 HOUR)),
(3, 'staff', 'BARCODE_SCANNED', 'PRODUCT', '1', 'Staff scanned barcode 8901030010011 (Farm Fresh Whole Milk 1L)', '127.0.0.1', DATE_SUB(NOW(), INTERVAL 1 HOUR));

-- 11. SYSTEM SETTINGS
INSERT INTO `system_settings` (`setting_key`, `setting_value`, `description`) VALUES
('weight.popularity', '35', 'Popularity factor weight percentage in priority score (0-100)'),
('weight.profit', '25', 'Profit factor weight percentage in priority score (0-100)'),
('weight.category', '20', 'Category priority weight percentage in priority score (0-100)'),
('weight.demand', '10', 'Sales demand weight percentage in priority score (0-100)'),
('weight.expiry', '10', 'Expiry urgency weight percentage in priority score (0-100)'),
('threshold.low_stock', '15', 'Minimum stock threshold before triggering low-stock alert'),
('threshold.expiry_days', '7', 'Number of days threshold before triggering expiring-soon alert'),
('supermarket.name', 'Smart Supermarket & Retail Mart', 'Supermarket business display name'),
('supermarket.address', '100 Metro Hypermarket Plaza, Retail Boulevard', 'Store physical address for exported reports');
