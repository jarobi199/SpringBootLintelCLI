package io.lintel.menu;

import io.lintel.enums.ProjectStatus;
import io.lintel.interfaces.IMenu;
import io.lintel.model.Project;
import io.lintel.service.*;
import io.lintel.util.InputHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ReportsMenu implements IMenu {

    private final ProjectService projectService;
    private final ReportsService  reportsService;

    public ReportsMenu(ProjectService projectService, ReportsService reportsService) {
        this.projectService = projectService;
        this.reportsService = reportsService;
    }

    @Override
    public void show() {
        int choice;
        do {
            printOptions();
            choice = InputHandler.getIntegerInput();
            switch (choice) {
                case 1 -> budgetTree();
                case 2 -> spendByVendor();
                case 3 -> mostExpensiveTasks();
                case 4 -> projectSchedule();
            }
        }
        while (choice != 0);
    }

    public void projectSchedule() {
        Project project = projectService.listProjectsAndSelect(List.of(ProjectStatus.PLANNING, ProjectStatus.IN_PROGRESS, ProjectStatus.ON_HOLD, ProjectStatus.COMPLETED));
        if (project != null) {
            reportsService.projectSchedule(project);
        }
    }

    public void budgetTree() {
        Project project = projectService.listProjectsAndSelect(List.of(ProjectStatus.PLANNING, ProjectStatus.IN_PROGRESS, ProjectStatus.ON_HOLD, ProjectStatus.COMPLETED));
        if (project != null) {
            reportsService.budgetTree(project);
        }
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