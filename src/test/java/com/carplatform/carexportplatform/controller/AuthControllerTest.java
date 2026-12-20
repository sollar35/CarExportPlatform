package com.carplatform.carexportplatform.controller;

import com.carplatform.carexportplatform.dto.auth.LoginRequest;
import com.carplatform.carexportplatform.exception.EmailAlreadyExistsException;
import com.carplatform.carexportplatform.exception.GlobalExceptionHandler;
import com.carplatform.carexportplatform.exception.InvalidCredentialsException;
import com.carplatform.carexportplatform.service.AuthService;
import com.carplatform.carexportplatform.service.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

import com.carplatform.carexportplatform.dto.auth.RegisterRequest;
import com.carplatform.carexportplatform.entity.User;
import com.carplatform.carexportplatform.enums.UserRole;
import org.springframework.http.MediaType;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

@ExtendWith(MockitoExtension.class)
public class AuthControllerTest {

    @Mock
    private AuthService authService;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthController authController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = standaloneSetup(authController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void register_shouldReturnUser_whenRequestIsValid() throws Exception {
        User user = new User(
                "test@example.com",
                "encodedPassword",
                "Ivan",
                "Ivanov"
        );
        user.setRole(UserRole.BUYER);

        when(authService.register(any(RegisterRequest.class)))
                .thenReturn(user);

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "email": "test@example.com",
                            "password": "password123",
                            "firstName": "Ivan",
                            "lastName": "Ivanov"
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("test@example.com"))
                .andExpect(jsonPath("$.firstName").value("Ivan"))
                .andExpect(jsonPath("$.lastName").value("Ivanov"))
                .andExpect(jsonPath("$.role").value("BUYER"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void register_shouldReturnBadRequest_whenEmailIsBlank() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "email": "",
                        "password": "password123",
                        "firstName": "Ivan",
                        "lastName": "Ivanov"
                    }
                    """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void register_shouldReturnConflict_whenEmailAlreadyExists() throws Exception {
        when(authService.register(any(RegisterRequest.class)))
                .thenThrow(new EmailAlreadyExistsException("Email is already registered"));

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "email": "test@example.com",
                        "password": "password123",
                        "firstName": "Ivan",
                        "lastName": "Ivanov"
                    }
                    """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Email is already registered"));
    }

    @Test
    void login_shouldReturnUser_whenCredentialsAreValid() throws Exception {
        User user = new User(
                "test@example.com",
                "encodedPassword",
                "Ivan",
                "Ivanov"
        );
        user.setRole(UserRole.BUYER);

        when(authService.login(any(LoginRequest.class)))
                .thenReturn(user);

        when(jwtService.generateToken("test@example.com"))
                .thenReturn("test.jwt.token");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "email": "test@example.com",
                        "password": "password123"
                    }
                    """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("test@example.com"))
                .andExpect(jsonPath("$.firstName").value("Ivan"))
                .andExpect(jsonPath("$.lastName").value("Ivanov"))
                .andExpect(jsonPath("$.role").value("BUYER"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.token").value("test.jwt.token"));
    }

    @Test
    void login_shouldReturnUnauthorized_whenCredentialsAreInvalid() throws Exception {
        when(authService.login(any(LoginRequest.class)))
                .thenThrow(new InvalidCredentialsException("Invalid email or password"));

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "email": "test@example.com",
                        "password": "wrongPassword"
                    }
                    """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password"));
    }

    @Test
    void login_shouldReturnBadRequest_whenEmailIsBlank() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "email": "",
                        "password": "password123"
                    }
                    """))
                .andExpect(status().isBadRequest());
    }

}
