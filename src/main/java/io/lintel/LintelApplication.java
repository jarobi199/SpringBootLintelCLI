package io.lintel;

import io.lintel.menu.MainMenu;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class LintelApplication implements CommandLineRunner {

    private final MainMenu mainMenu;

    public LintelApplication(MainMenu mainMenu) {
        this.mainMenu = mainMenu;
    }

    static void main(String[] args) {
        SpringApplication.run(LintelApplication.class, args);
    }

    @Override
    public void run(String @NonNull ... args) {
        mainMenu.show();
    }

}