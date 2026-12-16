package io.lintel.interfaces;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface BudgetNode {
    String getLabel();
    List<? extends BudgetNode> getChildren();        // empty for a Task
    BigDecimal getEstimatedCost();
    BigDecimal getActualCost();
    BigDecimal getProjectedCost();
    LocalDate getStartDate();                        // null when there are no tasks
    LocalDate getEndDate();
}
