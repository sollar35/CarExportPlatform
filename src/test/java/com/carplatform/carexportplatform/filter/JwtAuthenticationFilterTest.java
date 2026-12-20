package com.carplatform.carexportplatform.filter;

import com.carplatform.carexportplatform.entity.User;
import com.carplatform.carexportplatform.enums.UserRole;
import com.carplatform.carexportplatform.repository.UserRepository;
import com.carplatform.carexportplatform.service.JwtService;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class JwtAuthenticationFilterTest {

    private JwtService jwtService;
    private UserRepository userRepository;
    private JwtAuthenticationFilter filter;
    private FilterChain filterChain;

    @BeforeEach
    void setUp() {
        jwtService = mock(JwtService.class);
        userRepository = mock(UserRepository.class);
        filterChain = mock(FilterChain.class);

        filter = new JwtAuthenticationFilter(jwtService, userRepository);

        SecurityContextHolder.clearContext();
    }

    @Test
    void doFilterInternalShouldAuthenticateUserWithValidToken() throws Exception {
        User user = new User(
                "test@example.com",
                "password123",
                "John",
                "Smith"
        );
        user.setRole(UserRole.BUYER);

        when(jwtService.extractEmail("valid-token"))
                .thenReturn("test@example.com");

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer valid-token");

        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilterInternal(request, response, filterChain);

        var authentication = SecurityContextHolder.getContext().getAuthentication();

        assertNotNull(authentication);
        assertEquals(user, authentication.getPrincipal());
        assertTrue(authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_BUYER")));

        verify(filterChain).doFilter(request, response);
    }

    @Test
    void doFilterInternalShouldAuthenticateAdminUser() throws Exception {
        User user = new User(
                "admin@example.com",
                "password123",
                "Admin",
                "User"
        );

        user.setRole(UserRole.ADMIN);

        when(jwtService.extractEmail("admin-token"))
                .thenReturn("admin@example.com");

        when(userRepository.findByEmail("admin@example.com"))
                .thenReturn(Optional.of(user));

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer admin-token");

        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilterInternal(request, response, filterChain);

        var authentication = SecurityContextHolder.getContext().getAuthentication();

        assertNotNull(authentication);
        assertEquals(user, authentication.getPrincipal());

        assertTrue(authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN")));

        verify(filterChain).doFilter(request, response);
    }

    @Test
    void doFilterInternalShouldAuthenticateManagerUser() throws Exception {
        User user = new User(
                "manager@example.com",
                "password123",
                "Manager",
                "User"
        );

        user.setRole(UserRole.MANAGER);

        when(jwtService.extractEmail("manager-token"))
                .thenReturn("manager@example.com");

        when(userRepository.findByEmail("manager@example.com"))
                .thenReturn(Optional.of(user));

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer manager-token");

        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilterInternal(request, response, filterChain);

        var authentication = SecurityContextHolder.getContext().getAuthentication();

        assertNotNull(authentication);
        assertEquals(user, authentication.getPrincipal());

        assertTrue(authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_MANAGER")));

        verify(filterChain).doFilter(request, response);
    }

    @Test
    void doFilterInternalShouldRejectInvalidToken() throws Exception {
        when(jwtService.extractEmail("invalid-token"))
                .thenThrow(new io.jsonwebtoken.JwtException("Invalid token"));

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer invalid-token");

        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilterInternal(request, response, filterChain);

        assertEquals(401, response.getStatus());
        assertNull(SecurityContextHolder.getContext().getAuthentication());

        verify(filterChain, never()).doFilter(request, response);
    }

    @Test
    void doFilterInternalShouldRejectTokenWhenUserNotFound() throws Exception {
        when(jwtService.extractEmail("valid-token"))
                .thenReturn("unknown@example.com");

        when(userRepository.findByEmail("unknown@example.com"))
                .thenReturn(Optional.empty());

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer valid-token");

        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilterInternal(request, response, filterChain);

        assertEquals(401, response.getStatus());
        assertNull(SecurityContextHolder.getContext().getAuthentication());

        verify(filterChain, never()).doFilter(request, response);
    }

    @Test
    void doFilterInternalShouldContinueWhenAuthorizationHeaderIsMissing() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        assertEquals(200, response.getStatus());

        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtService, userRepository);
    }

}
