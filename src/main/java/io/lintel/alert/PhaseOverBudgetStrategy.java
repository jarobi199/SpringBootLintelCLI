package io.lintel.alert;

import io.lintel.enums.AlertType;
import io.lintel.interfaces.AlertStrategy;
import io.lintel.model.Phase;
import io.lintel.model.Project;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Component
public class PhaseOverBudgetStrategy implements AlertStrategy {

    @Override
    public boolean supports(Project project) { return project.isActive(); }

    @Override
    public List<AlertResult> evaluate(Project project) {
        List<AlertResult> results = new ArrayList<>();
        for (Phase phase : project.getPhases()) {
            BigDecimal projected = phase.getProjectedCost();
            BigDecimal budget = phase.getBudget();
            if (projected.compareTo(budget) > 0) {
                String message = String.format("Projected $%,.2f exceeds budget $%,.2f by $%,.2f",
                    projected, budget, projected.subtract(budget));
                results.add(new AlertResult(project, AlertType.PHASE_OVER_BUDGET,
                    phase.getName(), message));
            }
        }
        return results;
    }
}