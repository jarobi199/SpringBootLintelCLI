package io.lintel.menu;

import io.lintel.enums.ProjectStatus;
import io.lintel.interfaces.IMenu;
import io.lintel.model.Phase;
import io.lintel.model.Project;
import io.lintel.service.PhaseService;
import io.lintel.service.ProjectService;
import io.lintel.util.InputHandler;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class PhasesMenu implements IMenu {

    private final PhaseService phaseService;
    private final ProjectService projectService;

    public PhasesMenu(PhaseService phaseService, ProjectService projectService) {
        this.phaseService = phaseService;
        this.projectService = projectService;
    }

    @Override
    public void show() {
        int choice;
        do {
            printOptions();
            choice = InputHandler.getIntegerInput();
            switch (choice) {
                case 1 -> viewPhasesDetail();
                case 2 -> addPhase();
                case 3 -> editPhase();
                case 4 -> removePhase();
            }
        }
        while (choice != 0);
    }

    public void removePhase() {
        Project project = projectService.listProjectsAndSelect(ProjectStatus.COMPLETED);
        if (project != null) {
            Phase phase = phaseService.listPhasesAndSelect(project);
            if (phase != null) {
                int taskCount = phaseService.countTasks(phase);
                System.out.println("Removing " + phase.getName() + " will also remove " + taskCount + " task(s).");
                System.out.println("Are you sure you want to delete this phase? (Y/N)");
                boolean answer = InputHandler.getBooleanInput();
                if (answer && phaseService.removePhase(project, phase)) {
                    System.out.println("The phase has been removed successfully!");
                }
            }
            else
            {
                System.out.println("There are no phases available!");
            }
        }
        else
        {
            System.out.println("There are no projects available!");
        }
    }

    public void viewPhasesDetail() {
        Project project = projectService.listProjectsAndSelect(null);
        if (project != null) {
            Phase phase = phaseService.listPhasesAndSelect(project);
            if (phase != null) {
                phaseService.viewPhaseDetail(project, phase);
            }
            else
            {
                System.out.println("There are no phases available!");
            }
        }
        else
        {
            System.out.println("There are no projects available!");
        }
    }

    public void editPhase() {
        Project project = projectService.listProjectsAndSelect(ProjectStatus.COMPLETED);
        if (project != null) {
            Phase phase = phaseService.listPhasesAndSelect(project);
            if (phase != null) {
                System.out.println("Enter the new phase name:");
                String phaseName = InputHandler.getStringInput();
                System.out.println("Enter the new phase budget:");
                BigDecimal budget = InputHandler.getBigDecimalInput();
                System.out.println("Enter the new notes:");
                String notes = InputHandler.getStringInput();

                phaseService.editPhase(phase, phaseName, budget, notes);
                System.out.println("The phase has been edited successfully!");
            }
            else
            {
                System.out.println("There are no phases available!");
            }
        }
        else
        {
            System.out.println("There are no projects available!");
        }
    }

    public void addPhase() {
        Project project = projectService.listProjectsAndSelect(ProjectStatus.COMPLETED);
        if (project != null) {
            System.out.println("Enter the phase name:");
            String phaseName = InputHandler.getStringInput();
            System.out.println("Enter the phase budget:");
            BigDecimal budget = InputHandler.getBigDecimalInput();
            System.out.println("Enter the notes:");
            String notes = InputHandler.getStringInput();

            phaseService.addPhase(project, phaseName, budget, notes);
            System.out.println("The phase has been added successfully!");
        }
        else
        {
            System.out.println("There are no projects available!");
        }
    }

    public void printOptions() {
        System.out.println();
        System.out.println("[1] View phase detail");
        System.out.println("[2] Add phase");
        System.out.println("[3] Edit phase");
        System.out.println("[4] Remove phase");
        System.out.println("[0] Back");
        System.out.println("Please make a selection:");
    }

}
