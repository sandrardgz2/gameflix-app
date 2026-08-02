package com.gameflix;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Subscription management for administrators.
 * Protected by the existing /admin/** rule in SecurityConfig.
 */
@RestController
@RequestMapping("/admin/subscriptions")
public class AdminSubscriptionController {

    private final SubscriptionService subscriptionService;

    public AdminSubscriptionController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @GetMapping
    public List<SubscriptionResponse> listAll() {
        return subscriptionService.findAll().stream()
                .map(SubscriptionResponse::from)
                .toList();
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> changePlan(@PathVariable Long id, @RequestParam Plan plan) {
        return subscriptionService.changePlan(id, plan)
                .<ResponseEntity<?>>map(s -> ResponseEntity.ok(SubscriptionResponse.from(s)))
                .orElseGet(() -> ResponseEntity.status(404)
                        .body(new MessageResponse("Subscription not found")));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> delete(@PathVariable Long id) {
        if (!subscriptionService.deleteById(id)) {
            return ResponseEntity.status(404).body(new MessageResponse("Subscription not found"));
        }
        return ResponseEntity.ok(new MessageResponse("Subscription deleted"));
    }
}
