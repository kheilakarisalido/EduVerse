package com.csit321g3.agenda.eduverse.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.csit321g3.agenda.eduverse.dto.LoginRequest;
import com.csit321g3.agenda.eduverse.dto.RegisterRequest;
import com.csit321g3.agenda.eduverse.entity.Student;
import com.csit321g3.agenda.eduverse.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.SecurityContextRepository;

class AuthControllerTests {

    private final AuthenticationManager authenticationManager = mock(AuthenticationManager.class);
    private final PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
    private final SecurityContextRepository securityContextRepository = mock(SecurityContextRepository.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final AuthController controller = new AuthController(
        authenticationManager, passwordEncoder, securityContextRepository, userRepository);

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void loginRejectsInvalidCredentials() {
        LoginRequest request = new LoginRequest();
        request.setEmail("student@example.com");
        request.setPassword("wrong-password");
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenThrow(new BadCredentialsException("Bad credentials"));

        var response = controller.login(request, mock(HttpServletRequest.class), mock(HttpServletResponse.class));

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        verify(securityContextRepository, never()).saveContext(any(), any(), any());
    }

    @Test
    void loginStoresAuthenticatedUserInSession() {
        LoginRequest request = new LoginRequest();
        request.setEmail("STUDENT@example.com");
        request.setPassword("test-password");
        Authentication authentication = mock(Authentication.class);
        HttpServletRequest httpRequest = mock(HttpServletRequest.class);
        HttpServletResponse httpResponse = mock(HttpServletResponse.class);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenReturn(authentication);
        when(authentication.getName()).thenReturn("student@example.com");
        doReturn(java.util.List.of(new SimpleGrantedAuthority("ROLE_STUDENT")))
            .when(authentication).getAuthorities();

        var response = controller.login(request, httpRequest, httpResponse);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("student@example.com", response.getBody().getEmail());
        assertEquals("STUDENT", response.getBody().getRole());
        verify(httpRequest).getSession(true);
        verify(httpRequest).changeSessionId();
        verify(securityContextRepository).saveContext(any(), any(), any());
    }

    @Test
    void registrationAlwaysCreatesStudentAndEncodesPassword() {
        RegisterRequest request = new RegisterRequest();
        request.setFullName("Test Student");
        request.setEmail("STUDENT@example.com");
        request.setPassword("test-password");
        request.setRole("ADMINISTRATOR");
        when(userRepository.existsByEmail("student@example.com")).thenReturn(false);
        when(passwordEncoder.encode("test-password")).thenReturn("encoded-password");

        var response = controller.register(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals("STUDENT", response.getBody().getRole());
        var studentCaptor = org.mockito.ArgumentCaptor.forClass(Student.class);
        verify(userRepository).save(studentCaptor.capture());
        assertEquals("student@example.com", studentCaptor.getValue().getEmail());
        assertEquals("STUDENT", studentCaptor.getValue().getRole());
        assertEquals("encoded-password", studentCaptor.getValue().getPassword());
    }
}
