package com.gameflix;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Creates the initial admin account and sample games at startup.
 * /register always creates a USER, so the first admin has to be made here.
 * Both steps are skipped if the data already exists.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final UserService userService;
    private final UserRepository userRepository;
    private final GameRepository gameRepository;

    private final String adminUsername;
    private final String adminPassword;

    public DataSeeder(UserService userService,
                      UserRepository userRepository,
                      GameRepository gameRepository,
                      @Value("${admin.username}") String adminUsername,
                      @Value("${admin.password}") String adminPassword) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.gameRepository = gameRepository;
        this.adminUsername = adminUsername;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {
        seedAdmin();
        seedGames();
    }

    private void seedAdmin() {
        if (userRepository.existsByUsername(adminUsername)) {
            return;
        }
        // Register first so the password is hashed, then promote to ADMIN.
        userService.register(adminUsername, adminPassword);
        userRepository.findByUsername(adminUsername).ifPresent(admin -> {
            admin.setRole(Role.ADMIN);
            userRepository.save(admin);
        });
    }

    private void seedGames() {
        if (gameRepository.count() > 0) {
            return;
        }
        gameRepository.save(new Game("Stardew Valley", "Simulation",
                "Inherit a run-down farm and build it back into a thriving homestead."));
        gameRepository.save(new Game("Hollow Knight", "Metroidvania",
                "Explore a vast ruined kingdom of insects and heroes."));
        gameRepository.save(new Game("Celeste", "Platformer",
                "Help Madeline survive her journey to the top of Celeste Mountain."));
        gameRepository.save(new Game("Hades", "Roguelike",
                "Defy the god of the dead as you hack and slash out of the Underworld."));
    }
}
