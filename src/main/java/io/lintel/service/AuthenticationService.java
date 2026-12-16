package io.lintel.service;

import io.lintel.authentication.PasswordEncryptor;
import io.lintel.authentication.SessionContext;
import io.lintel.enums.Role;
import io.lintel.model.User;
import io.lintel.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthenticationService {

    private final UserRepository userRepository;

    public AuthenticationService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public boolean authenticate(String username, String passwordCandidate) {
        boolean authenticated = false;
        Optional<User> optionalUser = userRepository.findByUsername(username);
        if ((optionalUser.isPresent()) && PasswordEncryptor.authenticate(passwordCandidate, optionalUser.get().getPassword())) {
            User user = optionalUser.get();
            authenticated = true;
            SessionContext.login(user);
        }

        return authenticated;
    }

    public void initializeUser(String name, String username, String password, Role role) {
        User user = new User(name, username, PasswordEncryptor.encrypt(password), role);
        userRepository.save(user);
    }

}
