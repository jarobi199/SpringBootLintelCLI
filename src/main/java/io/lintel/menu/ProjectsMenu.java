package io.lintel.menu;

import io.lintel.interfaces.IMenu;
import io.lintel.service.ProjectService;
import io.lintel.util.InputHandler;
import org.springframework.stereotype.Component;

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
                case 2 -> createProject();
            }
        }
        while (choice != 0);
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
        System.out.println("[5] Delete project");
        System.out.println("[0] Back");
        System.out.println("Please make a selection:");
    }

}
