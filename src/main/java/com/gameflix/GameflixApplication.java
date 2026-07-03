package com.gameflix;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * The entry point of the app.
 *
 * @SpringBootApplication turns on Spring Boot's "auto-configuration".
 */
@SpringBootApplication
public class GameflixApplication {

    public static void main(String[] args) {
        // Tells Hibernate to run on newer JVMs instead of refusing to start.
        System.setProperty("net.bytebuddy.experimental", "true");

        SpringApplication.run(GameflixApplication.class, args);
    }
}
