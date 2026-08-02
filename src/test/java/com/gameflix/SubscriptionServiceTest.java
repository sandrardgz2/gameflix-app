package com.gameflix;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SubscriptionServiceTest {

    @Mock
    private SubscriptionRepository subscriptionRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private SubscriptionService subscriptionService;

    @Test
    void subscribe_ShouldCreateSubscription_WhenUserHasNone() {
        User user = new User("alice", "hashed");
        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(user));
        when(subscriptionRepository.findByUser_Username("alice")).thenReturn(Optional.empty());
        when(subscriptionRepository.save(any(Subscription.class)))
                .thenAnswer(call -> call.getArgument(0));

        Optional<Subscription> result = subscriptionService.subscribe("alice", Plan.PREMIUM);

        Assertions.assertTrue(result.isPresent());
        Assertions.assertEquals(Plan.PREMIUM, result.get().getPlan());
        Assertions.assertTrue(result.get().isActive());
    }

    @Test
    void subscribe_ShouldReuseExistingRow_WhenUserAlreadySubscribed() {
        User user = new User("alice", "hashed");
        Subscription existing = new Subscription(user, Plan.BASIC,
                LocalDate.now().minusMonths(2), LocalDate.now().minusMonths(1));

        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(user));
        when(subscriptionRepository.findByUser_Username("alice")).thenReturn(Optional.of(existing));
        when(subscriptionRepository.save(any(Subscription.class)))
                .thenAnswer(call -> call.getArgument(0));

        Optional<Subscription> result = subscriptionService.subscribe("alice", Plan.ULTIMATE);

        // Same object, upgraded and renewed rather than a second subscription row.
        Assertions.assertSame(existing, result.get());
        Assertions.assertEquals(Plan.ULTIMATE, result.get().getPlan());
        Assertions.assertTrue(result.get().isActive());
    }

    @Test
    void subscribe_ShouldReturnEmpty_WhenUserDoesNotExist() {
        when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());

        Assertions.assertTrue(subscriptionService.subscribe("ghost", Plan.BASIC).isEmpty());
        verify(subscriptionRepository, never()).save(any(Subscription.class));
    }

    @Test
    void cancel_ShouldExpireSubscription_ButKeepTheRecord() {
        User user = new User("alice", "hashed");
        Subscription existing = new Subscription(user, Plan.BASIC,
                LocalDate.now(), LocalDate.now().plusMonths(1));
        when(subscriptionRepository.findByUser_Username("alice")).thenReturn(Optional.of(existing));

        Assertions.assertTrue(subscriptionService.cancel("alice"));
        Assertions.assertFalse(existing.isActive());
        verify(subscriptionRepository).save(existing);
        verify(subscriptionRepository, never()).deleteById(any());
    }

    @Test
    void cancel_ShouldReturnFalse_WhenNoSubscriptionExists() {
        when(subscriptionRepository.findByUser_Username("alice")).thenReturn(Optional.empty());

        Assertions.assertFalse(subscriptionService.cancel("alice"));
    }

    @Test
    void changePlan_ShouldReturnEmpty_WhenSubscriptionDoesNotExist() {
        when(subscriptionRepository.findById(99L)).thenReturn(Optional.empty());

        Assertions.assertTrue(subscriptionService.changePlan(99L, Plan.BASIC).isEmpty());
        verify(subscriptionRepository, never()).save(any(Subscription.class));
    }

    @Test
    void isActive_ShouldBeFalse_ForPastEndDate() {
        Subscription expired = new Subscription(new User("bob", "hashed"), Plan.BASIC,
                LocalDate.now().minusMonths(2), LocalDate.now().minusDays(1));

        Assertions.assertFalse(expired.isActive());
    }
}
