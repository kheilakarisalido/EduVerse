package com.csit321g3.agenda.eduverse.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.csit321g3.agenda.eduverse.entity.StudyGroup;
public interface StudyGroupRepository extends JpaRepository<StudyGroup, Long>
{
    boolean existsByInviteCode(String inviteCode);
}