package io.lintel.alert;

import io.lintel.enums.TaskStatus;
import io.lintel.interfaces.AlertStrategy;
import io.lintel.model.Project;
import io.lintel.model.Task;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class DependencyOrderStrategy implements AlertStrategy {

    @Override
    public boolean supports(Project project) { return project.isActive(); }

    @Override
    public List<AlertResult> evaluate(Project project) {
        List<AlertResult> results = new ArrayList<>();
        for (Task task : project.getAllTasks()) {
            if (task.getStatus() == TaskStatus.DONE) continue;
            for (String dependencyId : task.getDependsOn()) {
                Task dependency = project.findTask(dependencyId).orElseThrow();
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