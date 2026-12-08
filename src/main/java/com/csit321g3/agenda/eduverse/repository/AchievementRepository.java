package com.csit321g3.agenda.eduverse.repository;

import com.csit321g3.agenda.eduverse.entity.Achievement;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AchievementRepository extends JpaRepository<Achievement, Long> {
    List<Achievement> findAllByOrderByAchievementIdAsc();
}
