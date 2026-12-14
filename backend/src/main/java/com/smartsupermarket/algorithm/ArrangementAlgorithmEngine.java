package com.smartsupermarket.algorithm;

import com.smartsupermarket.entity.Product;
import com.smartsupermarket.entity.ShelfSlot;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class ArrangementAlgorithmEngine {

    private final ArrangementExplanationGenerator explanationGenerator;

    public ArrangementAlgorithmEngine(ArrangementExplanationGenerator explanationGenerator) {
        this.explanationGenerator = explanationGenerator;
    }

    public List<ProductScoringFactors> calculateProductScores(
            List<Product> products,
            String algorithmTypeStr,
            double wPop,
            double wProfit,
            double wCat,
            double wDemand,
            double wExpiry,
            Map<Long, Integer> recentSalesMap) {

        AlgorithmType algorithmType = AlgorithmType.fromString(algorithmTypeStr);

        // Find max profit for normalization
        double maxProfit = products.stream()
                .map(p -> p.getProfit() != null ? p.getProfit().doubleValue() : 0.0)
                .max(Double::compareTo)
                .orElse(425.0);
        if (maxProfit <= 0.0) maxProfit = 425.0;

        List<ProductScoringFactors> scoredList = new ArrayList<>();

        for (Product product : products) {
            // 1. Popularity (0 - 100)
            double popScore = product.getPopularityScore() != null ? product.getPopularityScore() : 50.0;

            // 2. Normalized Profit (0 - 100)
            double unitProfit = product.getProfit() != null ? product.getProfit().doubleValue() : 0.0;
            double normProfit = Math.min(100.0, Math.max(0.0, (unitProfit / maxProfit) * 100.0));

            // 3. Category Priority (0 - 100)
            double catScore = product.getCategory() != null && product.getCategory().getPriority() != null
                    ? product.getCategory().getPriority().doubleValue()
                    : 50.0;

            // 4. Stock Demand (0 - 100)
            int salesVol = recentSalesMap.getOrDefault(product.getId(), 15);
            int stock = product.getStockQuantity() != null ? product.getStockQuantity() : 10;
            double demandScore = Math.min(100.0, Math.max(10.0, (salesVol * 2.0) + (stock < 15 ? 30.0 : 10.0)));

            // 5. Expiry Urgency (0 - 100)
            double expiryScore = 20.0;
            if (product.getExpiryDate() != null) {
                long daysUntil = ChronoUnit.DAYS.between(LocalDate.now(), product.getExpiryDate());
                if (daysUntil <= 3) {
                    expiryScore = 100.0;
                } else if (daysUntil <= 7) {
                    expiryScore = 90.0;
                } else if (daysUntil <= 14) {
                    expiryScore = 75.0;
                } else if (daysUntil <= 30) {
                    expiryScore = 60.0;
                } else if (daysUntil <= 90) {
                    expiryScore = 40.0;
                } else {
                    expiryScore = 20.0;
                }
            }

            // Priority Score calculation based on Algorithm Type
            double priorityScore;
            switch (algorithmType) {
                case PROFIT_BASED:
                    priorityScore = (normProfit * 0.60) + (popScore * 0.20) + (catScore * 0.20);
                    break;
                case POPULARITY_BASED:
                    priorityScore = (popScore * 0.65) + (normProfit * 0.20) + (demandScore * 0.15);
                    break;
                case CATEGORY_PRIORITY:
                    priorityScore = (catScore * 0.60) + (popScore * 0.20) + (normProfit * 0.20);
                    break;
                case EXPIRY_URGENCY:
                    priorityScore = (expiryScore * 0.65) + (popScore * 0.20) + (catScore * 0.15);
                    break;
                case WEIGHTED_PRIORITY:
                default:
                    double totalWeight = wPop + wProfit + wCat + wDemand + wExpiry;
                    if (totalWeight <= 0) totalWeight = 100.0;
                    priorityScore = ((popScore * wPop) + (normProfit * wProfit) + (catScore * wCat) + (demandScore * wDemand) + (expiryScore * wExpiry)) / totalWeight;
                    break;
            }

            // Bound priorityScore between 0 and 100
            priorityScore = Math.round(Math.min(100.0, Math.max(0.0, priorityScore)) * 10.0) / 10.0;

            scoredList.add(new ProductScoringFactors(
                    product, popScore, normProfit, catScore, demandScore, expiryScore, priorityScore
            ));
        }

        // Sort descending by calculated priority score
        scoredList.sort((a, b) -> Double.compare(b.getCalculatedPriorityScore(), a.getCalculatedPriorityScore()));

        return scoredList;
    }

    public static class AssignmentResult {
        private final Product product;
        private final ShelfSlot slot;
        private final double priorityScore;
        private final double slotVisibilityScore;
        private final double assignmentScore;
        private final String placementReason;

        public AssignmentResult(Product product, ShelfSlot slot, double priorityScore, double slotVisibilityScore, double assignmentScore, String placementReason) {
            this.product = product;
            this.slot = slot;
            this.priorityScore = priorityScore;
            this.slotVisibilityScore = slotVisibilityScore;
            this.assignmentScore = assignmentScore;
            this.placementReason = placementReason;
        }

        public Product getProduct() {
            return product;
        }

        public ShelfSlot getSlot() {
            return slot;
        }

        public double getPriorityScore() {
            return priorityScore;
        }

        public double getSlotVisibilityScore() {
            return slotVisibilityScore;
        }

        public double getAssignmentScore() {
            return assignmentScore;
        }

        public String getPlacementReason() {
            return placementReason;
        }
    }

    public List<AssignmentResult> matchProductsToSlots(List<ProductScoringFactors> scoredProducts, List<ShelfSlot> availableSlots, String algorithmType) {
        List<AssignmentResult> results = new ArrayList<>();

        // Sort available slots by visibility score descending
        List<ShelfSlot> sortedSlots = new ArrayList<>(availableSlots);
        sortedSlots.sort((s1, s2) -> Double.compare(s2.getVisibilityScore(), s1.getVisibilityScore()));

        int count = Math.min(scoredProducts.size(), sortedSlots.size());

        for (int i = 0; i < count; i++) {
            ProductScoringFactors factor = scoredProducts.get(i);
            ShelfSlot slot = sortedSlots.get(i);

            double priScore = factor.getCalculatedPriorityScore();
            double visScore = slot.getVisibilityScore();
            double assignmentScore = Math.round(((priScore * 0.70) + (visScore * 0.30)) * 10.0) / 10.0;

            String explanation = explanationGenerator.generateExplanation(factor, slot, assignmentScore, algorithmType);

            results.add(new AssignmentResult(factor.getProduct(), slot, priScore, visScore, assignmentScore, explanation));
        }

        return results;
    }
}
