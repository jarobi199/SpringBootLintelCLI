package io.lintel.service;

import io.github.kusoroadeolu.clique.Clique;
import io.github.kusoroadeolu.clique.components.Table;
import io.github.kusoroadeolu.clique.configuration.TableType;
import io.lintel.alert.AlertManager;
import io.lintel.authentication.SessionContext;
import io.lintel.enums.ProjectStatus;
import io.lintel.enums.TaskStatus;
import io.lintel.model.Phase;
import io.lintel.model.Project;
import io.lintel.model.Task;
import io.lintel.repository.PhaseRepository;
import io.lintel.repository.ProjectRepository;
import io.lintel.repository.TaskRepository;
import io.lintel.util.InputHandler;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final PhaseRepository phaseRepository;
    private final TaskRepository taskRepository;
    private final BudgetService budgetService;

    public ProjectService(ProjectRepository projectRepository, PhaseRepository phaseRepository, TaskRepository taskRepository, BudgetService budgetService) {
        this.projectRepository = projectRepository;
        this.phaseRepository = phaseRepository;
        this.taskRepository = taskRepository;
        this.budgetService = budgetService;
    }

    public void createProject(String projectName, String projectDescription) {
        Project project = new Project(SessionContext.getUser().getId(), projectName, projectDescription, ProjectStatus.PLANNING);
        projectRepository.save(project);

    }

    public void listAllProjects(int choice, String filter) {
        List<Project> projects = projectRepository.findByUserId(SessionContext.getUser().getId()).stream()
                .sorted(Comparator.comparing(Project::getName)).toList();
        if (choice == 2) {
            projects = projects.stream().filter(p -> p.getStatus().equals(ProjectStatus.valueOf(filter.toUpperCase()))).toList();
        }

        if (projects.isEmpty()) {
            System.out.println("No projects found");
        }
        else {
            System.out.println("| LIST OF PROJECTS |");
            Table projectsTable = Clique.table(TableType.BOX_DRAW)
                    .headers(
                            "[*blue, bold]NAME[/]",
                            "[*blue, bold]STATUS[/]",
                            "[*blue, bold]NUMBER OF PHASES[/]",
                            "[*blue, bold]NUMBER OF TASKS[/]",
                            "[*blue, bold]BUDGET[/]",
                            "[*blue, bold]PROJECTED COST[/]",
                            "[*blue, bold]PROJECTED COST % OF BUDGET[/]"
                    );
            projects.forEach(p -> {
                int numberOfPhases = budgetService.phasesOf(p).size();
                int numberOfTasks = budgetService.tasksOf(p).size();
                BigDecimal projectBudget = budgetService.budget(p);
                BigDecimal projectedCost = budgetService.projected(budgetService.tasksOf(p));
                BigDecimal percentage = (projectBudget.compareTo(BigDecimal.ZERO) != 0) ?
                        projectedCost.divide(projectBudget,  2, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100)) : BigDecimal.ZERO;
                projectsTable.row(p.getName(), p.getStatus().name(), String.valueOf(numberOfPhases), String.valueOf(numberOfTasks), InputHandler.formatAsMoney(projectBudget.doubleValue()),
                        InputHandler.formatAsMoney(projectedCost.doubleValue()), percentage +"%" );
            });
            projectsTable.render();
        }
    }

    public Project listProjectsAndSelect(List<ProjectStatus> includeStatuses) {
        List<Project> projects;
        Project project = null;

        if(includeStatuses != null) {
            projects = projectRepository.findByUserIdAndStatusIn(SessionContext.getUser().getId(), includeStatuses).stream()
                    .sorted(Comparator.comparing(Project::getName)).toList();
        }
        else
        {
            projects = projectRepository.findByUserId(SessionContext.getUser().getId()).stream()
                    .sorted(Comparator.comparing(Project::getName)).toList();
        }

        if (!projects.isEmpty()) {
            project = InputHandler.selectFromList(projects,  "Please select a project:");
        }
        else
        {
            System.out.println("No projects found.");
        }

        return project;
    }

    public void editProject(Project project, String projectName, String projectDescription) {
        project.setName(projectName);
        project.setDescription(projectDescription);
        projectRepository.save(project);
    }

    public void viewProjectDetail(Project project) {
        System.out.println("| PROJECT DETAILS |");
        Table projectTable = Clique.table(TableType.BOX_DRAW)
                .headers(
                        "[*blue, bold]NAME[/]",
                        "[*blue, bold]DESCRIPTION[/]",
                        "[*blue, bold]STATUS[/]",
                        "[*blue, bold]BUDGET[/]",
                        "[*blue, bold]ESTIMATED COST[/]",
                        "[*blue, bold]ACTUAL COST[/]",
                        "[*blue, bold]PROJECTED COST[/]",
                        "[*blue, bold]START DATE[/]",
                        "[*blue, bold]END DATE[/]",
                        "[*blue, bold]REMAINING BUDGET[/]"
                );

        List<Task> projectTasks = budgetService.tasksOf(project);
        BigDecimal projectBudget = budgetService.budget(project);
        BigDecimal estimatedCost = budgetService.estimated(projectTasks);
        BigDecimal projectedCost = budgetService.projected(projectTasks);
        BigDecimal actualCost = budgetService.actual(projectTasks);
        LocalDate startDate = budgetService.startDate(projectTasks);
        LocalDate endDate = budgetService.endDate(projectTasks);
        BigDecimal remainingBudget = projectBudget.subtract(projectedCost);

        projectTable.row(project.getName(), project.getDescription(), project.getStatus().name(), InputHandler.formatAsMoney(projectBudget.doubleValue()),
                    InputHandler.formatAsMoney(estimatedCost.doubleValue()), InputHandler.formatAsMoney(actualCost.doubleValue()), InputHandler.formatAsMoney(projectedCost.doubleValue()),
                InputHandler.displayDateAsString(startDate), InputHandler.displayDateAsString(endDate), InputHandler.formatAsMoney(remainingBudget.doubleValue()));
        projectTable.render();
        System.out.println();

        List<Phase> phases = budgetService.phasesOf(project);
        if (!phases.isEmpty()) {
            System.out.println("| PHASE SUMMARY |");
            Table phaseTable = Clique.table(TableType.BOX_DRAW)
                    .headers(
                            "[*blue, bold]NAME[/]",
                            "[*blue, bold]BUDGET[/]",
                            "[*blue, bold]PROJECTED COST[/]"
                    );

            phases.forEach(phase -> {
                BigDecimal phaseProjectedCost = budgetService.projected(budgetService.tasksOf(phase));
                String alertMessage = (phaseProjectedCost.compareTo(phase.getBudget()) > 0) ? AlertManager.ANSI_RED + " (OVER BUDGET)" + AlertManager.ANSI_RESET : "";
                phaseTable.row(phase.getName(), InputHandler.formatAsMoney(phase.getBudget().doubleValue()), InputHandler.formatAsMoney(phaseProjectedCost.doubleValue()) + alertMessage);
            });
            phaseTable.render();
        }
    }

    public void deleteProject(Project project) {
        List<Task> tasks = budgetService.tasksOf(project);
        taskRepository.deleteAll(tasks);
        List<Phase> phases = budgetService.phasesOf(project);
        phaseRepository.deleteAll(phases);
        projectRepository.delete(project);
    }

    public boolean changeStatus(Project project, ProjectStatus projectStatus) {
        boolean result = true;
        if ((ProjectStatus.COMPLETED.equals(projectStatus)) && !areTasksDone(project)) {
            System.out.println("The following tasks must be marked as DONE before changing the project status to COMPLETED:");
            List<Task> tasks = budgetService.tasksOf(project).stream().filter(t -> !TaskStatus.DONE.equals(t.getStatus())).toList();
            budgetService.displayPhasesTasks(tasks);
            result = false;
        }
        else if (ProjectStatus.COMPLETED.equals(project.getStatus())) {
            System.out.println("You cannot change the status of a project that is already marked as COMPLETED.");
            result = false;
        }
        else
        {
            project.setStatus(projectStatus);
            projectRepository.save(project);
        }

        return result;
    }

    public boolean areTasksDone(Project project) {
       return budgetService.tasksOf(project).stream().allMatch(t -> t.getStatus().equals(TaskStatus.DONE));
    }

    public List<Project> getAllActiveProjects() {
        return projectRepository.findByUserIdAndStatusIn(SessionContext.getUser().getId(),List.of(ProjectStatus.PLANNING, ProjectStatus.IN_PROGRESS));
    }
}
