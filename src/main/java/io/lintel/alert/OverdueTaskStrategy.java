package io.lintel.alert;

import io.lintel.enums.AlertType;
import io.lintel.enums.TaskStatus;
import io.lintel.interfaces.AlertStrategy;
import io.lintel.model.Project;
import io.lintel.model.Task;
import io.lintel.service.BudgetService;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Component
public class OverdueTaskStrategy implements AlertStrategy {

    private final BudgetService budgetService;

    public OverdueTaskStrategy(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    @Override
    public boolean supports(Project project) { return project.isActive(); }

    @Override
    public List<AlertResult> evaluate(Project project) {
        List<AlertResult> results = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (Task task : budgetService.tasksOf(project)) {
            boolean finished = task.getStatus() == TaskStatus.DONE;
            if (!finished && task.getEndDate().isBefore(today)) {
                long daysLate = ChronoUnit.DAYS.between(task.getEndDate(), today);
                String message = "Was due " + task.getEndDate()
                        + " (" + daysLate + " days overdue)";
                results.add(new AlertResult(project, AlertType.OVERDUE_TASK,
                        task.getName(), message));
            }
        }
        return results;
    }
}