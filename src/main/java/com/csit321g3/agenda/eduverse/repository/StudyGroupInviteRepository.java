package com.csit321g3.agenda.eduverse.repository;

import com.csit321g3.agenda.eduverse.entity.StudyGroupInvite;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudyGroupInviteRepository extends JpaRepository<StudyGroupInvite, Long> {
    List<StudyGroupInvite> findByInvitedUser_UseridAndStatus(Long userid, String status);
    List<StudyGroupInvite> findByInvitedEmailIgnoreCaseAndStatus(String email, String status);
}