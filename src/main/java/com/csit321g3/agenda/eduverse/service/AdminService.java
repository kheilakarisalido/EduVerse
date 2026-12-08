package com.csit321g3.agenda.eduverse.service;

import com.csit321g3.agenda.eduverse.dto.AdminRequest;
import com.csit321g3.agenda.eduverse.dto.AdminResponse;
import com.csit321g3.agenda.eduverse.entity.Admin;
import com.csit321g3.agenda.eduverse.entity.Campus;
import com.csit321g3.agenda.eduverse.entity.User;
import com.csit321g3.agenda.eduverse.repository.AdminRepository;
import com.csit321g3.agenda.eduverse.repository.CampusRepository;
import com.csit321g3.agenda.eduverse.repository.UserRepository;
import java.time.Instant;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AdminService {

    public static final String ADMIN_ROLE = "ADMINISTRATOR";
    private static final int MIN_PASSWORD_LENGTH = 8;

    private final AdminRepository adminRepository;
    private final UserRepository userRepository;
    private final CampusRepository campusRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminService(
            AdminRepository adminRepository,
            UserRepository userRepository,
            CampusRepository campusRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.adminRepository = adminRepository;
        this.userRepository = userRepository;
        this.campusRepository = campusRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<AdminResponse> getAll() {
        return adminRepository.findAllAdministrators().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public AdminResponse getById(Long id) {
        return toResponse(getAdministrator(id));
    }

    @Transactional
    public AdminResponse create(AdminRequest request) {
        String email = requireEmail(request);
        if (userRepository.findByEmailIgnoreCase(email).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with that email already exists.");
        }
        String password = request.password();
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Password must be at least " + MIN_PASSWORD_LENGTH + " characters.");
        }

        Admin admin = new Admin();
        admin.setEmail(email);
        admin.setPassword(passwordEncoder.encode(password));
        admin.setRole(ADMIN_ROLE);
        admin.setCampus(resolveCampus(request.campusId()));
        admin.setCreatedAt(Instant.now());
        return toResponse(adminRepository.save(admin));
    }

    @Transactional
    public AdminResponse update(Long id, AdminRequest request) {
        User admin = getAdministrator(id);
        String email = requireEmail(request);

        userRepository.findByEmailIgnoreCase(email)
                .filter(other -> !other.getUserid().equals(admin.getUserid()))
                .ifPresent(other -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with that email already exists.");
                });

        admin.setEmail(email);
        if (request.password() != null && !request.password().isEmpty()) {
            if (request.password().length() < MIN_PASSWORD_LENGTH) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Password must be at least " + MIN_PASSWORD_LENGTH + " characters.");
            }
            admin.setPassword(passwordEncoder.encode(request.password()));
        }
        admin.setCampus(resolveCampus(request.campusId()));
        return toResponse(userRepository.save(admin));
    }

    /**
     * Removes admin access. Accounts created as Admin are deleted; students that were
     * promoted to ADMINISTRATOR are demoted back to STUDENT so their data is kept.
     */
    @Transactional
    public void delete(Long id, String currentEmail) {
        User admin = getAdministrator(id);
        if (admin.getEmail().equalsIgnoreCase(currentEmail)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "You cannot remove your own admin access.");
        }
        if (adminRepository.findAllAdministrators().size() <= 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "At least one administrator must remain.");
        }

        if (admin instanceof Admin) {
            try {
                userRepository.delete(admin);
                userRepository.flush();
            } catch (DataIntegrityViolationException ex) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "This admin still owns data (e.g. study groups) and cannot be deleted.");
            }
        } else {
            admin.setRole("STUDENT");
            userRepository.save(admin);
        }
    }

    private User getAdministrator(Long id) {
        return userRepository.findById(id)
                .filter(user -> ADMIN_ROLE.equalsIgnoreCase(user.getRole()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Admin " + id + " not found."));
    }

    private Campus resolveCampus(Long campusId) {
        if (campusId == null) {
            return null;
        }
        return campusRepository.findById(campusId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Campus " + campusId + " not found."));
    }

    private String requireEmail(AdminRequest request) {
        if (request == null || request.email() == null || !request.email().contains("@")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A valid email is required.");
        }
        return request.email().trim().toLowerCase();
    }

    private AdminResponse toResponse(User user) {
        return new AdminResponse(
                user.getUserid(),
                user.getEmail(),
                user.getRole(),
                user.getCampus() != null ? user.getCampus().getCampusId() : null,
                user.getCreatedAt() != null ? user.getCreatedAt().toString() : null,
                user.getLastLoginTime() != null ? user.getLastLoginTime().toString() : null
        );
    }
}
