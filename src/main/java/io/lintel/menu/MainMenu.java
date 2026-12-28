package io.lintel.menu;

import io.lintel.interfaces.IMenu;
import io.lintel.util.InputHandler;
import org.springframework.stereotype.Component;

@Component
public class MainMenu implements IMenu {

    private final AuthenticateMenu authenticateMenu;
    private final ProjectsMenu projectsMenu;
    private final PhasesMenu phasesMenu;
    private final SettingsMenu settingsMenu;
    private final TasksMenu tasksMenu;
    private final VendorsMenu vendorsMenu;
    private final AlertsMenu alertsMenu;
    private final ReportsMenu reportsMenu;
    private final GoodbyeMenu goodbyeMenu;

    public MainMenu(AuthenticateMenu authenticateMenu,
                    ProjectsMenu projectsMenu, PhasesMenu phasesMenu,
                    SettingsMenu settingsMenu, TasksMenu tasksMenu, VendorsMenu vendorsMenu, AlertsMenu alertsMenu, ReportsMenu reportsMenu,
                    GoodbyeMenu goodbyeMenu) {
        this.authenticateMenu = authenticateMenu;
        this.projectsMenu = projectsMenu;
        this.phasesMenu = phasesMenu;
        this.settingsMenu = settingsMenu;
        this.tasksMenu = tasksMenu;
        this.vendorsMenu = vendorsMenu;
        this.alertsMenu = alertsMenu;
        this.reportsMenu = reportsMenu;
        this.goodbyeMenu = goodbyeMenu;
    }

    public void show() {
        int choice;
        IMenu menu;

        System.out.println();
        displayTitle();
        authenticateMenu.automaticLogin();
        System.out.println();

        do {
            printOptions();
            choice = InputHandler.getIntegerInput();
            menu = switch (choice) {
                case 1 -> projectsMenu;
                case 2 -> phasesMenu;
                case 3 -> tasksMenu;
                case 4 -> vendorsMenu;
                case 5 -> reportsMenu;
                case 6 -> alertsMenu;
                case 7 -> settingsMenu;
                case 0 -> goodbyeMenu;
               default -> throw new IllegalStateException("Unexpected value: " + choice);
            };
            menu.show();
        }
        while (choice != 0);

        InputHandler.closeInput();
    }

    public void printOptions() {
        System.out.println("[1] Projects");
        System.out.println("[2] Phases");
        System.out.println("[3] Tasks");
        System.out.println("[4] Vendors");
        System.out.println("[5] Reports");
        System.out.println("[6] Alerts");
        System.out.println("[7] Settings");
        System.out.println("[0] Exit");
        System.out.println("Please make a selection:");
    }

    public void displayTitle() {
        System.out.println("=================================================================");
        System.out.println("    Welcome to the Lintel Renovation Budget Application!");
        System.out.println("=================================================================");
    }

}

