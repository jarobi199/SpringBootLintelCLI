package io.lintel.alert;

import io.lintel.enums.AlertType;
import io.lintel.enums.TaskStatus;
import io.lintel.interfaces.AlertStrategy;
import io.lintel.model.Project;
import io.lintel.model.Task;
import io.lintel.service.BudgetService;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class DependencyOrderStrategy implements AlertStrategy {

    private final BudgetService budgetService;

    public DependencyOrderStrategy(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    @Override
    public boolean supports(Project project) { return project.isActive(); }

    @Override
    public List<AlertResult> evaluate(Project project) {
        List<AlertResult> results = new ArrayList<>();
        List<Task> tasks = budgetService.tasksOf(project);
        Map<String, Task> byId = tasks.stream().collect(Collectors.toMap(Task::getId, t -> t));
        for (Task task : tasks) {
            if (task.getStatus() == TaskStatus.DONE) continue;
            for (String dependencyId : task.getDependsOn()) {
                Task dependency = byId.get(dependencyId);
                if (!task.getStartDate().isAfter(dependency.getEndDate())) {
                    String message = String.format("Starts %s but depends on %s, which ends %s",
                            task.getStartDate(), dependency.getName(), dependency.getEndDate());
                    results.add(new AlertResult(project, AlertType.DEPENDENCY_ORDER,
                            task.getName(), message));
                }
            }
        }
        return results;
    }
}
