package com.csit321g3.agenda.eduverse.repository;

import com.csit321g3.agenda.eduverse.entity.StudyResourceFeedback;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudyResourceFeedbackRepository extends JpaRepository<StudyResourceFeedback, Long> {
    Optional<StudyResourceFeedback> findByResourceIdAndUserId(Long resourceId, Long userId);
    List<StudyResourceFeedback> findAllByResourceId(Long resourceId);
}