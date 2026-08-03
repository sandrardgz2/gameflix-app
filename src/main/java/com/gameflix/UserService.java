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

    /** Minimum length enforced when a password is changed. */
    public static final int MIN_PASSWORD_LENGTH = 8;

    /**
     * Changes a user's password. Re-checks the current password first, so knowing
     * only a stolen session is not enough to take over the account.
     *
     * @return true if the password was changed, false if the current password was
     *         wrong or the new one is too short.
     */
    public boolean changePassword(String username, String currentPassword, String newPassword) {
        if (newPassword == null || newPassword.length() < MIN_PASSWORD_LENGTH) {
            return false;
        }
        return authenticate(username, currentPassword).map(user -> {
            user.setPassword(passwordEncoder.encode(newPassword));
            userRepository.save(user);
            return true;
        }).orElse(false);
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }
}
