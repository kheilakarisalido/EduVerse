package com.csit321g3.agenda.eduverse.controller;

import com.csit321g3.agenda.eduverse.entity.Student;
import com.csit321g3.agenda.eduverse.entity.User;
import com.csit321g3.agenda.eduverse.repository.StudentRepository;
import com.csit321g3.agenda.eduverse.repository.UserRepository;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/leaderboard")
public class LeaderboardController {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;

    public LeaderboardController(
            StudentRepository studentRepository,
            UserRepository userRepository
    ) {
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<Map<String, Object>> getLeaderboard(Authentication auth) {
        Long currentUserId = null;
        if (auth != null && auth.getName() != null) {
            currentUserId = userRepository.findByEmailIgnoreCase(auth.getName())
                    .map(User::getUserid)
                    .orElse(null);
        }

        List<Student> rankedStudents = studentRepository.findAllByOrderByExperienceDesc();
        
        List<Map<String, Object>> result = new ArrayList<>();

        for (int i = 0; i < rankedStudents.size(); i++) {
            Student s = rankedStudents.get(i);
            String displayName = (s.getDisplayName() != null && !s.getDisplayName().isBlank())
                    ? s.getDisplayName()
                    : s.getEmail();

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("rank", i + 1);
            row.put("name", displayName);
            row.put("xp", s.getExperience());
            row.put("level", s.getLevel());
            row.put("isCurrentUser", currentUserId != null && currentUserId.equals(s.getUserid()));
            result.add(row);
        }

        return result;
    }
}