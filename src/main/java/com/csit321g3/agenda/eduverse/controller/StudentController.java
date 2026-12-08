package com.csit321g3.agenda.eduverse.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.csit321g3.agenda.eduverse.dto.StudentProfileResponse;
import com.csit321g3.agenda.eduverse.entity.Student;
import com.csit321g3.agenda.eduverse.repository.StudentRepository;
import com.csit321g3.agenda.eduverse.service.StudentService;

@RestController
@RequestMapping(path = "/api/students")
public class StudentController {

    @Autowired
    private StudentService sserv;

    @Autowired
    private StudentRepository studentRepository;

    @GetMapping("/me")
    public StudentProfileResponse getCurrentStudent(Authentication authentication) {
        Student student = studentRepository.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student profile not found."
                ));
        return new StudentProfileResponse(
                student.getUserid(),
                student.getEmail(),
                student.getDisplayName(),
                student.getLevel(),
                student.getExperience()
        );
    }

    @GetMapping("/leaderboard")
    public List<Map<String, Object>> getLeaderboard(Authentication auth) {
        String currentEmail = auth != null ? auth.getName() : "";
        List<Student> topStudents = studentRepository.findTop10ByOrderByCoinBalanceDescDailyStreakCountDesc();

        List<Map<String, Object>> board = new ArrayList<>();
        for (int i = 0; i < topStudents.size(); i++) {
            Student s = topStudents.get(i);
            boolean isCurrent = s.getEmail() != null && s.getEmail().equalsIgnoreCase(currentEmail);
            String name = (s.getDisplayName() != null && !s.getDisplayName().isBlank())
                    ? s.getDisplayName()
                    : s.getEmail();
            long xp = s.getCoinBalance() != null ? Math.round(s.getCoinBalance()) : 0L;

            board.add(Map.of(
                    "rank", String.format("%02d", i + 1),
                    "name", isCurrent ? "You · " + name : name,
                    "xp", String.format("%,d", xp),
                    "isCurrentUser", isCurrent
            ));
        }
        return board;
    }

    // C
    @PostMapping
    public Student create(@RequestBody Student student) {
        return sserv.postStudent(student);
    }

    // R all
    @GetMapping
    public List<Student> getAll() {
        return sserv.getAllStudents();
    }

    // R one
    @GetMapping("/{id}")
    public Student getById(@PathVariable Long id) {
        return sserv.getStudentById(id);
    }

    // U
    @PutMapping("/{id}")
    public Student update(
            @PathVariable Long id,
            @RequestBody Student student) {

        return sserv.putStudent(id, student);
    }

    // D
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        sserv.deleteStudent(id);
    }
}