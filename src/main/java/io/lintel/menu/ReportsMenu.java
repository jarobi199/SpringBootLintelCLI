package io.lintel.menu;

import io.lintel.interfaces.IMenu;
import io.lintel.service.*;
import io.lintel.util.InputHandler;
import org.springframework.stereotype.Component;

@Component
public class ReportsMenu implements IMenu {

    private final ReportsService  reportsService;

    public ReportsMenu(ReportsService projectService) {
        this.reportsService = projectService;
    }

    @Override
    public void show() {
        int choice;
        do {
            printOptions();
            choice = InputHandler.getIntegerInput();
            switch (choice) {
                case 2 -> spendByVendor();
                case 3 -> mostExpensiveTasks();
            }
        }
        while (choice != 0);
    }

    public void mostExpensiveTasks() {
        reportsService.mostExpensiveTasks();
    }

    public void spendByVendor() {
        reportsService.spendByVendor();
    }

    public void printOptions() {
        System.out.println();
        System.out.println("[1] Budget tree");
        System.out.println("[2] Spend by vendor");
        System.out.println("[3] Most expensive tasks");
        System.out.println("[4] Project schedule");
        System.out.println("[0] Back");
        System.out.println("Please make a selection:");
    }

}