package com.csit321g3.agenda.eduverse.repository;

import com.csit321g3.agenda.eduverse.entity.FocusSession;
import java.time.Instant;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FocusSessionRepository extends JpaRepository<FocusSession, Long> {

    long countByStudent_Userid(Long studentId);

    /** Sessions completed in [from, to). */
    long countByCompletedAtGreaterThanEqualAndCompletedAtLessThan(Instant from, Instant to);
}
