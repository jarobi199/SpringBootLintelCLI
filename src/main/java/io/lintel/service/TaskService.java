package io.lintel.service;

import io.github.kusoroadeolu.clique.Clique;
import io.github.kusoroadeolu.clique.components.Table;
import io.github.kusoroadeolu.clique.configuration.TableType;
import io.lintel.enums.TaskStatus;
import io.lintel.exception.RuleViolationException;
import io.lintel.interfaces.CostModel;
import io.lintel.model.Phase;
import io.lintel.model.Project;
import io.lintel.model.Task;
import io.lintel.model.Vendor;
import io.lintel.repository.TaskRepository;
import io.lintel.repository.VendorRepository;
import io.lintel.util.InputHandler;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TaskService {

    private final BudgetService budgetService;
    private final TaskRepository taskRepository;
    private final VendorRepository vendorRepository;

    public TaskService(BudgetService budgetService, TaskRepository taskRepository, VendorRepository vendorRepository) {
        this.budgetService = budgetService;
        this.taskRepository = taskRepository;
        this.vendorRepository = vendorRepository;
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

    public List<Task> getDependsOn(Task task) {
        return task.getDependsOn().stream().flatMap(taskId -> taskRepository.findById(taskId).stream()).toList();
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

    public void moveTask(Task task, Phase targetPhase) {
        task.setPhaseId(targetPhase.getId());
        taskRepository.save(task);
    }

    public void addTask(Phase phase, String name, LocalDate startDate, int duration, String notes, CostModel costModel, Vendor vendor) {
        Task task = new Task(phase.getId(), (vendor != null) ? vendor.getId() : null, name, startDate, duration, TaskStatus.NOT_STARTED, costModel, notes);
        taskRepository.save(task);
    }

    public Task listTasksAndSelect(Phase phase) {
        Task task = null;
        List<Task> tasks = budgetService.tasksOf(phase);

        if(!tasks.isEmpty()) {
            task = InputHandler.selectFromList(tasks,  "Please select a task:");
        }
        else
        {
            System.out.println("There are no tasks in this phase for this project.");
        }

        return task;
    }

    public Task listTasksAndSelect(List<Task> tasks) {
        Task task = null;

        if(!tasks.isEmpty()) {
            task = InputHandler.selectFromList(tasks,  "Please select a task:");
        }
        else
        {
            System.out.println("There are no tasks in this phase for this project.");
        }

        return task;
    }

    public void viewDetail(Task task, Project project) {
        System.out.println("| TASK DETAIL |");
        Table taskTable = Clique.table(TableType.BOX_DRAW)
                .headers(
                        "[*blue, bold]NAME[/]",
                        "[*blue, bold]VENDOR NAME[/]",
                        "[*blue, bold]START DATE[/]",
                        "[*blue, bold]END DATE[/]",
                        "[*blue, bold]DURATION[/]",
                        "[*blue, bold]STATUS[/]",
                        "[*blue, bold]COST DESCRIPTION[/]",
                        "[*blue, bold]ESTIMATED COST[/]",
                        "[*blue, bold]ACTUAL COST[/]",
                        "[*blue, bold]PROJECTED COST[/]",
                        "[*blue, bold]NOTES[/]"
                );
        String vendorName  = Optional.ofNullable(task.getVendorId())
                .flatMap(vendorRepository::findById)
                .map(Vendor::getName)
                .orElse("N/A");
        taskTable.row(task.getName(),vendorName, task.getStartDate().toString(), task.getEndDate().toString(), String.valueOf(task.getDurationDays()), task.getStatus().toString(), task.getCostModel().describe(),
                InputHandler.formatAsMoney(task.getEstimatedCost().doubleValue()), InputHandler.formatAsMoney(task.getActualCost().doubleValue()), InputHandler.formatAsMoney(task.getProjectedCost().doubleValue()), task.getNotes());
        taskTable.render();
        System.out.println();

       if(!task.getDependsOn().isEmpty()) {
           List<Task> dependOnList = new ArrayList<>();
           System.out.println("| DEPENDS ON |");
           for(String dependsOnId : task.getDependsOn()) {
               taskRepository.findById(dependsOnId).ifPresent(dependOnList::add);
           }
           displayTasks(dependOnList);
       }

        List<Task> dependencies = getDependents(project, task.getId());
        if (!dependencies.isEmpty()) {
            System.out.println("| DEPENDENTS |");
            displayTasks(dependencies);
        }
    }

    public void displayTasks(List<Task> tasks) {
        Table taskTable = Clique.table(TableType.BOX_DRAW)
                .headers(
                        "[*blue, bold]NAME[/]",
                        "[*blue, bold]START DATE[/]",
                        "[*blue, bold]END DATE[/]",
                        "[*blue, bold]STATUS[/]",
                        "[*blue, bold]VENDOR[/]",
                        "[*blue, bold]ESTIMATED COST[/]",
                        "[*blue, bold]ACTUAL COST[/]",
                        "[*blue, bold]PROJECTED COST[/]"
                );
        tasks.forEach(task -> {
            String vendorName = "N/A";
            if (task.getVendorId() != null) {
                Optional<Vendor> vendor = vendorRepository.findById(task.getVendorId());
                if (vendor.isPresent()) {
                    vendorName = vendor.get().getName();
                }
            }
            taskTable.row(task.getName(), task.getStartDate().toString(), task.getEndDate().toString(), task.getStatus().toString(), vendorName,
                    InputHandler.formatAsMoney(task.getEstimatedCost().doubleValue()), InputHandler.formatAsMoney(task.getActualCost().doubleValue()), InputHandler.formatAsMoney(task.getProjectedCost().doubleValue()));
        });
        taskTable.render();
    }

    public void removeDependsOn(Task task, Task dependsOn) {
        task.getDependsOn().remove(dependsOn.getId());
        taskRepository.save(task);
    }

    public void updateStatus(Task task, TaskStatus status) {
        task.setStatus(status);
        taskRepository.save(task);
    }

    public boolean recordClearActualCost(Task task, int choice, BigDecimal amount) {
        boolean result = false;

        try {
            switch (choice) {
                case 1 -> task.recordActualCost(amount);
                case 2 -> task.setActualCost(null);
                default -> throw new RuleViolationException("Please select 1 to record or 2 to clear.");
            }
            taskRepository.save(task);
            result = true;
        }
        catch (RuleViolationException e) {
            System.out.println(e.getMessage());
        }

        return result;
    }

    public Task editTask(Task task, String name, LocalDate startDate, int duration, String notes, CostModel costModel, Vendor vendor) {
        task.setName(name);
        task.setStartDate(startDate);
        task.setDurationDays(duration);
        task.setNotes(notes);
        task.setCostModel(costModel);
        if((vendor != null) && (!vendor.getId().equals(task.getVendorId()))) {
            task.setVendorId(vendor.getId());
        }

       return taskRepository.save(task);
    }
}
