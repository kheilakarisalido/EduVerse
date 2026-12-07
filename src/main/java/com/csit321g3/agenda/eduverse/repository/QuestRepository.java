package com.csit321g3.agenda.eduverse.repository;

import com.csit321g3.agenda.eduverse.entity.Quest;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuestRepository extends JpaRepository<Quest, Long> {
    List<Quest> findAllByStudent_UseridOrderByCreatedAtDesc(Long studentId);

    Optional<Quest> findByQuestIdAndStudent_Userid(Long questId, Long studentId);
}
