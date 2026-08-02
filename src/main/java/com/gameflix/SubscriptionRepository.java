package com.gameflix;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Data-access layer for subscriptions.
 */
public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    // The underscore tells Spring Data to follow the "user" relationship and
    // match on its username field.
    Optional<Subscription> findByUser_Username(String username);
}
