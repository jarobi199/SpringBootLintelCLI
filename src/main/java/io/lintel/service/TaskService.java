package io.lintel.service;

import io.lintel.enums.TaskStatus;
import io.lintel.exception.RuleViolationException;
import io.lintel.interfaces.CostModel;
import io.lintel.model.Phase;
import io.lintel.model.Project;
import io.lintel.model.Task;
import io.lintel.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TaskService {

    private final BudgetService budgetService;
    private final TaskRepository taskRepository;

    public TaskService(BudgetService budgetService, TaskRepository taskRepository) {
        this.budgetService = budgetService;
        this.taskRepository = taskRepository;
    }

    public boolean addDependency(Project project, Task task, Task dependsOn) {
        boolean result = false;
        try {
            if (task.getId().equals(dependsOn.getId())) {
                throw new RuleViolationException("A task cannot depend on itself.");
            }

            if (task.getDependsOn().contains(dependsOn.getId())) {
                throw new RuleViolationException("That dependency already exists.");
            }

            if (wouldCreateCycle(budgetService.tasksOf(project), task.getId(), dependsOn.getId())) {
                throw new RuleViolationException("That dependency would create a circular dependency.");
            }

            task.getDependsOn().add(dependsOn.getId());
            taskRepository.save(task);
            result = true;
        }
        catch (RuleViolationException e) {
            System.out.println(e.getMessage());
        }

        return result;
    }

    private boolean wouldCreateCycle(List<Task> tasks, String taskId, String dependsOnId) {
        boolean result = false;
        Map<String, Task> byId = tasks.stream().collect(Collectors.toMap(Task::getId, t -> t));
        Deque<String> stack = new ArrayDeque<>();
        Set<String> seen = new HashSet<>();
        stack.push(dependsOnId);
        while (!stack.isEmpty()) {
            String current = stack.pop();
            if (current.equals(taskId)) {
                result = true; // the walk led back to the task
                break;
            }
            if (seen.add(current) && byId.containsKey(current)) {
                byId.get(current).getDependsOn().forEach(stack::push);
            }
        }

        return result;
    }

    public List<Task> getDependents(Project project, String taskId) {
        return budgetService.tasksOf(project).stream()
                .filter(task -> task.getDependsOn().contains(taskId))
                .toList();
    }

    public boolean removeTask(Project project, Task task) {
        boolean result = false;
        try {
            List<Task> dependents = getDependents(project, task.getId());
            if (!dependents.isEmpty()) {
                throw new RuleViolationException("Other tasks depend on this task: "
                        + dependents.stream().map(Task::getName).collect(Collectors.joining(", ")));
            }
            taskRepository.delete(task);
            result = true;
        } catch (RuleViolationException e) {
            System.out.println(e.getMessage());
        }

        return result;
    }

    // moving a task is just a new phaseId — the id and every dependency survive
    public void moveTask(Task task, Phase targetPhase) {
        task.setPhaseId(targetPhase.getId());
        taskRepository.save(task);
    }

    public void addTask(Phase phase, String name, LocalDate startDate, int duration, String notes, CostModel costModel) {
        Task task = new Task(phase.getId(), null, name, startDate, duration, TaskStatus.NOT_STARTED, costModel, notes);
        taskRepository.save(task);
    }

}
