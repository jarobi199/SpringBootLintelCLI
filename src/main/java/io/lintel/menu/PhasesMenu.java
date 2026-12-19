package io.lintel.menu;

import io.lintel.interfaces.IMenu;
import io.lintel.service.PhaseService;
import io.lintel.util.InputHandler;
import org.springframework.stereotype.Component;

@Component
public class PhasesMenu implements IMenu {

    private final PhaseService phaseService;

    public PhasesMenu(PhaseService phaseService) {
        this.phaseService = phaseService;
    }

    @Override
    public void show() {
        int choice;
        do {
            printOptions();
            choice = InputHandler.getIntegerInput();
            switch (choice) {

            }
        }
        while (choice != 0);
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
