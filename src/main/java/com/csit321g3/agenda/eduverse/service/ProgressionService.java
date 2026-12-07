package com.csit321g3.agenda.eduverse.service;

import com.csit321g3.agenda.eduverse.entity.Student;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class ProgressionService {

    public static final long XP_PER_LEVEL = 1000L;

    public String titleForLevel(int level) {
        if (level >= 20) return "Archivist";
        if (level >= 15) return "Chronicler";
        if (level >= 10) return "Bookkeeper";
        if (level >= 5) return "Scribe";
        return "Initiate";
    }

    public Map<String, Object> buildProgressionSummary(Student student) {
        long totalXp = student.getExperience() != null ? Math.max(0L, student.getExperience()) : 0L;
        int currentLevel = student.getLevel() != null ? Math.max(1, student.getLevel()) : 1;

        long xpIntoCurrentLevel = totalXp % XP_PER_LEVEL;
        int nextLevel = currentLevel + 1;
        double progressPercent = Math.min(100.0, (xpIntoCurrentLevel * 100.0) / XP_PER_LEVEL);

        return Map.of(
                "level", currentLevel,
                "experience", totalXp,
                "title", titleForLevel(currentLevel),
                "xpIntoCurrentLevel", xpIntoCurrentLevel,
                "xpPerLevel", XP_PER_LEVEL,
                "nextLevel", nextLevel,
                "progressPercent", progressPercent
        );
    }

    public Student awardExperience(Student student, long xpDelta) {
        long currentXp = student.getExperience() != null ? Math.max(0L, student.getExperience()) : 0L;
        long updatedXp = Math.max(0L, currentXp + xpDelta);
        int updatedLevel = (int) (updatedXp / XP_PER_LEVEL) + 1;

        student.setExperience(updatedXp);
        student.setLevel(updatedLevel);
        return student;
    }
}