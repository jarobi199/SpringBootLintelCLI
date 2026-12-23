package io.lintel.menu;

import io.lintel.enums.CostModelType;
import io.lintel.enums.ProjectStatus;
import io.lintel.factory.CostModelFactory;
import io.lintel.interfaces.CostModel;
import io.lintel.interfaces.IMenu;
import io.lintel.model.Phase;
import io.lintel.model.Project;
import io.lintel.model.Task;
import io.lintel.service.BudgetService;
import io.lintel.service.PhaseService;
import io.lintel.service.ProjectService;
import io.lintel.service.TaskService;
import io.lintel.util.InputHandler;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class TasksMenu implements IMenu {

    private final ProjectService projectService;
    private final PhaseService phaseService;
    private final TaskService taskService;
    private final BudgetService budgetService;

    public TasksMenu(ProjectService projectService, PhaseService phaseService, TaskService taskService, BudgetService budgetService) {
        this.projectService = projectService;
        this.phaseService = phaseService;
        this.taskService = taskService;
        this.budgetService = budgetService;
    }

    @Override
    public void show() {
        int choice;
        do {
            printOptions();
            choice = InputHandler.getIntegerInput();
            switch (choice) {
                case 1 -> viewTaskDetail();
                case 2 -> addTask();
                case 4 -> removeTask();
                case 7 -> addDependency();
                case 8 -> removeDependency();
            }
        }
        while (choice != 0);
    }

    public void removeDependency() {
        Project project = projectService.listProjectsAndSelect(null);
        if (project != null) {
            Phase phase = phaseService.listPhasesAndSelect(project);
            if (phase != null) {
                Task task = taskService.listTasksAndSelect(phase);
                if (task != null) {
                    List<Task> dependsOnList = taskService.getDependsOn(task);
                    if(!dependsOnList.isEmpty()) {
                        Task dependsOn = taskService.listTasksAndSelect(dependsOnList);
                        if(dependsOn != null) {
                            System.out.println("Are you sure you want to remove this dependency? (Y/N)");
                            boolean result = InputHandler.getBooleanInput();
                            if (result) {
                                taskService.removeDependsOn(task, dependsOn);
                                System.out.println("The dependency has been removed!");
                            }
                        }
                    }
                }
            }
        }
    }

    public void addDependency() {
        Project project = projectService.listProjectsAndSelect(null);
        if (project != null) {
            Phase phase = phaseService.listPhasesAndSelect(project);
            if (phase != null) {
                Task task = taskService.listTasksAndSelect(phase);
                if (task != null) {
                    List<Task> dependents = taskService.getDependents(project, task.getId());
                    List<Task> tasks = budgetService.tasksOf(project).stream().filter(t -> !dependents.contains(t)).toList();
                    Task dependsOn = taskService.listTasksAndSelect(tasks);
                    if (taskService.addDependency(project, task, dependsOn)) {
                        System.out.println("Task dependency has been added!");
                    }
                }
            }
        }
    }

    public void removeTask() {
        Project project = projectService.listProjectsAndSelect(null);
        if (project != null) {
            Phase phase = phaseService.listPhasesAndSelect(project);
            if (phase != null) {
                Task task = taskService.listTasksAndSelect(phase);
                if (task != null) {
                    System.out.println("Are you sure that you want to remove this task?");
                    boolean answer = InputHandler.getBooleanInput();
                    if ((answer)  && taskService.removeTask(project, task)) {
                        System.out.println("The task has been successfully removed!");
                    }
                }
            }
        }
    }

    public void viewTaskDetail() {
        Project project = projectService.listProjectsAndSelect(null);
        if (project != null) {
            Phase phase = phaseService.listPhasesAndSelect(project);
            if (phase != null) {
                Task task = taskService.listTasksAndSelect(phase);
                if (task != null) {
                    taskService.viewDetail(task, project);
                }
            }
        }
    }

    public void addTask() {
        Project project = projectService.listProjectsAndSelect(ProjectStatus.COMPLETED);
        if (project != null) {
            Phase phase = phaseService.listPhasesAndSelect(project);
            if (phase != null) {
                System.out.println("Enter the name of the task:");
                String name = InputHandler.getStringInput();
                System.out.println("Enter the start date (yyyy-MM-dd):");
                LocalDate startDate = InputHandler.getDateInput();
                System.out.println("Enter the duration of the task in days:");
                int duration = InputHandler.getIntegerInput();
                System.out.println("Enter the notes:");
                String notes = InputHandler.getStringInput();
                System.out.println("Enter the cost model type (FIXED_BID, HOURLY_LABOR, MATERIALS):");
                CostModelType costModelType = CostModelType.valueOf(InputHandler.getStringInput().toUpperCase());
                CostModel costModel = CostModelFactory.create(costModelType);

                taskService.addTask(phase, name, startDate, duration, notes, costModel);
                System.out.println("The task has been successfully added!");
            }
        }
    }

    public void printOptions() {
        System.out.println();
        System.out.println("[1] View task detail");
        System.out.println("[2] Add task");
        System.out.println("[3] Edit task");
        System.out.println("[4] Remove task");
        System.out.println("[5] Update task status");
        System.out.println("[6] Record / clear actual cost");
        System.out.println("[7] Add dependency");
        System.out.println("[8] Remove dependency");
        System.out.println("[0] Back");
        System.out.println("Please make a selection:");
    }

}
