package io.lintel.menu;

import io.lintel.interfaces.IMenu;
import io.lintel.service.TaskService;
import io.lintel.util.InputHandler;
import org.springframework.stereotype.Component;

@Component
public class TasksMenu implements IMenu {

    private final TaskService taskService;

    public TasksMenu(TaskService taskService) {
        this.taskService = taskService;
    }

    @Override
    public void show() {
        int choice;
        do {
            printOptions();
            choice = InputHandler.getIntegerInput();
            switch (choice) {
                case 2 -> addTask();

            }
        }
        while (choice != 0);
    }

    public void addTask() {

    }

    public void printOptions() {
        System.out.println();
        System.out.println("[1] View task detail");
        System.out.println("[2] Add task");
        System.out.println("[3] Edit task");
        System.out.println("[4] Remove task");
        System.out.println("[5] Update task status");
        System.out.println("[6] Record / clear actual cost");
        System.out.println("[7] Add dependency");
        System.out.println("[8] Remove dependency");
        System.out.println("[0] Back");
        System.out.println("Please make a selection:");
    }

}
