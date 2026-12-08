package com.csit321g3.agenda.eduverse.service;

import com.csit321g3.agenda.eduverse.entity.Student;

public final class ExperienceProgression {

    // Keep these thresholds aligned with SCHOLAR_LEVELS in the frontend.
    private static final long[] LEVEL_XP_THRESHOLDS = {
            0L, 100L, 300L, 600L, 1000L, 1500L, 2100L, 2800L,
            3600L, 4500L, 5500L, 6600L, 7800L, 9100L, 10500L
    };

    private ExperienceProgression() {
    }

    public static void award(Student student, long experiencePoints) {
        long experience = student.getExperience() + experiencePoints;
        student.setExperience(experience);
        student.setLevel(Math.max(student.getLevel(), levelForExperience(experience)));
    }

    public static int levelForExperience(long experience) {
        int level = 1;
        for (int index = 1; index < LEVEL_XP_THRESHOLDS.length; index++) {
            if (experience < LEVEL_XP_THRESHOLDS[index]) {
                break;
            }
            level = index + 1;
        }
        return level;
    }
}
