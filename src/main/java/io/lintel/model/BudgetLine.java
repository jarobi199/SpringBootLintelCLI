package io.lintel.model;

import java.math.BigDecimal;

public record BudgetLine(String label, BigDecimal estimatedCost, BigDecimal actualCost, BigDecimal projectedCost, BigDecimal budget, boolean overBudget) {
}