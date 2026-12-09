package com.csit321g3.agenda.eduverse.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.csit321g3.agenda.eduverse.dto.AuthResponse;
import com.csit321g3.agenda.eduverse.dto.LoginRequest;
import com.csit321g3.agenda.eduverse.dto.RegisterRequest;
import com.csit321g3.agenda.eduverse.entity.Student;
import com.csit321g3.agenda.eduverse.repository.CampusRepository;
import com.csit321g3.agenda.eduverse.repository.StudentRepository;
import com.csit321g3.agenda.eduverse.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
    private final StudentRepository studentRepository = mock(StudentRepository.class);
    private final CampusRepository campusRepository = mock(CampusRepository.class);
    private final AuthController controller = new AuthController(
            authenticationManager,
            passwordEncoder,
            securityContextRepository,
            userRepository,
            studentRepository,
            campusRepository);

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

        ResponseEntity<?> response = controller.login(
                request, mock(HttpServletRequest.class), mock(HttpServletResponse.class));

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
        doReturn(List.of(new SimpleGrantedAuthority("ROLE_STUDENT")))
                .when(authentication).getAuthorities();

        ResponseEntity<?> response = controller.login(request, httpRequest, httpResponse);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        AuthResponse body = (AuthResponse) response.getBody();
        assertEquals("student@example.com", body.getEmail());
        assertEquals("STUDENT", body.getRole());
        verify(httpRequest).getSession(true);
        verify(httpRequest).changeSessionId();
        verify(securityContextRepository).saveContext(any(), any(), any());
    }

    @Test
    void registrationAlwaysCreatesStudentAndEncodesPassword() {
        RegisterRequest request = new RegisterRequest();
        request.setDisplayName("Test Student");
        request.setEmail("STUDENT@CIT.EDU");
        request.setPassword("test-password");
        request.setRole("ADMINISTRATOR");
        when(userRepository.existsByEmail("student@cit.edu")).thenReturn(false);
        when(passwordEncoder.encode("test-password")).thenReturn("encoded-password");
        when(studentRepository.save(any(Student.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ResponseEntity<?> response = controller.register(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        AuthResponse body = (AuthResponse) response.getBody();
        assertEquals("STUDENT", body.getRole());
        ArgumentCaptor<Student> studentCaptor = ArgumentCaptor.forClass(Student.class);
        verify(studentRepository).save(studentCaptor.capture());
        assertEquals("student@cit.edu", studentCaptor.getValue().getEmail());
        assertEquals("STUDENT", studentCaptor.getValue().getRole());
        assertEquals("encoded-password", studentCaptor.getValue().getPassword());
    }

    @Test
    void registrationRejectsEmailOutsideCitDomain() {
        RegisterRequest request = new RegisterRequest();
        request.setDisplayName("Test Student");
        request.setEmail("student@example.com");
        request.setPassword("test-password");

        ResponseEntity<?> response = controller.register(request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(
                "Please sign up with a verified university email ending in @cit.edu.",
                ((Map<?, ?>) response.getBody()).get("message")
        );
        verify(studentRepository, never()).save(any());
    }
}