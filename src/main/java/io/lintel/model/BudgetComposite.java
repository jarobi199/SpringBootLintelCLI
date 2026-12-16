package io.lintel.model;

import io.lintel.interfaces.BudgetNode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.Objects;
import java.util.function.Function;

public abstract class BudgetComposite implements BudgetNode {

    @Override
    public BigDecimal getEstimatedCost() {
        return sum(BudgetNode::getEstimatedCost);
    }

    @Override
    public BigDecimal getActualCost() {
        return sum(BudgetNode::getActualCost);
    }

    @Override
    public BigDecimal getProjectedCost() {
        return sum(BudgetNode::getProjectedCost);
    }

    @Override
    public LocalDate getStartDate() {
        return getChildren().stream().map(BudgetNode::getStartDate)
            .filter(Objects::nonNull).min(Comparator.naturalOrder()).orElse(null);
    }

    @Override
    public LocalDate getEndDate() {
        return getChildren().stream().map(BudgetNode::getEndDate)
            .filter(Objects::nonNull).max(Comparator.naturalOrder()).orElse(null);
    }

    private BigDecimal sum(Function<BudgetNode, BigDecimal> cost) {
        return getChildren().stream().map(cost)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}