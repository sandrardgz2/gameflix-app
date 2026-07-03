package com.gameflix;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Data-access layer.
 */
public interface UserRepository extends JpaRepository<User, Long> {

    // Optional<User> forces handling the "user not found" case instead of risking a null.
    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);
}
