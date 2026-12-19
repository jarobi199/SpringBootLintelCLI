package io.lintel.service;

import io.lintel.authentication.PasswordEncryptor;
import io.lintel.authentication.SessionContext;
import io.lintel.enums.Role;
import io.lintel.model.*;
import io.lintel.repository.*;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final ProjectRepository projectRepository;
    private final PhaseRepository phaseRepository;
    private final TaskRepository taskRepository;
    private final VendorRepository vendorRepository;
    private final BudgetService budgetService;
    private final UserRepository userRepository;

    public UserService(ProjectRepository projectRepository, PhaseRepository phaseRepository, TaskRepository taskRepository,
                       VendorRepository vendorRepository, BudgetService budgetService, UserRepository userRepository) {
        this.projectRepository = projectRepository;
        this.phaseRepository = phaseRepository;
        this.taskRepository = taskRepository;
        this.vendorRepository = vendorRepository;
        this.budgetService = budgetService;
        this.userRepository = userRepository;
    }

    public Optional<User> findUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public void changePassword(String currentPassword, String newPassword) {
        User user = SessionContext.getUser();

        if (!PasswordEncryptor.authenticate(currentPassword, user.getPassword())) {
            System.out.println("Your current password is incorrect. Your password was not changed.");
        }
        else if (newPassword.equals(currentPassword)) {
            System.out.println("The new password must be different from your current password.");
        }
        else
        {
            user.setPassword(PasswordEncryptor.encrypt(newPassword));
            userRepository.save(user);
            System.out.println("Your password has been changed!");
        }
    }

    public boolean addUser(String fullName, String username, String password, Role role) {
        boolean result = false;
        if(userRepository.findByUsername(username).isEmpty()) {
            User user = new User(fullName, username, PasswordEncryptor.encrypt(password), role);
            userRepository.save(user);
            result = true;
        }

        return result;
    }

    public void deleteUser(String username) {
        Optional<User> toDelete = userRepository.findByUsername(username);
        if(toDelete.isPresent()) {
            User user = toDelete.get();

            List<Project> projects = projectRepository.findByUserId(user.getId());
            List<Phase> phases = new ArrayList<>();
            projects.forEach(project -> phases.addAll(budgetService.phasesOf(project)));
            List<Task> tasks = new ArrayList<>();
            phases.forEach(phase -> tasks.addAll(budgetService.tasksOf(phase)));
            List<Vendor> vendors = vendorRepository.findByUserId(user.getId());

            taskRepository.deleteAll(tasks);
            phaseRepository.deleteAll(phases);
            projectRepository.deleteAll(projects);
            vendorRepository.deleteAll(vendors);
            userRepository.delete(user);
            System.out.println("User " + username + " has been deleted!");
        }
        else
        {
            System.out.println("User not found!");
        }
    }

}
