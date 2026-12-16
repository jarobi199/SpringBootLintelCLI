package io.lintel.model;

import io.lintel.interfaces.BudgetNode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class Task implements BudgetNode {
    private String id = UUID.randomUUID().toString();   // replaced by the stored id on load
    private LocalDate startDate;
    private int durationDays;
    private BigDecimal actualCost;                      // null until recorded
    private CostModel costModel;                        // embedded strategy + its inputs
    private List<String> dependsOn = new ArrayList<>();

    @Override
    public List<BudgetNode> getChildren() {
        return List.of();
    }

    public LocalDate getEndDate() {
        return startDate.plusDays(durationDays - 1L);
    }

    public BigDecimal getEstimatedCost() {
        return costModel.calculateEstimate();
    }

    public BigDecimal getActualCost() {
        return actualCost == null ? BigDecimal.ZERO : actualCost;
    }

    // the over-budget alert uses this: money already spent replaces the forecast
    public BigDecimal getProjectedCost() {
        return actualCost != null ? actualCost : getEstimatedCost();
    }
}