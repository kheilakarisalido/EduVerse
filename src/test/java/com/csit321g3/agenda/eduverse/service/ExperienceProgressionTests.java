package com.csit321g3.agenda.eduverse.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ExperienceProgressionTests {

    @Test
    void levelsUpAtTheConfiguredScholarXpThresholds() {
        long[] thresholds = {
                0L, 100L, 300L, 600L, 1000L, 1500L, 2100L, 2800L,
                3600L, 4500L, 5500L, 6600L, 7800L, 9100L, 10500L
        };
        for (int index = 0; index < thresholds.length; index++) {
            assertEquals(index + 1, ExperienceProgression.levelForExperience(thresholds[index]));
            if (index > 0) {
                assertEquals(index, ExperienceProgression.levelForExperience(thresholds[index] - 1));
            }
        }
        assertEquals(15, ExperienceProgression.levelForExperience(20000L));
    }
}
