package com.communityconnect.backend.service;

import com.communityconnect.backend.entity.User;
import com.communityconnect.backend.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Mock
    private User user;

    @Test
    void loginSucceedsWithCorrectCredentials() {
        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));
        when(user.isActive()).thenReturn(true);
        when(user.getPassword()).thenReturn("hashedPassword");
        when(passwordEncoder.matches("password123", "hashedPassword"))
                .thenReturn(true);

        User result = userService.login(" TEST@example.com ", "password123");

        assertEquals(user, result);
        verify(userRepository).findByEmail("test@example.com");
    }

    @Test
    void loginRejectsIncorrectPassword() {
        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));
        when(user.isActive()).thenReturn(true);
        when(user.getPassword()).thenReturn("hashedPassword");
        when(passwordEncoder.matches("wrongPassword", "hashedPassword"))
                .thenReturn(false);

        assertThrows(ResponseStatusException.class,
                () -> userService.login("test@example.com", "wrongPassword"));
    }

    @Test
    void loginRejectsInactiveUser() {
        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));
        when(user.isActive()).thenReturn(false);

        assertThrows(ResponseStatusException.class,
                () -> userService.login("test@example.com", "password123"));

        verify(passwordEncoder, never()).matches(anyString(), anyString());
    }

    @Test
    void saveUserNormalizesEmailAndHashesPassword() {
        when(user.getEmail()).thenReturn(" TEST@EXAMPLE.COM ");
        when(user.getPassword()).thenReturn("password123");
        when(passwordEncoder.encode("password123"))
                .thenReturn("hashedPassword");
        when(userRepository.save(user)).thenReturn(user);

        User result = userService.saveUser(user);

        verify(user).setEmail("test@example.com");
        verify(user).setPassword("hashedPassword");
        verify(userRepository).save(user);

        assertEquals(user, result);
    }
}
