package com.gameflix;

import java.util.Optional;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Business logic
 *
 * @Service marks this as a Spring-managed component so it can be injected
 * into the controller automatically.
 */
@Service
public class UserService {

    private final UserRepository userRepository;

    // BCrypt hashing algorithm designed for passwords.
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // Spring "injects" the repository here.
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Registers a new user.
     * @return true if created, false if the username is already taken.
     */
    public boolean register(String username, String rawPassword) {
        // Usernames must be unique.
        if (userRepository.existsByUsername(username)) {
            return false;
        }
        // Hashed password.
        String hashed = passwordEncoder.encode(rawPassword);
        userRepository.save(new User(username, hashed));
        return true;
    }

    /**
     * Verifies login credentials.
     * @return true only if the user exists AND the password matches the stored hash.
     */
    public boolean login(String username, String rawPassword) {
        return authenticate(username, rawPassword).isPresent();
    }

    /**
     * Same check as login(), but returns the User so the caller can read the role
     * needed to build a JWT.
     * @return the matching user, or empty if the credentials are wrong.
     */
    public Optional<User> authenticate(String username, String rawPassword) {
        return userRepository.findByUsername(username)
                .filter(user -> passwordEncoder.matches(rawPassword, user.getPassword()));
    }
}
