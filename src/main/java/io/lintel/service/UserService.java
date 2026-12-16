package io.lintel.service;

import io.lintel.authentication.PasswordEncryptor;
import io.lintel.authentication.SessionContext;
import io.lintel.enums.Role;
import io.lintel.model.User;
import io.lintel.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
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
            userRepository.delete(user);
            System.out.println("User " + username + " has been deleted!");
        }
        else
        {
            System.out.println("User not found!");
        }

    }

}
