package com.smartsupermarket.algorithm;

import com.smartsupermarket.entity.Product;
import com.smartsupermarket.entity.ShelfSlot;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Component
public class ArrangementExplanationGenerator {

    public String generateExplanation(ProductScoringFactors factors, ShelfSlot slot, double assignmentScore, String algorithmType) {
        Product p = factors.getProduct();
        StringBuilder sb = new StringBuilder();

        sb.append(String.format("Assigned to Slot %s (Row %d, Col %d) on '%s'. ",
                slot.getSlotCode(),
                slot.getRowNumber(),
                slot.getColumnNumber(),
                slot.getShelf() != null ? slot.getShelf().getShelfName() : "Main Display"));

        sb.append(String.format("Priority Score: %.1f | Slot Visibility: %.1f | Match Score: %.1f. ",
                factors.getCalculatedPriorityScore(),
                slot.getVisibilityScore(),
                assignmentScore));

        sb.append("Key Factors: [");

        // Popularity
        if (p.getPopularityScore() >= 85.0) {
            sb.append(String.format("High Consumer Popularity (%.0f/100); ", p.getPopularityScore()));
        } else if (p.getPopularityScore() >= 70.0) {
            sb.append(String.format("Moderate Popularity (%.0f/100); ", p.getPopularityScore()));
        }

        // Profit
        if (p.getProfit() != null && p.getProfit().doubleValue() >= 170.0) {
            sb.append(String.format("High Unit Margin (₹%.2f profit); ", p.getProfit().doubleValue()));
        }

        // Category Priority
        if (p.getCategory() != null) {
            sb.append(String.format("Category '%s' Priority (%d/100); ",
                    p.getCategory().getCategoryName(),
                    p.getCategory().getPriority()));
        }

        // Expiry
        if (p.getExpiryDate() != null) {
            long daysUntil = ChronoUnit.DAYS.between(LocalDate.now(), p.getExpiryDate());
            if (daysUntil <= 14) {
                sb.append(String.format("Expiring in %d days (Urgent front visibility); ", Math.max(0, daysUntil)));
            }
        }

        // Shelf visibility tier
        if (slot.getRowNumber() == 2 || slot.getVisibilityScore() >= 90.0) {
            sb.append("Prime Eye-Level High Traffic Position");
        } else if (slot.getVisibilityScore() >= 70.0) {
            sb.append("Top Shelf Good Visibility Position");
        } else {
            sb.append("Bottom Shelf Bulk/Base Position");
        }

        sb.append("]");

        return sb.toString();
    }
}
