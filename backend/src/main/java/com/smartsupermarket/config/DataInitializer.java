package com.smartsupermarket.config;

import com.smartsupermarket.entity.*;
import com.smartsupermarket.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ShelfRepository shelfRepository;
    private final ShelfSlotRepository shelfSlotRepository;
    private final ProductRepository productRepository;
    private final ArrangementRepository arrangementRepository;
    private final ArrangementItemRepository arrangementItemRepository;
    private final SalesDataRepository salesDataRepository;
    private final ProductScanRepository productScanRepository;
    private final AuditLogRepository auditLogRepository;
    private final SystemSettingRepository systemSettingRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
            RoleRepository roleRepository,
            UserRepository userRepository,
            CategoryRepository categoryRepository,
            ShelfRepository shelfRepository,
            ShelfSlotRepository shelfSlotRepository,
            ProductRepository productRepository,
            ArrangementRepository arrangementRepository,
            ArrangementItemRepository arrangementItemRepository,
            SalesDataRepository salesDataRepository,
            ProductScanRepository productScanRepository,
            AuditLogRepository auditLogRepository,
            SystemSettingRepository systemSettingRepository,
            PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.shelfRepository = shelfRepository;
        this.shelfSlotRepository = shelfSlotRepository;
        this.productRepository = productRepository;
        this.arrangementRepository = arrangementRepository;
        this.arrangementItemRepository = arrangementItemRepository;
        this.salesDataRepository = salesDataRepository;
        this.productScanRepository = productScanRepository;
        this.auditLogRepository = auditLogRepository;
        this.systemSettingRepository = systemSettingRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        log.info("Checking and initializing system data...");

        // 1. Roles & Users
        Role adminRole = getOrCreateRole("ROLE_ADMIN");
        Role managerRole = getOrCreateRole("ROLE_MANAGER");
        Role staffRole = getOrCreateRole("ROLE_STAFF");

        User adminUser = ensureUser("admin", "admin@supermarket.com", "admin123", "System Administrator", adminRole);
        User managerUser = ensureUser("manager", "manager@supermarket.com", "manager123", "Store Operations Manager", managerRole);
        User staffUser = ensureUser("staff", "staff@supermarket.com", "staff123", "Floor Staff Associate", staffRole);

        // 2. Settings
        ensureSettings();

        // 3. Categories
        Map<String, Category> categories = ensureCategories();

        // 4. Shelves & Slots
        Map<String, ShelfSlot> slotMap = ensureShelvesAndSlots();

        // 5. Products
        Map<String, Product> productMap = ensureProducts(categories);

        // 6. Slot Product Assignments
        ensureSlotAssignments(slotMap, productMap);

        // 7. Baseline Arrangement
        ensureArrangement(adminUser, productMap, slotMap);

        // 8. Sales Data
        ensureSalesData(productMap);

        // 9. Product Scans
        ensureProductScans(adminUser, managerUser, staffUser, productMap);

        // 10. Audit Logs
        ensureAuditLogs(adminUser, managerUser, staffUser);

        log.info("System data verification and seeding complete!");
    }

    private Role getOrCreateRole(String roleName) {
        return roleRepository.findByRoleName(roleName)
                .orElseGet(() -> roleRepository.save(new Role(roleName)));
    }

    private User ensureUser(String username, String email, String rawPassword, String fullName, Role role) {
        return userRepository.findByUsername(username).orElseGet(() -> {
            User newUser = new User(
                    username,
                    email,
                    passwordEncoder.encode(rawPassword),
                    fullName,
                    role
            );
            return userRepository.save(newUser);
        });
    }

    private void ensureSettings() {
        if (systemSettingRepository.count() == 0) {
            systemSettingRepository.saveAll(List.of(
                    new SystemSetting("weight.popularity", "35", "Popularity factor weight percentage in priority score (0-100)"),
                    new SystemSetting("weight.profit", "25", "Profit factor weight percentage in priority score (0-100)"),
                    new SystemSetting("weight.category", "20", "Category priority weight percentage in priority score (0-100)"),
                    new SystemSetting("weight.demand", "10", "Sales demand weight percentage in priority score (0-100)"),
                    new SystemSetting("weight.expiry", "10", "Expiry urgency weight percentage in priority score (0-100)"),
                    new SystemSetting("threshold.low_stock", "15", "Minimum stock threshold before triggering low-stock alert"),
                    new SystemSetting("threshold.expiry_days", "7", "Number of days threshold before triggering expiring-soon alert"),
                    new SystemSetting("supermarket.name", "Smart Supermarket & Retail Mart", "Supermarket business display name"),
                    new SystemSetting("supermarket.address", "100 Metro Hypermarket Plaza, Retail Boulevard", "Store physical address for exported reports")
            ));
        }
    }

    private Map<String, Category> ensureCategories() {
        Map<String, Category> map = new HashMap<>();
        if (categoryRepository.count() == 0) {
            List<Category> list = List.of(
                    new Category("Dairy & Eggs", 90, "Fresh milk, butter, cheese, yogurt, and eggs", "#3b82f6", "Milk"),
                    new Category("Bakery & Bread", 85, "Artisan bread, buns, pastries, and cakes", "#f59e0b", "Cake"),
                    new Category("Beverages", 80, "Soft drinks, fruit juices, tea, coffee, and water", "#06b6d4", "Coffee"),
                    new Category("Snacks & Confectionery", 75, "Chips, biscuits, chocolates, and nuts", "#ec4899", "Cookie"),
                    new Category("Staples & Groceries", 70, "Rice, flour, cooking oil, spices, and grains", "#10b981", "ShoppingBag"),
                    new Category("Personal Care", 60, "Soaps, shampoos, oral care, and deodorants", "#8b5cf6", "Sparkles"),
                    new Category("Household & Cleaning", 55, "Detergents, cleaners, paper towels, and dishwash", "#64748b", "Home"),
                    new Category("Frozen Foods", 50, "Frozen vegetables, ready meals, and ice creams", "#0284c7", "Snowflake")
            );
            categoryRepository.saveAll(list).forEach(c -> map.put(c.getCategoryName(), c));
        } else {
            categoryRepository.findAll().forEach(c -> map.put(c.getCategoryName(), c));
        }
        return map;
    }

    private Map<String, ShelfSlot> ensureShelvesAndSlots() {
        Map<String, ShelfSlot> slotMap = new HashMap<>();
        if (shelfRepository.count() == 0) {
            Shelf sha1 = new Shelf("SH-A1", "Aisle A - Front Display (Eye-Level Prime)", "Aisle A", "A1-Dairy & Bakery", 3, 5);
            Shelf sha2 = new Shelf("SH-A2", "Aisle A - Beverages & Quick Pick", "Aisle A", "A2-Beverages", 3, 5);
            Shelf shb1 = new Shelf("SH-B1", "Aisle B - Snacks & Sweets Rack", "Aisle B", "B1-Snacks", 3, 4);
            Shelf shb2 = new Shelf("SH-B2", "Aisle B - Staples & Essentials", "Aisle B", "B2-Groceries", 3, 4);
            Shelf shc1 = new Shelf("SH-C1", "Aisle C - Home & Personal Care", "Aisle C", "C1-Care", 3, 4);

            List<Shelf> shelves = shelfRepository.saveAll(List.of(sha1, sha2, shb1, shb2, shc1));

            List<ShelfSlot> allSlots = new ArrayList<>();
            for (Shelf shelf : shelves) {
                int rows = shelf.getNumberOfRows();
                int cols = shelf.getNumberOfColumns();
                for (int r = 1; r <= rows; r++) {
                    for (int c = 1; c <= cols; c++) {
                        double vis = 50.0;
                        if (r == 1) vis = 70.0 + (c % 3);
                        else if (r == 2) vis = 90.0 + (c % 5) * 2.0; // Prime eye level
                        else vis = 40.0 + (c % 4) * 2.0; // Bottom shelf

                        String slotCode = String.format("%s-R%d-C%d", shelf.getShelfCode(), r, c);
                        ShelfSlot slot = new ShelfSlot(shelf, slotCode, r, c, vis, 25);
                        allSlots.add(slot);
                    }
                }
            }
            shelfSlotRepository.saveAll(allSlots).forEach(s -> slotMap.put(s.getSlotCode(), s));
        } else {
            shelfSlotRepository.findAll().forEach(s -> slotMap.put(s.getSlotCode(), s));
        }
        return slotMap;
    }

    private Map<String, Product> ensureProducts(Map<String, Category> catMap) {
        Map<String, Product> prodMap = new HashMap<>();
        if (productRepository.count() == 0) {
            LocalDate today = LocalDate.now();
            List<Product> list = List.of(
                    createProduct("8901030010011", "QR-8901030010011", "Farm Fresh Whole Milk 1L", "Pasteurized fresh whole milk with 3.5% fat", catMap.get("Dairy & Eggs"), "DairyFresh", 153.00, 212.50, 45, 95.0, today.plusDays(4), "https://images.unsplash.com/photo-1550583724-b2692b85b150?w=300"),
                    createProduct("8901030010028", "QR-8901030010028", "Greek Style Plain Yogurt 500g", "Thick creamy Greek probiotic natural yogurt", catMap.get("Dairy & Eggs"), "Olympus", 178.50, 296.65, 30, 88.0, today.plusDays(12), "https://images.unsplash.com/photo-1488477181946-6428a0291777?w=300"),
                    createProduct("8901030010035", "QR-8901030010035", "Salted Pure Butter 250g", "Traditional golden churned cream butter", catMap.get("Dairy & Eggs"), "Kerrygold", 195.50, 323.00, 25, 82.0, today.plusDays(60), "https://images.unsplash.com/photo-1589985270826-4b7bb135bc9d?w=300"),
                    createProduct("8901030010042", "QR-8901030010042", "Mature Cheddar Cheese 200g", "Aged sharp English cheddar block", catMap.get("Dairy & Eggs"), "Cathedral City", 238.00, 382.50, 20, 84.0, today.plusDays(45), "https://images.unsplash.com/photo-1618164435735-413d3b066c9a?w=300"),
                    createProduct("8901030010059", "QR-8901030010059", "Organic Free Range Eggs 12pk", "Grade A fresh large free-range farm eggs", catMap.get("Dairy & Eggs"), "HappyHens", 212.50, 357.00, 35, 92.0, today.plusDays(18), "https://images.unsplash.com/photo-1516448620398-c5f44bf9f441?w=300"),

                    createProduct("8901030020010", "QR-8901030020010", "Artisan Sourdough Loaf 600g", "Naturally fermented crusty sourdough loaf", catMap.get("Bakery & Bread"), "BakersPride", 127.50, 272.00, 22, 90.0, today.plusDays(3), "https://images.unsplash.com/photo-1589367920969-ab8e050bbb04?w=300"),
                    createProduct("8901030020027", "QR-8901030020027", "Whole Wheat Sandwich Bread 400g", "Soft 100% whole grain sliced sandwich bread", catMap.get("Bakery & Bread"), "NatureGrain", 93.50, 178.50, 40, 89.0, today.plusDays(5), "https://images.unsplash.com/photo-1509440159596-0249088772ff?w=300"),
                    createProduct("8901030020034", "QR-8901030020034", "Butter Croissants 4pk", "Flaky golden all-butter French style croissants", catMap.get("Bakery & Bread"), "LeParisien", 153.00, 306.00, 18, 86.0, today.plusDays(2), "https://images.unsplash.com/photo-1555507036-ab1f4038808a?w=300"),
                    createProduct("8901030020041", "QR-8901030020041", "Chocolate Chip Muffins 2pk", "Moist bakery muffins with Belgian dark choc chips", catMap.get("Bakery & Bread"), "BakersPride", 119.00, 238.00, 15, 78.0, today.plusDays(6), "https://images.unsplash.com/photo-1607958996333-41aef7caefaa?w=300"),

                    createProduct("8901030030019", "QR-8901030030019", "Roasted Arabica Ground Coffee 250g", "Medium roast 100% Arabica rich blend", catMap.get("Beverages"), "Lavazza", 323.00, 594.15, 30, 93.0, today.plusDays(180), "https://images.unsplash.com/photo-1559056199-641a0ac8b55e?w=300"),
                    createProduct("8901030030026", "QR-8901030030026", "English Breakfast Tea Bags 100pk", "Full bodied premium Ceylon and Assam black tea", catMap.get("Beverages"), "Twinings", 246.50, 442.00, 35, 91.0, today.plusDays(365), "https://images.unsplash.com/photo-1597481499750-3e6b22637e12?w=300"),
                    createProduct("8901030030033", "QR-8901030030033", "Pure Squeezed Orange Juice 1L", "100% freshly squeezed juice with juicy bits", catMap.get("Beverages"), "Innocent", 144.50, 263.50, 28, 87.0, today.plusDays(14), "https://images.unsplash.com/photo-1613478223719-2ab802602423?w=300"),
                    createProduct("8901030030040", "QR-8901030030040", "Sparkling Mineral Water 6x500ml", "Naturally carbonated pristine spring water", catMap.get("Beverages"), "SanPellegrino", 204.00, 382.50, 25, 80.0, today.plusDays(300), "https://images.unsplash.com/photo-1559839914-17aae19cec71?w=300"),
                    createProduct("8901030030057", "QR-8901030030057", "Original Cola Can 330ml 6pk", "Refreshing sparkling caramel soda pack", catMap.get("Beverages"), "CocaCola", 187.00, 357.00, 50, 96.0, today.plusDays(240), "https://images.unsplash.com/photo-1622483767028-3f66f32aef97?w=300"),

                    createProduct("8901030040018", "QR-8901030040018", "Sea Salt & Vinegar Potato Crisps 150g", "Hand cooked crunchy kettle potato chips", catMap.get("Snacks & Confectionery"), "Walkers", 93.50, 211.65, 45, 94.0, today.plusDays(90), "https://images.unsplash.com/photo-1566478989037-eec170784d0b?w=300"),
                    createProduct("8901030040025", "QR-8901030040025", "Belgian Dark Chocolate 70% 100g", "Smooth bittersweet single origin cocoa block", catMap.get("Snacks & Confectionery"), "Lindt", 136.00, 279.65, 32, 92.0, today.plusDays(200), "https://images.unsplash.com/photo-1511381939415-e44015466834?w=300"),
                    createProduct("8901030040032", "QR-8901030040032", "Roasted Salted Cashews 200g", "Jumbo roasted cashews lightly seasoned", catMap.get("Snacks & Confectionery"), "NuttyDelight", 212.50, 424.15, 20, 85.0, today.plusDays(150), "https://images.unsplash.com/photo-1536591375315-1b8384b66970?w=300"),
                    createProduct("8901030040049", "QR-8901030040049", "Oat & Honey Crunchy Cookies 200g", "Wholesome baked rolled oat biscuits", catMap.get("Snacks & Confectionery"), "McVities", 85.00, 169.15, 38, 83.0, today.plusDays(120), "https://images.unsplash.com/photo-1558961363-fa8fdf82db35?w=300"),

                    createProduct("8901030050017", "QR-8901030050017", "Extra Virgin Olive Oil 750ml", "Cold pressed Mediterranean first extraction oil", catMap.get("Staples & Groceries"), "FilippoBerio", 382.50, 764.15, 24, 88.0, today.plusDays(365), "https://images.unsplash.com/photo-1474979266404-7eaacbcd87c5?w=300"),
                    createProduct("8901030050024", "QR-8901030050024", "Royal Basmati Rice 5kg", "Long grain aromatic aged Himalayan basmati", catMap.get("Staples & Groceries"), "Daawat", 527.00, 977.50, 28, 90.0, today.plusDays(500), "https://images.unsplash.com/photo-1586201375761-83865001e31c?w=300"),
                    createProduct("8901030050031", "QR-8901030050031", "Organic Whole Wheat Flour 2kg", "Stone ground unbleached wholemeal flour", catMap.get("Staples & Groceries"), "KingArthur", 153.00, 296.65, 30, 81.0, today.plusDays(180), "https://images.unsplash.com/photo-1509440159596-0249088772ff?w=300"),
                    createProduct("8901030050048", "QR-8901030050048", "Italian Penne Rigate Pasta 500g", "Durum wheat semolina bronze cut pasta", catMap.get("Staples & Groceries"), "Barilla", 76.50, 160.65, 45, 87.0, today.plusDays(400), "https://images.unsplash.com/photo-1551462147-ff29053bfc14?w=300"),
                    createProduct("8901030050055", "QR-8901030050055", "Pure Cane Granulated Sugar 1kg", "Refined sparkling white cane sugar", catMap.get("Staples & Groceries"), "SilverSpoon", 72.25, 126.65, 40, 83.0, today.plusDays(700), "https://images.unsplash.com/photo-1581441363689-1f3c3c414635?w=300"),

                    createProduct("8901030060016", "QR-8901030060016", "Moisturizing Cream Soap Bar 4x100g", "Quarter moisturizing cream gentle beauty bar", catMap.get("Personal Care"), "Dove", 178.50, 339.15, 32, 89.0, today.plusDays(600), "https://images.unsplash.com/photo-1607006314580-c08170c4ff43?w=300"),
                    createProduct("8901030060023", "QR-8901030060023", "Anti-Dandruff Daily Shampoo 400ml", "Clinically proven pyrithione zinc formula", catMap.get("Personal Care"), "HeadShoulders", 246.50, 466.65, 26, 86.0, today.plusDays(500), "https://images.unsplash.com/photo-1535585209827-a15fcdbc4c2d?w=300"),
                    createProduct("8901030060030", "QR-8901030060030", "Total Whitening Toothpaste 100ml", "Multi-benefit cavity protection & fresh mint", catMap.get("Personal Care"), "Colgate", 110.50, 237.15, 42, 91.0, today.plusDays(450), "https://images.unsplash.com/photo-1559563458-527698bf5295?w=300"),
                    createProduct("8901030060047", "QR-8901030060047", "Hydrating Body Wash 500ml", "Nourishing coconut butter & aloe vera wash", catMap.get("Personal Care"), "Nivea", 204.00, 391.00, 25, 79.0, today.plusDays(480), "https://images.unsplash.com/photo-1584308666744-24d5c474f2ae?w=300"),

                    createProduct("8901030070015", "QR-8901030070015", "All-in-One Liquid Laundry Detergent 2L", "Concentrated stain removal for 40 washes", catMap.get("Household & Cleaning"), "Ariel", 408.00, 764.15, 22, 90.0, today.plusDays(700), "https://images.unsplash.com/photo-1585421514738-01798e348b17?w=300"),
                    createProduct("8901030070022", "QR-8901030070022", "Ultra Concentrated Dishwashing Liquid 750ml", "Cuts grease instantly with sparkling lemon scent", catMap.get("Household & Cleaning"), "Fairy", 119.00, 254.15, 36, 92.0, today.plusDays(600), "https://images.unsplash.com/photo-1622560480605-d83c853bc5c3?w=300"),
                    createProduct("8901030070039", "QR-8901030070039", "Multi-Surface Disinfectant Spray 750ml", "Kills 99.9% bacteria on kitchen and bath counters", catMap.get("Household & Cleaning"), "Dettol", 153.00, 297.50, 30, 84.0, today.plusDays(600), "https://images.unsplash.com/photo-1584744982491-665216d95f8b?w=300"),
                    createProduct("8901030070046", "QR-8901030070046", "Quilted Toilet Tissue Rolls 9pk", "Super soft 3-ply extra absorbent tissue", catMap.get("Household & Cleaning"), "Andrex", 272.00, 527.00, 25, 87.0, today.plusDays(900), "https://images.unsplash.com/photo-1584556812952-905ffd0c611a?w=300"),

                    createProduct("8901030080014", "QR-8901030080014", "Garden Sweet Frozen Green Peas 900g", "Picked and quick-frozen within 2.5 hours", catMap.get("Frozen Foods"), "BirdsEye", 102.00, 203.15, 25, 80.0, today.plusDays(240), "https://images.unsplash.com/photo-1592417817098-8f3d6910985c?w=300"),
                    createProduct("8901030080021", "QR-8901030080021", "Vanilla Bean Luxury Ice Cream 500ml", "Rich dairy ice cream infused with Bourbon vanilla", catMap.get("Frozen Foods"), "HaagenDazs", 238.00, 466.65, 20, 89.0, today.plusDays(180), "https://images.unsplash.com/photo-1570197788417-0e82375c9371?w=300"),
                    createProduct("8901030080038", "QR-8901030080038", "Crispy Breaded Fish Fillets 4pk 400g", "100% wild caught cod in golden crispy batter", catMap.get("Frozen Foods"), "Youngs", 212.50, 407.15, 18, 77.0, today.plusDays(200), "https://images.unsplash.com/photo-1534422298391-e4f8c172dddb?w=300"),

                    // Additional Products with Barcodes
                    createProduct("8901030010066", "QR-8901030010066", "Organic Almond Milk 1L", "Creamy unsweetened organic almond milk rich in calcium & vitamin E", catMap.get("Dairy & Eggs"), "AlmondBreeze", 178.50, 330.65, 35, 88.0, today.plusDays(25), "https://images.unsplash.com/photo-1568651313490-4c17242220b2?w=300"),
                    createProduct("8901030010073", "QR-8901030010073", "Greek Feta Cheese in Brine 200g", "Authentic barrel-aged sheep and goat milk Greek feta block", catMap.get("Dairy & Eggs"), "Dodoni", 204.00, 361.25, 28, 85.0, today.plusDays(40), "https://images.unsplash.com/photo-1559561853-08451507cbe7?w=300"),
                    createProduct("8901030020058", "QR-8901030020058", "Gluten-Free Artisan Bagel 4pk", "Soft and chewy classic gluten-free boiled bagels", catMap.get("Bakery & Bread"), "Schar", 212.50, 391.00, 20, 81.0, today.plusDays(7), "https://images.unsplash.com/photo-1585478259715-876acc5be8eb?w=300"),
                    createProduct("8901030020065", "QR-8901030020065", "Brioche Burger Buns 4pk", "Golden glazed butter brioche buns with a delicate tender crumb", catMap.get("Bakery & Bread"), "StPierre", 136.00, 272.00, 30, 87.0, today.plusDays(6), "https://images.unsplash.com/photo-1586190848861-99aa4a171e90?w=300"),
                    createProduct("8901030030064", "QR-8901030030064", "Matcha Green Tea Latte 250ml", "Ceremonial Japanese Uji green tea blended with silky whole milk", catMap.get("Beverages"), "ItoEn", 178.50, 318.75, 40, 92.0, today.plusDays(120), "https://images.unsplash.com/photo-1536256263959-770b48d82b0a?w=300"),
                    createProduct("8901030030071", "QR-8901030030071", "Sparkling Pomegranate Juice 750ml", "Crisp handpicked sparkling 100% pure ruby red pomegranate juice", catMap.get("Beverages"), "POM", 238.00, 424.15, 22, 86.0, today.plusDays(180), "https://images.unsplash.com/photo-1622483767028-3f66f32aef97?w=300"),
                    createProduct("8901030040056", "QR-8901030040056", "Black Truffle Kettle Crisps 125g", "Handcrafted premium Spanish potato crisps with real summer black truffle", catMap.get("Snacks & Confectionery"), "Torres", 195.50, 361.25, 35, 94.0, today.plusDays(150), "https://images.unsplash.com/photo-1527842891421-42eec6e703ea?w=300"),
                    createProduct("8901030040063", "QR-8901030040063", "Salted Caramel Fudge Bites 150g", "Slow cooked butter fudge cubes with Cornish sea salt flakes", catMap.get("Snacks & Confectionery"), "Thorntons", 161.50, 322.15, 26, 89.0, today.plusDays(90), "https://images.unsplash.com/photo-1541781774459-bb2af2f05b55?w=300"),
                    createProduct("8901030050062", "QR-8901030050062", "Virgin Cold Pressed Coconut Oil 500ml", "100% raw unrefined organic virgin coconut oil for cooking & beauty", catMap.get("Staples & Groceries"), "Biona", 331.50, 594.15, 25, 88.0, today.plusDays(365), "https://images.unsplash.com/photo-1584308666744-24d5c474f2ae?w=300"),
                    createProduct("8901030050079", "QR-8901030050079", "Organic Himalayan Pink Salt 500g", "Unrefined pure mineral crystal rock salt in refill shaker pack", catMap.get("Staples & Groceries"), "SilkRoute", 119.00, 254.15, 50, 84.0, today.plusDays(700), "https://images.unsplash.com/photo-1518110925495-5fe2fda0442c?w=300"),
                    createProduct("8901030060054", "QR-8901030060054", "Moroccan Argan Oil Conditioner 350ml", "Intense hydration restorative argan oil softening hair care", catMap.get("Personal Care"), "OGX", 306.00, 578.00, 24, 86.0, today.plusDays(450), "https://images.unsplash.com/photo-1526947425960-945c6e72858f?w=300"),
                    createProduct("8901030060061", "QR-8901030060061", "Activated Charcoal Deep Face Wash 150ml", "Pore purifying black detoxifying cleansing gel with salicylic acid", catMap.get("Personal Care"), "Garnier", 187.00, 381.65, 30, 83.0, today.plusDays(365), "https://images.unsplash.com/photo-1556228720-195a672e8a03?w=300"),
                    createProduct("8901030070053", "QR-8901030070053", "Eco-Friendly Bamboo Kitchen Towels 2pk", "100% sustainable ultra-absorbent reusable bamboo paper rolls", catMap.get("Household & Cleaning"), "CheekyPanda", 153.00, 296.65, 35, 85.0, today.plusDays(900), "https://images.unsplash.com/photo-1584556812952-905ffd0c611a?w=300"),
                    createProduct("8901030080045", "QR-8901030080045", "Acai Berry Superfood Smoothie Bowl 300g", "Organic Amazonian frozen acai puree with granola & coconut shavings", catMap.get("Frozen Foods"), "Sambazon", 263.50, 466.65, 18, 91.0, today.plusDays(180), "https://images.unsplash.com/photo-1590301157890-4810ed352733?w=300"),
                    createProduct("8901030080052", "QR-8901030080052", "Wild Caught Alaskan Salmon Fillets 400g", "Flash frozen skin-on wild Alaskan sockeye salmon portions", catMap.get("Frozen Foods"), "OceanSea", 467.50, 849.15, 15, 93.0, today.plusDays(240), "https://images.unsplash.com/photo-1519708227418-c8fd9a32b7a2?w=300"),

                    // Additional High-Demand Products
                    createProduct("8901030010080", "QR-8901030010080", "Organic Greek Style Strawberry Yogurt 450g", "Rich whole milk Greek strained yogurt infused with wild field strawberries", catMap.get("Dairy & Eggs"), "Chobani", 178.50, 318.75, 40, 91.0, today.plusDays(30), "https://images.unsplash.com/photo-1488477181946-6428a0291777?w=300"),
                    createProduct("8901030020072", "QR-8901030020072", "Artisan Multi-Seed Sourdough Boule 500g", "Slow fermented crusty sourdough packed with toasted pumpkin, flax & sunflower seeds", catMap.get("Bakery & Bread"), "BakersPride", 153.00, 327.25, 25, 88.0, today.plusDays(4), "https://images.unsplash.com/photo-1589367920969-ab8e050bbb04?w=300"),
                    createProduct("8901030030088", "QR-8901030030088", "Cold Brew Nitro Black Coffee 330ml", "Velvety smooth nitrogen-infused micro-roasted cold brew coffee in slim aluminium can", catMap.get("Beverages"), "BlueBottle", 165.75, 339.15, 35, 94.0, today.plusDays(120), "https://images.unsplash.com/photo-1517701550927-30cf4ba1dba5?w=300"),
                    createProduct("8901030040070", "QR-8901030040070", "Honey Roasted Pistachio Clusters 150g", "Crunchy oven roasted California pistachios glazed in wildflower honey and sea salt", catMap.get("Snacks & Confectionery"), "Wonderful", 238.00, 446.25, 30, 93.0, today.plusDays(180), "https://images.unsplash.com/photo-1536591375315-1b8384b66970?w=300"),
                    createProduct("8901030050086", "QR-8901030050086", "Aged Balsamic Vinegar of Modena 250ml", "Gold medal barrel aged traditional Italian balsamic vinegar with dense syrupy notes", catMap.get("Staples & Groceries"), "Mazzetti", 357.00, 679.15, 22, 89.0, today.plusDays(720), "https://images.unsplash.com/photo-1474979266404-7eaacbcd87c5?w=300"),
                    createProduct("8901030060078", "QR-8901030060078", "Botanical Daily Hydrating Sunscreen SPF50 100ml", "Invisible broad-spectrum UVA/UVB lightweight protection with hyaluronic acid & niacinamide", catMap.get("Personal Care"), "LaRochePosay", 467.50, 1019.15, 28, 95.0, today.plusDays(500), "https://images.unsplash.com/photo-1556228720-195a672e8a03?w=300"),
                    createProduct("8901030070060", "QR-8901030070060", "Eco Power Citrus Dishwasher Tablets 30pk", "Plant-based degreasing all-in-one tablets that dissolve tough food residue naturally", catMap.get("Household & Cleaning"), "Ecover", 331.50, 636.65, 25, 87.0, today.plusDays(720), "https://images.unsplash.com/photo-1585421514738-01798e348b17?w=300"),
                    createProduct("8901030080069", "QR-8901030080069", "Organic Japanese Vegetable Gyoza 300g", "Thin crispy dumpling pastry stuffed with seasoned cabbage, shiitake mushrooms & ginger", catMap.get("Frozen Foods"), "Ajinomoto", 221.00, 442.00, 20, 90.0, today.plusDays(210), "https://images.unsplash.com/photo-1498654896293-37aacf113fd9?w=300")
            );
            productRepository.saveAll(list).forEach(p -> prodMap.put(p.getBarcode(), p));
        } else {
            productRepository.findAll().forEach(p -> prodMap.put(p.getBarcode(), p));
        }
        return prodMap;
    }

    private Product createProduct(String barcode, String qr, String name, String desc, Category cat, String brand, double cost, double price, int stock, double pop, LocalDate expiry, String img) {
        Product p = new Product();
        p.setBarcode(barcode);
        p.setQrCode(qr);
        p.setProductName(name);
        p.setDescription(desc);
        p.setCategory(cat);
        p.setBrand(brand);
        p.setCostPrice(BigDecimal.valueOf(cost));
        p.setSellingPrice(BigDecimal.valueOf(price));
        p.setStockQuantity(stock);
        p.setPopularityScore(pop);
        p.setCategoryPriority(cat != null ? cat.getPriority() : 50);
        p.setExpiryDate(expiry);
        p.setImageUrl(img);
        p.setActive(true);
        return p;
    }

    private void ensureSlotAssignments(Map<String, ShelfSlot> slotMap, Map<String, Product> prodMap) {
        assignSlot(slotMap, "SH-A1-R2-C2", prodMap, "8901030010011"); // Milk
        assignSlot(slotMap, "SH-A1-R2-C3", prodMap, "8901030010059"); // Eggs
        assignSlot(slotMap, "SH-A1-R2-C1", prodMap, "8901030020010"); // Sourdough
        assignSlot(slotMap, "SH-A2-R2-C2", prodMap, "8901030030057"); // Cola
        assignSlot(slotMap, "SH-A2-R2-C3", prodMap, "8901030030019"); // Coffee
        assignSlot(slotMap, "SH-B1-R2-C2", prodMap, "8901030040018"); // Crisps
        assignSlot(slotMap, "SH-B1-R2-C3", prodMap, "8901030040025"); // Chocolate
        assignSlot(slotMap, "SH-B2-R2-C2", prodMap, "8901030050024"); // Basmati Rice
        assignSlot(slotMap, "SH-B2-R2-C3", prodMap, "8901030050017"); // Olive Oil
        assignSlot(slotMap, "SH-C1-R2-C2", prodMap, "8901030070015"); // Detergent
        assignSlot(slotMap, "SH-C1-R2-C3", prodMap, "8901030070022"); // Fairy Dishwash
    }

    private void assignSlot(Map<String, ShelfSlot> slotMap, String slotCode, Map<String, Product> prodMap, String barcode) {
        ShelfSlot slot = slotMap.get(slotCode);
        Product product = prodMap.get(barcode);
        if (slot != null && product != null && slot.getCurrentProduct() == null) {
            slot.setCurrentProduct(product);
            shelfSlotRepository.save(slot);
        }
    }

    private void ensureArrangement(User adminUser, Map<String, Product> prodMap, Map<String, ShelfSlot> slotMap) {
        if (arrangementRepository.count() == 0) {
            Arrangement arr = new Arrangement();
            arr.setArrangementName("Baseline Smart Retail Arrangement v1.0");
            arr.setCreatedBy(adminUser);
            arr.setStatus("ACTIVE");
            arr.setAlgorithmType("WEIGHTED_PRIORITY");
            arr.setPopularityWeight(35.0);
            arr.setProfitWeight(25.0);
            arr.setCategoryWeight(20.0);
            arr.setDemandWeight(10.0);
            arr.setExpiryWeight(10.0);
            arr.setNotes("Default optimal layout placing highest velocity dairy, bakery, and beverages at eye-level prime slots.");
            Arrangement savedArr = arrangementRepository.save(arr);

            List<ArrangementItem> items = new ArrayList<>();
            addItem(items, savedArr, prodMap.get("8901030010011"), slotMap.get("SH-A1-R2-C2"), 92.4, 98.0, 94.1, 1, "Highest sales velocity & high dairy category priority matched with prime eye-level slot A1-R2-C2");
            addItem(items, savedArr, prodMap.get("8901030010059"), slotMap.get("SH-A1-R2-C3"), 90.8, 98.0, 93.0, 2, "Critical household staple with high popularity placed at eye-level slot A1-R2-C3");
            addItem(items, savedArr, prodMap.get("8901030020010"), slotMap.get("SH-A1-R2-C1"), 88.5, 92.0, 89.6, 3, "High daily fresh demand bakery loaf placed at front row slot A1-R2-C1");
            addItem(items, savedArr, prodMap.get("8901030030057"), slotMap.get("SH-A2-R2-C2"), 94.2, 96.0, 94.7, 4, "Top beverage popularity score (96) and high unit margin placed at center slot A2-R2-C2");
            addItem(items, savedArr, prodMap.get("8901030030019"), slotMap.get("SH-A2-R2-C3"), 91.0, 97.0, 92.8, 5, "Premium high profit margin coffee placed at eye-level slot A2-R2-C3");

            arrangementItemRepository.saveAll(items);
        }
    }

    private void addItem(List<ArrangementItem> list, Arrangement arr, Product p, ShelfSlot s, double prio, double vis, double assign, int pos, String reason) {
        if (p != null && s != null) {
            list.add(new ArrangementItem(arr, p, s.getShelf(), s, prio, vis, assign, pos, reason));
        }
    }

    private void ensureSalesData(Map<String, Product> prodMap) {
        if (salesDataRepository.count() == 0) {
            LocalDate today = LocalDate.now();
            List<SalesData> list = new ArrayList<>();
            addSales(list, prodMap.get("8901030010011"), 42, today.minusDays(1), 8925.00, 2499.00);
            addSales(list, prodMap.get("8901030010011"), 38, today.minusDays(2), 8075.00, 2261.00);
            addSales(list, prodMap.get("8901030010011"), 45, today.minusDays(3), 9562.50, 2677.50);
            addSales(list, prodMap.get("8901030010028"), 18, today.minusDays(1), 5339.70, 2126.70);
            addSales(list, prodMap.get("8901030010035"), 14, today.minusDays(1), 4522.00, 1785.00);
            addSales(list, prodMap.get("8901030010059"), 32, today.minusDays(1), 11424.00, 4624.00);
            addSales(list, prodMap.get("8901030020010"), 20, today.minusDays(1), 5440.00, 2890.00);
            addSales(list, prodMap.get("8901030020027"), 35, today.minusDays(1), 6247.50, 2975.00);
            addSales(list, prodMap.get("8901030030019"), 22, today.minusDays(1), 13071.30, 5965.30);
            addSales(list, prodMap.get("8901030030026"), 25, today.minusDays(1), 11050.00, 4887.50);
            addSales(list, prodMap.get("8901030030057"), 48, today.minusDays(1), 17136.00, 8160.00);
            addSales(list, prodMap.get("8901030040018"), 36, today.minusDays(1), 7619.40, 4253.40);
            addSales(list, prodMap.get("8901030040025"), 28, today.minusDays(1), 7830.20, 4022.20);
            addSales(list, prodMap.get("8901030050017"), 15, today.minusDays(1), 11462.25, 5724.75);
            addSales(list, prodMap.get("8901030050024"), 19, today.minusDays(1), 18572.50, 8559.50);
            addSales(list, prodMap.get("8901030060016"), 20, today.minusDays(1), 6783.00, 3213.00);
            addSales(list, prodMap.get("8901030070015"), 16, today.minusDays(1), 12226.40, 5698.40);
            addSales(list, prodMap.get("8901030070022"), 30, today.minusDays(1), 7624.50, 4054.50);
            salesDataRepository.saveAll(list);
        }
    }

    private void addSales(List<SalesData> list, Product p, int qty, LocalDate date, double rev, double prof) {
        if (p != null) {
            list.add(new SalesData(p, qty, date, BigDecimal.valueOf(rev), BigDecimal.valueOf(prof)));
        }
    }

    private void ensureProductScans(User admin, User manager, User staff, Map<String, Product> prodMap) {
        if (productScanRepository.count() == 0) {
            List<ProductScan> list = new ArrayList<>();
            Product p1 = prodMap.get("8901030010011");
            Product p14 = prodMap.get("8901030030057");
            Product p20 = prodMap.get("8901030050024");
            Product p10 = prodMap.get("8901030030019");

            if (p1 != null) list.add(new ProductScan(p1, p1.getBarcode(), admin, "BARCODE"));
            if (p14 != null) list.add(new ProductScan(p14, p14.getBarcode(), manager, "BARCODE"));
            if (p20 != null) list.add(new ProductScan(p20, p20.getBarcode(), staff, "QR"));
            if (p10 != null) list.add(new ProductScan(p10, p10.getBarcode(), admin, "BARCODE"));

            productScanRepository.saveAll(list);
        }
    }

    private void ensureAuditLogs(User admin, User manager, User staff) {
        if (auditLogRepository.count() == 0) {
            List<AuditLog> list = List.of(
                    new AuditLog(admin, "admin", "SYSTEM_INITIALIZATION", "SYSTEM", "1", "Initial database schema and seed dataset loaded successfully", "127.0.0.1"),
                    new AuditLog(admin, "admin", "ARRANGEMENT_GENERATED", "ARRANGEMENT", "1", "Generated Baseline Smart Retail Arrangement v1.0 using Weighted Priority Sorting", "127.0.0.1"),
                    new AuditLog(manager, "manager", "LOGIN", "AUTH", "2", "Manager logged into Supermarket Control Panel", "127.0.0.1"),
                    new AuditLog(staff, "staff", "BARCODE_SCANNED", "PRODUCT", "1", "Staff scanned barcode 8901030010011 (Farm Fresh Whole Milk 1L)", "127.0.0.1")
            );
            auditLogRepository.saveAll(list);
        }
    }
}
