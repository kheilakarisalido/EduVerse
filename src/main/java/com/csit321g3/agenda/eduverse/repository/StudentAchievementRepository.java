package com.csit321g3.agenda.eduverse.repository;

import com.csit321g3.agenda.eduverse.entity.StudentAchievement;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface StudentAchievementRepository extends JpaRepository<StudentAchievement, Long> {

    List<StudentAchievement> findAllByStudent_Userid(Long studentId);

    boolean existsByStudent_UseridAndAchievement_AchievementId(Long studentId, Long achievementId);

    @Modifying
    @Query("delete from StudentAchievement sa where sa.achievement.achievementId = :achievementId")
    void deleteAllForAchievement(Long achievementId);

    /** [achievementName, collectedCount] for every achievement, most collected first. */
    @Query("""
            select a.achievementName, count(sa.studentAchievementId)
            from Achievement a
            left join StudentAchievement sa on sa.achievement = a
            group by a.achievementId, a.achievementName
            order by count(sa.studentAchievementId) desc, a.achievementName asc
            """)
    List<Object[]> countCollectedPerAchievement();
}
