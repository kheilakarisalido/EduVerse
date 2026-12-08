package com.csit321g3.agenda.eduverse.repository;

import com.csit321g3.agenda.eduverse.entity.FocusGoal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FocusGoalRepository extends JpaRepository<FocusGoal, Long> {

    List<FocusGoal> findAllByStudent_UseridOrderByCreatedAtAscGoalIdAsc(Long studentId);

    Optional<FocusGoal> findByGoalIdAndStudent_Userid(Long goalId, Long studentId);

    long countByStudent_Userid(Long studentId);
}
