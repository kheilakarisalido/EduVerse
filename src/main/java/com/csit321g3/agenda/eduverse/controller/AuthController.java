package com.csit321g3.agenda.eduverse.controller;

import com.csit321g3.agenda.eduverse.dto.AuthResponse;
import com.csit321g3.agenda.eduverse.dto.LoginRequest;
import com.csit321g3.agenda.eduverse.dto.RegisterRequest;
import com.csit321g3.agenda.eduverse.entity.Campus;
import com.csit321g3.agenda.eduverse.entity.Student;
import com.csit321g3.agenda.eduverse.entity.User;
import com.csit321g3.agenda.eduverse.repository.CampusRepository;
import com.csit321g3.agenda.eduverse.repository.StudentRepository;
import com.csit321g3.agenda.eduverse.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;
    private final SecurityContextRepository securityContextRepository;
    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final CampusRepository campusRepository;

    public AuthController(
            AuthenticationManager authenticationManager,
            PasswordEncoder passwordEncoder,
            SecurityContextRepository securityContextRepository,
            UserRepository userRepository,
            StudentRepository studentRepository,
            CampusRepository campusRepository
    ) {
        this.authenticationManager = authenticationManager;
        this.passwordEncoder = passwordEncoder;
        this.securityContextRepository = securityContextRepository;
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.campusRepository = campusRepository;
    }

    @GetMapping("/csrf")
    public Map<String, String> csrf(CsrfToken token) {
        return Map.of("token", token.getToken());
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody LoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse
    ) {
        String email = request.getEmail() != null ? request.getEmail().trim() : "";
        String password = request.getPassword() != null ? request.getPassword() : "";

        if (email.isEmpty() || password.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Email and password are required."));
        }

        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email.toLowerCase(), password)
            );

            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(auth);
            SecurityContextHolder.setContext(context);
            securityContextRepository.saveContext(context, httpRequest, httpResponse);

            User user = userRepository.findByEmailIgnoreCase(email).orElseThrow();
            if (user instanceof Student student) {
                if (student.getLevel() == null || student.getLevel() < 1) {
                    student.setLevel(1);
                }
                if (student.getExperience() == null || student.getExperience() < 0L) {
                    student.setExperience(0L);
                }
            }
            user.setLastLoginTime(Instant.now());
            userRepository.save(user);

            String displayName = user.getEmail();
            if (user instanceof Student student
                    && student.getDisplayName() != null
                    && !student.getDisplayName().isBlank()) {
                displayName = student.getDisplayName();
            } else if (user.getUserid() != null) {
                displayName = studentRepository.findById(user.getUserid())
                        .map(Student::getDisplayName)
                        .filter(name -> name != null && !name.isBlank())
                        .orElse(user.getEmail());
            }

            Long campusId = user.getCampus() != null ? user.getCampus().getCampusId() : null;

            return ResponseEntity.ok(new AuthResponse(
                    user.getUserid(),
                    user.getEmail(),
                    user.getRole(),
                    displayName,
                    campusId
            ));
        } catch (AuthenticationException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Invalid email or password."));
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        String displayName = request.getDisplayName() != null
            ? request.getDisplayName().trim()
            : "";
        String email = request.getEmail() != null
                ? request.getEmail().trim().toLowerCase(Locale.ROOT)
                : "";
        String password = request.getPassword() != null ? request.getPassword() : "";

        if (displayName.isEmpty() || email.isEmpty() || password.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Full name, email, and password are required."));
        }

        if (!email.endsWith("@cit.edu")) {
            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "message",
                            "Please sign up with a verified university email ending in @cit.edu."
                    ));
        }

        if (password.length() < 6) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Password must be at least 6 characters."));
        }

        if (userRepository.existsByEmail(email) || userRepository.findByEmailIgnoreCase(email).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "An account with that email already exists."));
        }

        String role = "STUDENT";

        Campus resolvedCampus = null;
        if (request.getCampusId() != null) {
            resolvedCampus = campusRepository.findById(request.getCampusId()).orElse(null);
        } else if (email.contains("@")) {
            String emailDomain = email.substring(email.indexOf('@') + 1).trim().toLowerCase();
            resolvedCampus = campusRepository.findByDomainIgnoreCase(emailDomain).orElse(null);
        }

        Instant now = Instant.now();
        Student student = new Student();
        student.setDisplayName(displayName);
        student.setEmail(email);
        student.setPassword(passwordEncoder.encode(password));
        student.setRole(role);
        student.setCampus(resolvedCampus);
        student.setCreatedAt(now);
        student.setCoinBalance(0.0);
        student.setDailyStreakCount(0);
        student.setLastStudyDate(null);

        Student saved = studentRepository.save(student);
        Long savedCampusId = saved.getCampus() != null ? saved.getCampus().getCampusId() : null;

        AuthResponse response = new AuthResponse(
                saved.getUserid(),
                saved.getEmail(),
                saved.getRole(),
                saved.getDisplayName(),
                savedCampusId
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}