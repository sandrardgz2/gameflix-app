package com.gameflix;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

/**
 * Business logic for subscriptions.
 * A user has at most one subscription; subscribing again changes the existing
 * one rather than creating a second row.
 */
@Service
public class SubscriptionService {

    /** How long a subscription lasts before it needs renewing. */
    private static final int TERM_MONTHS = 1;

    private final SubscriptionRepository subscriptionRepository;
    private final UserRepository userRepository;

    public SubscriptionService(SubscriptionRepository subscriptionRepository,
                               UserRepository userRepository) {
        this.subscriptionRepository = subscriptionRepository;
        this.userRepository = userRepository;
    }

    public Optional<Subscription> findForUser(String username) {
        return subscriptionRepository.findByUser_Username(username);
    }

    public List<Subscription> findAll() {
        return subscriptionRepository.findAll();
    }

    /**
     * Starts a new subscription, or moves an existing one onto the given plan and
     * restarts its term.
     *
     * @return the saved subscription, or empty if the username does not exist.
     */
    public Optional<Subscription> subscribe(String username, Plan plan) {
        return userRepository.findByUsername(username).map(user -> {
            LocalDate today = LocalDate.now();
            Subscription subscription = subscriptionRepository
                    .findByUser_Username(username)
                    .orElseGet(() -> new Subscription(user, plan, today,
                            today.plusMonths(TERM_MONTHS)));

            subscription.setPlan(plan);
            subscription.setStartDate(today);
            subscription.setEndDate(today.plusMonths(TERM_MONTHS));
            return subscriptionRepository.save(subscription);
        });
    }

    /**
     * Cancels by ending the subscription yesterday, so it reads as expired but the
     * record is kept for history rather than deleted.
     *
     * @return true if a subscription was cancelled.
     */
    public boolean cancel(String username) {
        return subscriptionRepository.findByUser_Username(username).map(subscription -> {
            subscription.setEndDate(LocalDate.now().minusDays(1));
            subscriptionRepository.save(subscription);
            return true;
        }).orElse(false);
    }

    /** Admin action: remove a subscription record entirely. */
    public boolean deleteById(Long id) {
        if (!subscriptionRepository.existsById(id)) {
            return false;
        }
        subscriptionRepository.deleteById(id);
        return true;
    }

    /** Admin action: move a specific subscription onto a different plan. */
    public Optional<Subscription> changePlan(Long id, Plan plan) {
        return subscriptionRepository.findById(id).map(subscription -> {
            subscription.setPlan(plan);
            return subscriptionRepository.save(subscription);
        });
    }
}
