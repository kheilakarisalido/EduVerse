package com.csit321g3.agenda.eduverse.repository;

import com.csit321g3.agenda.eduverse.entity.Milestone;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MilestoneRepository extends JpaRepository<Milestone, Long> {
    List<Milestone> findAllByStudent_UseridOrderByTargetDateAsc(Long studentId);

    Optional<Milestone> findByMilestoneIdAndStudent_Userid(Long milestoneId, Long studentId);
}
