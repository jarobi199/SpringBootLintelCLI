package io.lintel.menu;

import io.lintel.enums.AlertType;
import io.lintel.enums.ProjectStatus;
import io.lintel.interfaces.IMenu;
import io.lintel.model.Project;
import io.lintel.service.AlertService;
import io.lintel.service.ProjectService;
import io.lintel.util.InputHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AlertsMenu implements IMenu {

    private final AlertService alertService;
    private final ProjectService projectService;

    public AlertsMenu(AlertService alertService, ProjectService projectService) {
        this.alertService = alertService;
        this.projectService = projectService;
    }

    @Override
    public void show() {
        int choice;
        do {
            printOptions();
            choice = InputHandler.getIntegerInput();
            switch (choice) {
                case 1 -> viewAllAlerts();
                case 2 -> filterByAlertType(AlertType.PHASE_OVER_BUDGET);
                case 3 -> filterByAlertType(AlertType.DEPENDENCY_ORDER);
                case 4 -> filterByAlertType(AlertType.OVERDUE_TASK);
                case 5 -> checkSingleProject();
            }
        }
        while (choice != 0);
    }

    public void checkSingleProject() {
        Project project = projectService.listProjectsAndSelect(List.of(ProjectStatus.IN_PROGRESS, ProjectStatus.PLANNING));
        if (project != null) {
            alertService.displayAlerts(List.of(project), null);
        }
    }

    public void filterByAlertType(AlertType alertType) {
        alertService.displayAlerts(alertType);
    }

    public void viewAllAlerts() {
        alertService.displayAlerts(null);
    }

    public void printOptions() {
        System.out.println();
        System.out.println("[1] View all alerts");
        System.out.println("[2] Phase over budget");
        System.out.println("[3] Dependency order");
        System.out.println("[4] Overdue tasks");
        System.out.println("[5] Check single project");
        System.out.println("[0] Back");
        System.out.println("Please make a selection:");
    }

}
