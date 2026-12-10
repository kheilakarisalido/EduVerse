package com.csit321g3.agenda.eduverse.repository;

import com.csit321g3.agenda.eduverse.entity.StudyResource;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudyResourceRepository extends JpaRepository<StudyResource, Long> {
    List<StudyResource> findAllByOrderByCreatedAtDesc();
    List<StudyResource> findAllByStudyGroupIsNullOrderByCreatedAtDesc();
    List<StudyResource> findAllByStudyGroup_GroupIdOrderByCreatedAtDesc(Long groupId);
}