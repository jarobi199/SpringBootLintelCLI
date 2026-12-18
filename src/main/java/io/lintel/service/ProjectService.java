package io.lintel.service;

import io.github.kusoroadeolu.clique.Clique;
import io.github.kusoroadeolu.clique.components.Table;
import io.github.kusoroadeolu.clique.configuration.TableType;
import io.lintel.authentication.SessionContext;
import io.lintel.enums.ProjectStatus;
import io.lintel.model.Project;
import io.lintel.repository.ProjectRepository;
import io.lintel.util.InputHandler;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final BudgetService budgetService;

    public ProjectService(ProjectRepository projectRepository, BudgetService budgetService) {
        this.projectRepository = projectRepository;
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
                BigDecimal percentage = (projectedCost.compareTo(BigDecimal.ZERO) != 0) ?
                        projectedCost.divide(projectBudget,  2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
                projectsTable.row(p.getName(), p.getStatus().name(), String.valueOf(numberOfPhases), String.valueOf(numberOfTasks), InputHandler.formatAsMoney(projectBudget.doubleValue()),
                        InputHandler.formatAsMoney(projectedCost.doubleValue()), "%" + percentage);
            });
            projectsTable.render();
        }
    }

    public Project listProjectsAndSelect() {
        List<Project> projects = projectRepository.findByUserId(SessionContext.getUser().getId());
        return InputHandler.selectFromList(projects,  "Please select a project");
    }

    public void editProject(Project project, String projectName, String projectDescription) {
        project.setName(projectName);
        project.setDescription(projectDescription);
        projectRepository.save(project);
    }
}
