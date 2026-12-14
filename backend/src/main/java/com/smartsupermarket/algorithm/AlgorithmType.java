package com.smartsupermarket.algorithm;

public enum AlgorithmType {
    WEIGHTED_PRIORITY("Weighted Priority Sorting (Multi-Factor)"),
    PROFIT_BASED("Profit-Margin Maximization"),
    POPULARITY_BASED("Popularity & Customer Demand Priority"),
    CATEGORY_PRIORITY("Category Strategic Priority"),
    EXPIRY_URGENCY("Expiry-Urgency & Waste Minimization");

    private final String displayName;

    AlgorithmType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static AlgorithmType fromString(String type) {
        if (type == null) return WEIGHTED_PRIORITY;
        for (AlgorithmType at : values()) {
            if (at.name().equalsIgnoreCase(type)) {
                return at;
            }
        }
        return WEIGHTED_PRIORITY;
    }
}
