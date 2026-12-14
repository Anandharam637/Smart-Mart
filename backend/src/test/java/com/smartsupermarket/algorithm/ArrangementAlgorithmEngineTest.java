package com.smartsupermarket.algorithm;

import com.smartsupermarket.entity.Category;
import com.smartsupermarket.entity.Product;
import com.smartsupermarket.entity.Shelf;
import com.smartsupermarket.entity.ShelfSlot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class ArrangementAlgorithmEngineTest {

    private ArrangementAlgorithmEngine engine;

    @BeforeEach
    public void setup() {
        ArrangementExplanationGenerator explanationGenerator = new ArrangementExplanationGenerator();
        engine = new ArrangementAlgorithmEngine(explanationGenerator);
    }

    @Test
    public void testWeightedPrioritySorting() {
        Category dairy = new Category("Dairy", 90, "Fresh dairy", "#3b82f6", "Milk");
        dairy.setId(1L);

        Category snacks = new Category("Snacks", 70, "Crispy snacks", "#ec4899", "Cookie");
        snacks.setId(2L);

        Product p1 = new Product();
        p1.setId(1L);
        p1.setProductName("Farm Fresh Milk");
        p1.setBarcode("890101");
        p1.setCategory(dairy);
        p1.setPopularityScore(95.0);
        p1.setCategoryPriority(90);
        p1.setSellingPrice(new BigDecimal("255.00"));
        p1.setCostPrice(new BigDecimal("170.00"));
        p1.setProfit(new BigDecimal("85.00"));
        p1.setStockQuantity(50);
        p1.setExpiryDate(LocalDate.now().plusDays(5)); // Urgent

        Product p2 = new Product();
        p2.setId(2L);
        p2.setProductName("Potato Chips");
        p2.setBarcode("890102");
        p2.setCategory(snacks);
        p2.setPopularityScore(60.0);
        p2.setCategoryPriority(70);
        p2.setSellingPrice(new BigDecimal("170.00"));
        p2.setCostPrice(new BigDecimal("127.50"));
        p2.setProfit(new BigDecimal("42.50"));
        p2.setStockQuantity(20);
        p2.setExpiryDate(LocalDate.now().plusDays(120));

        List<Product> products = Arrays.asList(p1, p2);
        Map<Long, Integer> salesMap = Map.of(1L, 40, 2L, 10);

        List<ProductScoringFactors> scored = engine.calculateProductScores(
                products, "WEIGHTED_PRIORITY", 35.0, 25.0, 20.0, 10.0, 10.0, salesMap
        );

        assertNotNull(scored);
        assertEquals(2, scored.size());
        // Milk should have significantly higher priority score due to popularity (95), category priority (90), and expiry urgency
        assertTrue(scored.get(0).getCalculatedPriorityScore() > scored.get(1).getCalculatedPriorityScore());
        assertEquals("Farm Fresh Milk", scored.get(0).getProduct().getProductName());
    }

    @Test
    public void testSlotMatchingAndExplanation() {
        Category bev = new Category("Beverages", 80, "Drinks", "#06b6d4", "Coffee");
        bev.setId(3L);

        Product p = new Product();
        p.setId(10L);
        p.setProductName("Organic Roast Coffee");
        p.setBarcode("890103");
        p.setCategory(bev);
        p.setPopularityScore(90.0);
        p.setCategoryPriority(80);
        p.setSellingPrice(new BigDecimal("680.00"));
        p.setCostPrice(new BigDecimal("340.00"));
        p.setProfit(new BigDecimal("340.00"));
        p.setStockQuantity(30);

        Shelf shelf = new Shelf("SH-A1", "Main Rack", "Aisle A", "Section 1", 3, 3);
        shelf.setId(1L);

        ShelfSlot primeSlot = new ShelfSlot(shelf, "SH-A1-R2-C2", 2, 2, 98.0, 25);
        primeSlot.setId(100L);

        ShelfSlot bottomSlot = new ShelfSlot(shelf, "SH-A1-R3-C1", 3, 1, 45.0, 25);
        bottomSlot.setId(101L);

        List<ProductScoringFactors> scored = engine.calculateProductScores(
                List.of(p), "WEIGHTED_PRIORITY", 35.0, 25.0, 20.0, 10.0, 10.0, Map.of(10L, 25)
        );

        List<ArrangementAlgorithmEngine.AssignmentResult> results = engine.matchProductsToSlots(
                scored, Arrays.asList(bottomSlot, primeSlot), "WEIGHTED_PRIORITY"
        );

        assertNotNull(results);
        assertEquals(1, results.size());
        // Should match to prime eye-level slot (98.0 visibility)
        assertEquals("SH-A1-R2-C2", results.get(0).getSlot().getSlotCode());
        assertNotNull(results.get(0).getPlacementReason());
        assertTrue(results.get(0).getPlacementReason().contains("SH-A1-R2-C2"));
    }
}
