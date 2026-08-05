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

        RegistrationResult result =
                userService.register(
                        "newUser",
                        "password123"
                );

        Assertions.assertEquals(RegistrationResult.SUCCESS, result);

        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_ShouldReportTaken_WhenUsernameAlreadyExists() {

        when(userRepository.existsByUsername("duplicateUser"))
                .thenReturn(true);

        RegistrationResult result =
                userService.register(
                        "duplicateUser",
                        "password123"
                );

        Assertions.assertEquals(RegistrationResult.USERNAME_TAKEN, result);

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void register_ShouldRejectNullValues() {

        Assertions.assertEquals(RegistrationResult.INVALID_INPUT,
                userService.register(null, "password123"));
        Assertions.assertEquals(RegistrationResult.INVALID_INPUT,
                userService.register("newUser", null));

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void register_ShouldRejectBlankValues() {

        Assertions.assertEquals(RegistrationResult.INVALID_INPUT,
                userService.register("", ""));
        Assertions.assertEquals(RegistrationResult.INVALID_INPUT,
                userService.register("   ", "password123"));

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
    void changePassword_ShouldSucceed_WithCorrectCurrentPassword() {

        String hashedPassword =
                new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder()
                        .encode("oldPassword1");

        User user = new User("validUser", hashedPassword);

        when(userRepository.findByUsername("validUser"))
                .thenReturn(Optional.of(user));

        boolean result =
                userService.changePassword(
                        "validUser",
                        "oldPassword1",
                        "brandNewPassword1"
                );

        Assertions.assertTrue(result);
        // The stored value must be a new hash, never the raw text.
        Assertions.assertNotEquals("brandNewPassword1", user.getPassword());
        verify(userRepository).save(user);
    }

    @Test
    void changePassword_ShouldFail_WithWrongCurrentPassword() {

        String hashedPassword =
                new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder()
                        .encode("oldPassword1");

        User user = new User("validUser", hashedPassword);

        when(userRepository.findByUsername("validUser"))
                .thenReturn(Optional.of(user));

        boolean result =
                userService.changePassword(
                        "validUser",
                        "wrongCurrent",
                        "brandNewPassword1"
                );

        Assertions.assertFalse(result);
        Assertions.assertEquals(hashedPassword, user.getPassword());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void changePassword_ShouldFail_WhenNewPasswordTooShort() {

        boolean result =
                userService.changePassword(
                        "validUser",
                        "oldPassword1",
                        "short"
                );

        Assertions.assertFalse(result);
        // Rejected before any lookup, so the repository is never touched.
        verify(userRepository, never()).save(any(User.class));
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