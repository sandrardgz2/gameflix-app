package com.gameflix;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void register_ShouldCreateUser() {

        when(userRepository.existsByUsername("newUser"))
                .thenReturn(false);

        boolean result =
                userService.register(
                        "newUser",
                        "password123"
                );

        Assertions.assertTrue(result);

        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_ShouldReturnFalse_WhenUsernameAlreadyExists() {

        when(userRepository.existsByUsername("duplicateUser"))
                .thenReturn(true);

        boolean result =
                userService.register(
                        "duplicateUser",
                        "password123"
                );

        Assertions.assertFalse(result);

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void login_ShouldReturnTrue_WithValidCredentials() {

        String hashedPassword =
                new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder()
                        .encode("password123");

        User user =
                new User(
                        "validUser",
                        hashedPassword
                );

        when(userRepository.findByUsername("validUser"))
                .thenReturn(Optional.of(user));

        boolean result =
                userService.login(
                        "validUser",
                        "password123"
                );

        Assertions.assertTrue(result);
    }

    @Test
    void login_ShouldReturnFalse_WithIncorrectPassword() {

        String hashedPassword =
                new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder()
                        .encode("correctPassword");

        User user =
                new User(
                        "validUser",
                        hashedPassword
                );

        when(userRepository.findByUsername("validUser"))
                .thenReturn(Optional.of(user));

        boolean result =
                userService.login(
                        "validUser",
                        "wrongPassword"
                );

        Assertions.assertFalse(result);
    }

    @Test
    void login_ShouldReturnFalse_WhenUserNotFound() {

        when(userRepository.findByUsername("ghostUser"))
                .thenReturn(Optional.empty());

        boolean result =
                userService.login(
                        "ghostUser",
                        "anyPassword"
                );

        Assertions.assertFalse(result);
    }

    @Test
    void register_ShouldDefaultToUserRole() {

        when(userRepository.existsByUsername("newUser"))
                .thenReturn(false);

        userService.register("newUser", "password123");

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());

        Assertions.assertEquals(Role.USER, captor.getValue().getRole());
    }
}