package com.carplatform.carexportplatform.service;

import com.carplatform.carexportplatform.dto.auth.LoginRequest;

import com.carplatform.carexportplatform.dto.auth.RegisterRequest;
import com.carplatform.carexportplatform.exception.EmailAlreadyExistsException;
import com.carplatform.carexportplatform.exception.InvalidCredentialsException;
import com.carplatform.carexportplatform.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.carplatform.carexportplatform.entity.User;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;


import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;


    @Test
    void register_shouldSaveUser_whenEmailIsNew() {

        RegisterRequest request = mock(RegisterRequest.class);

        when(request.getEmail()).thenReturn("test@example.com");
        when(request.getPassword()).thenReturn("MyPassword123");
        when(request.getFirstName()).thenReturn("John");
        when(request.getLastName()).thenReturn("Smith");

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.empty());

        when(passwordEncoder.encode("MyPassword123"))
                .thenReturn("hashed_password");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User registeredUser = authService.register(request);

        assertEquals("test@example.com", registeredUser.getEmail());
        assertEquals("John", registeredUser.getFirstName());
        assertEquals("Smith", registeredUser.getLastName());
        assertEquals("hashed_password", registeredUser.getPassword());

        verify(passwordEncoder, times(1)).encode("MyPassword123");
    }

    @Test
    void register_shouldThrowException_whenEmailAlreadyExists() {

        RegisterRequest request = mock(RegisterRequest.class);

        when(request.getEmail()).thenReturn("test@example.com");

        User existingUser = new User(
                "test@example.com",
                "some_hashed_password",
                "John",
                "Smith"
        );

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(existingUser));

        assertThrows(
                EmailAlreadyExistsException.class,
                () -> authService.register(request)
        );

        verify(passwordEncoder, never()).encode(anyString());
        verify(userRepository, never()).save(any(User.class));

    }

    @Test
    void emailExists_shouldReturnTrue_whenEmailExists() {

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(new User(
                        "test@example.com",
                        "hashed_password",
                        "John",
                        "Smith"
                )));

        boolean result = authService.emailExists("test@example.com");

        assertTrue(result);
    }

    @Test
    void emailExists_shouldReturnFalse_whenEmailDoesNotExist() {

        when(userRepository.findByEmail("new@example.com"))
                .thenReturn(Optional.empty());

        boolean result = authService.emailExists("new@example.com");

        assertFalse(result);
    }

    @Test
    void loginShouldReturnUserWhenCredentialsAreValid() {
        LoginRequest request = new LoginRequest();
        request.setEmail("test@example.com");
        request.setPassword("password123");

        User user = new User(
                "test@example.com",
                "encodedPassword",
                "John",
                "Doe"
        );

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("password123", "encodedPassword"))
                .thenReturn(true);

        User result = authService.login(request);

        assertNotNull(result);
        assertEquals("test@example.com", result.getEmail());

        verify(passwordEncoder).matches("password123", "encodedPassword");
    }

    @Test
    void loginShouldThrowExceptionWhenEmailDoesNotExist() {
        LoginRequest request = new LoginRequest();
        request.setEmail("unknown@example.com");
        request.setPassword("password123");

        when(userRepository.findByEmail("unknown@example.com"))
                .thenReturn(Optional.empty());

        InvalidCredentialsException exception = assertThrows(
                InvalidCredentialsException.class,
                () -> authService.login(request)
        );

        assertEquals("Invalid email or password", exception.getMessage());

        verify(passwordEncoder, never()).matches(anyString(), anyString());
    }

    @Test
    void loginShouldThrowExceptionWhenPasswordIsIncorrect() {
        LoginRequest request = new LoginRequest();
        request.setEmail("test@example.com");
        request.setPassword("wrongPassword");

        User user = new User(
                "test@example.com",
                "encodedPassword",
                "John",
                "Doe"
        );

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("wrongPassword", "encodedPassword"))
                .thenReturn(false);

        InvalidCredentialsException exception = assertThrows(
                InvalidCredentialsException.class,
                () -> authService.login(request)
        );

        assertEquals("Invalid email or password", exception.getMessage());
    }


}
