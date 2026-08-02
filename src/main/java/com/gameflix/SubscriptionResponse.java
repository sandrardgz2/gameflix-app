package com.gameflix;

import java.time.LocalDate;

/**
 * What a subscription looks like in JSON.
 *
 * The Subscription entity is never serialized directly: it holds a User, and a
 * User holds the BCrypt password hash, which would then appear in the response.
 * This record exposes only the username.
 */
public record SubscriptionResponse(Long id,
                                   String username,
                                   String plan,
                                   double monthlyPrice,
                                   LocalDate startDate,
                                   LocalDate endDate,
                                   boolean active) {

    public static SubscriptionResponse from(Subscription subscription) {
        return new SubscriptionResponse(
                subscription.getId(),
                subscription.getUser().getUsername(),
                subscription.getPlan().getLabel(),
                subscription.getPlan().getMonthlyPrice(),
                subscription.getStartDate(),
                subscription.getEndDate(),
                subscription.isActive());
    }
}
