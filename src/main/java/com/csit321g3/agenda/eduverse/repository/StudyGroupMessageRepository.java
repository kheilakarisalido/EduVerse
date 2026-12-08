package com.csit321g3.agenda.eduverse.repository;

import com.csit321g3.agenda.eduverse.entity.StudyGroupMessage;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudyGroupMessageRepository extends JpaRepository<StudyGroupMessage, Long> {
    List<StudyGroupMessage> findAllByStudyGroup_GroupIdOrderByCreatedAtAsc(Long groupId);
}