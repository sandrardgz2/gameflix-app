package com.gameflix;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Subscription endpoints for the signed-in customer.
 * The username comes from the validated token, never from the request body, so
 * one user cannot read or change another user's subscription.
 */
@RestController
@RequestMapping("/subscriptions")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    public SubscriptionController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    /** GET /subscriptions/me -> the caller's subscription, or 404 if they have none. */
    @GetMapping("/me")
    public ResponseEntity<?> mySubscription(@AuthenticationPrincipal String username) {
        return subscriptionService.findForUser(username)
                .<ResponseEntity<?>>map(s -> ResponseEntity.ok(SubscriptionResponse.from(s)))
                .orElseGet(() -> ResponseEntity.status(404)
                        .body(new MessageResponse("No subscription found")));
    }

    /** POST /subscriptions?plan=PREMIUM -> subscribe or change plan. */
    @PostMapping
    public ResponseEntity<?> subscribe(@AuthenticationPrincipal String username,
                                       @RequestParam Plan plan) {
        return subscriptionService.subscribe(username, plan)
                .<ResponseEntity<?>>map(s -> ResponseEntity.ok(SubscriptionResponse.from(s)))
                .orElseGet(() -> ResponseEntity.status(404)
                        .body(new MessageResponse("User not found")));
    }

    /** POST /subscriptions/cancel -> end the caller's subscription. */
    @PostMapping("/cancel")
    public ResponseEntity<MessageResponse> cancel(@AuthenticationPrincipal String username) {
        if (!subscriptionService.cancel(username)) {
            return ResponseEntity.status(404).body(new MessageResponse("No subscription found"));
        }
        return ResponseEntity.ok(new MessageResponse("Subscription cancelled"));
    }
}
