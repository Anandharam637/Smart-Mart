# Smart Supermarket Product Arrangement Algorithm — Mathematical & Technical Specification

## 1. Mathematical Formulation & Architecture

The **Smart Supermarket Product Arrangement Engine** calculates optimal 2D shelf-slot allocations using a multi-factor weighted scoring function combined with customer eye-level visibility matching.

### 1.1. Product Priority Score Equation

For each active product $p$, its baseline Priority Score $S_{\text{priority}}(p) \in [0, 100]$ is computed as follows:

$$
S_{\text{priority}}(p) = (F_{\text{pop}}(p) \times W_{\text{pop}}) + (F_{\text{prof}}(p) \times W_{\text{prof}}) + (F_{\text{cat}}(p) \times W_{\text{cat}}) + (F_{\text{dem}}(p) \times W_{\text{dem}}) + (F_{\text{exp}}(p) \times W_{\text{exp}})
$$

Where the factor weights satisfy the normalization constraint:
$$
\sum_{i \in \{\text{pop}, \text{prof}, \text{cat}, \text{dem}, \text{exp}\}} W_i = 1.00 \quad (100\%)
$$

---

## 2. Factor Definitions & Normalization

### 2.1. Factor 1: Popularity Velocity ($F_{\text{pop}}$)
- **Source**: Historical customer checkout scan velocity and purchase frequency.
- **Range**: Normalized to $[0.0, 100.0]$.
- **Default Weight ($W_{\text{pop}}$)**: **$0.35$ (35%)**

### 2.2. Factor 2: Profit Margin ($F_{\text{prof}}$)
- **Source**: Net profit margin per item unit, calculated as $\text{Selling Price} - \text{Cost Price}$.
- **Formula**:
  $$
  \text{Margin \%} = \frac{\text{Selling Price} - \text{Cost Price}}{\text{Cost Price}} \times 100
  $$
  $$
  F_{\text{prof}}(p) = \min(100.0, (\text{Margin \%} \times 0.6) + (\text{Profit Dollar Amount} \times 8.0))
  $$
- **Default Weight ($W_{\text{prof}}$)**: **$0.25$ (25%)**

### 2.3. Factor 3: Category Priority ($F_{\text{cat}}$)
- **Source**: Supermarket category management department weight (e.g. Dairy = 90, Produce = 85, Staples = 70).
- **Default Weight ($W_{\text{cat}}$)**: **$0.20$ (20%)**

### 2.4. Factor 4: Stock Demand Velocity ($F_{\text{dem}}$)
- **Source**: 30-day trailing sales volume ($V_{30}$) vs. current available inventory ($Q$).
- **Formula**:
  $$
  F_{\text{dem}}(p) = \min(100.0, \max(10.0, \frac{V_{30}}{\max(1, Q)} \times 40.0))
  $$
- **Default Weight ($W_{\text{dem}}$)**: **$0.10$ (10%)**

### 2.5. Factor 5: Expiry Urgency ($F_{\text{exp}}$)
- **Source**: Days remaining until perishable batch expiration ($D = \text{Expiry Date} - \text{Today}$).
- **Formula**:
  - If $D \le 3$ days: $F_{\text{exp}}(p) = 100.0$ (Critical clearance fronting required)
  - If $D \le 7$ days: $F_{\text{exp}}(p) = 85.0$ (High urgency)
  - If $D \le 14$ days: $F_{\text{exp}}(p) = 65.0$ (Moderate urgency)
  - If $D \le 30$ days: $F_{\text{exp}}(p) = 40.0$
  - If $D > 30$ days: $F_{\text{exp}}(p) = 15.0$ (Standard shelf stability)
- **Default Weight ($W_{\text{exp}}$)**: **$0.10$ (10%)**

---

## 3. Shelf Slot Visibility & Placement Matching

### 3.1. Physical Slot Visibility Scoring ($V_{\text{slot}}$)
Customer eye-level zone (Row 2, 120cm - 160cm off the floor) receives the highest traffic attention:
- **Row 2 (Eye-Level Prime Zone)**: Base score **$92.0\% - 98.0\%$** (Center columns receive $+6.0\%$ center-column focal boost).
- **Row 1 (Top Tier Reach Zone)**: Base score **$70.0\% - 75.0\%$**.
- **Row 3 (Bottom Tier Heavy/Bulk Zone)**: Base score **$40.0\% - 50.0\%$**.

### 3.2. Assignment Match Score
The algorithm assigns ranked products to ranked shelf slots by maximizing the overall store Assignment Score:

$$
S_{\text{assignment}}(p, s) = (S_{\text{priority}}(p) \times 0.70) + (V_{\text{slot}}(s) \times 0.30)
$$

High-priority products ($S_{\text{priority}} \ge 80$) are strictly channeled into Eye-Level Prime slots ($V_{\text{slot}} \ge 90\%$), driving sales conversion for highest-yield inventory.

---

## 4. Transparent Explainability Engine

When an arrangement is generated, `ArrangementExplanationGenerator` dynamically constructs an interpretable, human-readable justification for every single slot:

```
"Assigned to Prime Eye-Level Slot SH-A1-R2-C3 (Visibility: 98.0%) due to exceptional customer popularity velocity (95/100) and healthy profit margin (+$1.80). Priority Score: 89.2."
```
