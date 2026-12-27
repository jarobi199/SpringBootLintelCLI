package io.lintel.menu;

import io.lintel.enums.CostModelType;
import io.lintel.enums.ProjectStatus;
import io.lintel.enums.TaskStatus;
import io.lintel.factory.CostModelFactory;
import io.lintel.interfaces.CostModel;
import io.lintel.interfaces.IMenu;
import io.lintel.model.Phase;
import io.lintel.model.Project;
import io.lintel.model.Task;
import io.lintel.model.Vendor;
import io.lintel.service.*;
import io.lintel.util.InputHandler;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
public class TasksMenu implements IMenu {

    private final ProjectService projectService;
    private final PhaseService phaseService;
    private final TaskService taskService;
    private final BudgetService budgetService;
    private final VendorService vendorService;

    public TasksMenu(ProjectService projectService, PhaseService phaseService, TaskService taskService, BudgetService budgetService, VendorService vendorService) {
        this.projectService = projectService;
        this.phaseService = phaseService;
        this.taskService = taskService;
        this.budgetService = budgetService;
        this.vendorService = vendorService;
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
                case 3 -> editTask();
                case 4 -> removeTask();
                case 5 -> updateTaskStatus();
                case 6 -> recordClearActualCost();
                case 7 -> addDependency();
                case 8 -> removeDependency();
            }
        }
        while (choice != 0);
    }

    public void editTask() {
        Project project = projectService.listProjectsAndSelect(List.of(ProjectStatus.PLANNING, ProjectStatus.IN_PROGRESS, ProjectStatus.ON_HOLD));
        if (project != null) {
            Phase phase = phaseService.listPhasesAndSelect(project);
            if (phase != null) {
                Task task = taskService.listTasksAndSelect(phase);
                if (task != null) {
                    System.out.println("Enter the new name of the task:");
                    String name = InputHandler.getStringInput();
                    System.out.println("Enter the new start date (yyyy-MM-dd):");
                    LocalDate startDate = InputHandler.getDateInput();
                    System.out.println("Enter new the duration of the task in days:");
                    int duration = InputHandler.getIntegerInput();
                    System.out.println("Enter new the notes:");
                    String notes = InputHandler.getStringInput();
                    System.out.println("Enter the new cost model type (FIXED_BID, HOURLY_LABOR, MATERIALS):");
                    CostModelType costModelType = CostModelType.valueOf(InputHandler.getStringInput().toUpperCase());
                    CostModel costModel = CostModelFactory.create(costModelType);
                    Vendor vendor = vendorService.listNonRetiredVendorsAndSelect();
                    task = taskService.editTask(task, name, startDate, duration, notes, costModel, vendor);

                    System.out.println("Would you like to move the task to a new phase?:");
                    boolean move = InputHandler.getBooleanInput();
                    if (move) {
                        Phase newPhase = phaseService.listPhasesAndSelect(project);
                        if (newPhase != null) {
                            taskService.moveTask(task, newPhase);
                        }
                    }

                    System.out.println("The task has been successfully edited!");
                }
            }
        }
    }

    public void recordClearActualCost() {
        Project project = projectService.listProjectsAndSelect(List.of(ProjectStatus.PLANNING, ProjectStatus.IN_PROGRESS, ProjectStatus.ON_HOLD));

        if (project != null) {
            Phase phase = phaseService.listPhasesAndSelect(project);
            if (phase != null) {
                Task task = taskService.listTasksAndSelect(phase);
                if (task != null) {
                    System.out.println("Please select record or clear:");
                    System.out.println("[1] Record");
                    System.out.println("[2] Clear");
                    int choice = InputHandler.getIntegerInput();

                    BigDecimal amount = BigDecimal.ZERO;
                    boolean proceed = true;

                    if (choice == 1) {
                        if (TaskStatus.DONE.equals(task.getStatus())) {
                            System.out.println("Please enter the amount for the actual cost:");
                            amount = InputHandler.getBigDecimalInput();
                        }
                        else
                        {
                            System.out.println("Mark the task DONE before recording its actual cost.");
                            proceed = false;
                        }
                    }

                    if (proceed && taskService.recordClearActualCost(task, choice, amount)) {
                        System.out.println("The cost has been successfully " + (choice == 1 ? "recorded" : "cleared") + "!");
                    }
                }
            }
        }
    }

    public void updateTaskStatus() {
        boolean answer = true;
        Project project = projectService.listProjectsAndSelect(List.of(ProjectStatus.PLANNING, ProjectStatus.IN_PROGRESS, ProjectStatus.ON_HOLD));
        if (project != null) {
            Phase phase = phaseService.listPhasesAndSelect(project);
            if (phase != null) {
                Task task = taskService.listTasksAndSelect(phase);
                if (task != null) {
                    System.out.println("Please enter the task status (NOT_STARTED, IN_PROGRESS, DONE):");
                    TaskStatus status = TaskStatus.valueOf(InputHandler.getStringInput().toUpperCase());
                    if(TaskStatus.DONE.equals(task.getStatus()) && !TaskStatus.DONE.equals(status))  {
                        System.out.println("Moving a task out of DONE clears the recorded actual cost. Would you like to proceed? (Y/N):");
                        answer = InputHandler.getBooleanInput();
                    }
                    if(answer) {
                        taskService.updateStatus(task, status);
                        System.out.println("The task status has been updated!");
                    }
                }
            }
        }
    }

    public void removeDependency() {
        Project project = projectService.listProjectsAndSelect(List.of(ProjectStatus.PLANNING, ProjectStatus.IN_PROGRESS, ProjectStatus.ON_HOLD));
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
                    else
                    {
                        System.out.println("There are no dependencies available for this task.");
                    }
                }
            }
        }
    }

    public void addDependency() {
        Project project = projectService.listProjectsAndSelect(List.of(ProjectStatus.PLANNING, ProjectStatus.IN_PROGRESS, ProjectStatus.ON_HOLD));
        if (project != null) {
            Phase phase = phaseService.listPhasesAndSelect(project);
            if (phase != null) {
                Task task = taskService.listTasksAndSelect(phase);
                if (task != null) {
                    List<Task> tasks = budgetService.tasksOf(project).stream().filter(t -> !t.getId().equals(task.getId()) && !task.getDependsOn().contains(t.getId())).toList();
                    Task dependency = taskService.listTasksAndSelect(tasks);
                    if((dependency != null) && (taskService.addDependency(project, task, dependency))) {
                        System.out.println("Task dependency has been added!");
                    }
                }
            }
        }
    }

    public void removeTask() {
        Project project = projectService.listProjectsAndSelect(List.of(ProjectStatus.PLANNING, ProjectStatus.IN_PROGRESS, ProjectStatus.ON_HOLD));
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
        Project project = projectService.listProjectsAndSelect(List.of(ProjectStatus.PLANNING, ProjectStatus.IN_PROGRESS, ProjectStatus.ON_HOLD));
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
                Vendor vendor = vendorService.listNonRetiredVendorsAndSelect();

                taskService.addTask(phase, name, startDate, duration, notes, costModel, vendor);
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