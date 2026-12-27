package io.lintel.menu;

import io.lintel.enums.ProjectStatus;
import io.lintel.interfaces.IMenu;
import io.lintel.model.Project;
import io.lintel.service.ProjectService;
import io.lintel.util.InputHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ProjectsMenu implements IMenu {

    private final ProjectService projectService;

    public ProjectsMenu(ProjectService projectService) {
        this.projectService = projectService;
    }

    @Override
    public void show() {
        int choice;
        do {
            printOptions();
            choice = InputHandler.getIntegerInput();
            switch (choice) {
                case 1 -> listAllProjects();
                case 2 -> createProject();
                case 3 -> viewProjectDetail();
                case 4 -> editProject();
                case 5 -> changeProjectStatus();
                case 6 -> deleteProject();
            }
        }
        while (choice != 0);
    }

    public void changeProjectStatus() {
        Project project = projectService.listProjectsAndSelect(List.of(ProjectStatus.PLANNING, ProjectStatus.IN_PROGRESS, ProjectStatus.ON_HOLD));
        if (project != null) {
            System.out.println("Select the new project status (PLANNING, IN_PROGRESS, ON_HOLD, COMPLETED):");
            ProjectStatus projectStatus = ProjectStatus.valueOf(InputHandler.getStringInput().toUpperCase());
            boolean changed = projectService.changeStatus(project, projectStatus);
            if (changed) {
                System.out.println("The project status has been changed!");
            }
        }
    }


    public void deleteProject() {
        Project project = projectService.listProjectsAndSelect(null);
        if (project != null) {
            System.out.println("Are you sure you want to delete this project? (Y/N):");
            boolean answer = InputHandler.getBooleanInput();
            if (answer) {
                projectService.deleteProject(project);
                System.out.println("The project has been deleted successfully!");
            }
        }
    }

    public void viewProjectDetail() {
        Project project = projectService.listProjectsAndSelect(null);
        if (project != null) {
            projectService.viewProjectDetail(project);
        }
    }

    public void editProject() {
        Project project = projectService.listProjectsAndSelect(List.of(ProjectStatus.PLANNING, ProjectStatus.IN_PROGRESS, ProjectStatus.ON_HOLD));
        if (project != null) {
            System.out.println("Enter the new name of the project:");
            String projectName = InputHandler.getStringInput();
            System.out.println("Enter the new description for the project:");
            String projectDescription = InputHandler.getStringInput();

            projectService.editProject(project, projectName, projectDescription);
            System.out.println("Project has been edited successfully!");
        }
    }

    public void listAllProjects() {
        String value = null;

        System.out.println("Please select a filter:");
        System.out.println("[1] No filter");
        System.out.println("[2] Filter by status");
        int choice = InputHandler.getIntegerInput();
        if (choice == 2) {
            System.out.println("Please enter the type of status that you would like to filter by (PLANNING, IN_PROGRESS, ON_HOLD, COMPLETED):");
            value = InputHandler.getStringInput();
        }
        projectService.listAllProjects(choice, value);
    }

    public void createProject() {
        System.out.println("Enter the name of the project:");
        String projectName = InputHandler.getStringInput();
        System.out.println("Enter the description of the project:");
        String projectDescription = InputHandler.getStringInput();

        projectService.createProject(projectName, projectDescription);
        System.out.println("Project created successfully!");
    }

    public void printOptions() {
        System.out.println();
        System.out.println("[1] List all projects");
        System.out.println("[2] Create project");
        System.out.println("[3] View project detail");
        System.out.println("[4] Edit project");
        System.out.println("[5] Change project status");
        System.out.println("[6] Delete project");
        System.out.println("[0] Back");
        System.out.println("Please make a selection:");
    }

}
