package com.csit321g3.agenda.eduverse.repository;

import com.csit321g3.agenda.eduverse.entity.StudyGroupMember;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudyGroupMemberRepository extends JpaRepository<StudyGroupMember, Long> {
    long countByStudyGroup_GroupId(Long groupId);
    long countByStudyGroup_GroupIdAndIsStudyingNowTrue(Long groupId);
    boolean existsByStudyGroup_GroupIdAndUser_Userid(Long groupId, Long userid);
    Optional<StudyGroupMember> findByStudyGroup_GroupIdAndUser_Userid(Long groupId, Long userid);
    List<StudyGroupMember> findByStudyGroup_GroupIdAndIsStudyingNowTrue(Long groupId);
    List<StudyGroupMember> findAllByStudyGroup_GroupId(Long groupId);
}