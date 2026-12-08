package com.csit321g3.agenda.eduverse.service;

import com.csit321g3.agenda.eduverse.dto.CreateStudyGroupRequest;
import com.csit321g3.agenda.eduverse.dto.StudyGroupResponse;
import com.csit321g3.agenda.eduverse.entity.Student;
import com.csit321g3.agenda.eduverse.entity.StudyGroup;
import com.csit321g3.agenda.eduverse.entity.StudyGroupInvite;
import com.csit321g3.agenda.eduverse.entity.StudyGroupMember;
import com.csit321g3.agenda.eduverse.entity.User;
import com.csit321g3.agenda.eduverse.repository.StudentRepository;
import com.csit321g3.agenda.eduverse.repository.StudyGroupInviteRepository;
import com.csit321g3.agenda.eduverse.repository.StudyGroupMemberRepository;
import com.csit321g3.agenda.eduverse.repository.StudyGroupRepository;
import com.csit321g3.agenda.eduverse.repository.UserRepository;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StudyGroupService {
        
        private static final List<String> VARIANTS = List.of("plum", "umber", "parchment", "taupe");
        private static final String INVITE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        private static final SecureRandom RANDOM = new SecureRandom();

        private final StudyGroupRepository sgrepo;
        private final StudyGroupMemberRepository memberRepo;
        private final StudyGroupInviteRepository inviteRepo;
        private final UserRepository userRepo;
        private final StudentRepository studentRepo;

        public StudyGroupService(
                StudyGroupRepository sgrepo,
                StudyGroupMemberRepository memberRepo,
                StudyGroupInviteRepository inviteRepo,
                UserRepository userRepo,
                StudentRepository studentRepo
        ) {
                this.sgrepo = sgrepo;
                this.memberRepo = memberRepo;
                this.inviteRepo = inviteRepo;
                this.userRepo = userRepo;
                this.studentRepo = studentRepo;
        }

        public List<StudyGroupResponse> getAllRoomsForUser(String email) {
                User currentUser = userRepo.findByEmailIgnoreCase(email).orElse(null);
                Long currentUserId = currentUser != null ? currentUser.getUserid() : null;

                return sgrepo.findAll().stream()
                        .filter(g -> "CAMPUS".equalsIgnoreCase(g.getVisibility())
                                || (currentUserId != null && memberRepo.existsByStudyGroup_GroupIdAndUser_Userid(g.getGroupId(), currentUserId)))
                        .map(g -> toResponse(g, currentUserId))
                        .toList();
        }

        @Transactional
        public StudyGroupResponse createRoom(CreateStudyGroupRequest req, String email) {
                User creator = userRepo.findByEmailIgnoreCase(email)
                        .orElseThrow(() -> new NoSuchElementException("User not found."));

                String code = req.getCode() != null ? req.getCode().trim().toUpperCase() : "";
                String title = req.getTitle() != null ? req.getTitle().trim() : "";
                if (code.isEmpty() || title.isEmpty()) {
                throw new IllegalArgumentException("Course code and room title are required.");
                }

                long existingCount = sgrepo.count();
                String chosenVariant = (req.getVariant() != null && !req.getVariant().isBlank())
                        ? req.getVariant().trim().toLowerCase()
                        : VARIANTS.get((int) (existingCount % VARIANTS.size()));

                String normalizedVisibility = "LINK_ONLY".equalsIgnoreCase(req.getVisibility())
                        ? "LINK_ONLY"
                        : "CAMPUS";

                String normalizedJoinPolicy = "INVITE_CODE".equalsIgnoreCase(req.getJoinPolicy())
                        ? "INVITE_CODE"
                        : "OPEN";

                StudyGroup group = new StudyGroup();
                group.setCourseCode(code);
                group.setName(title);
                group.setTagline((req.getTagline() != null && !req.getTagline().isBlank())
                        ? req.getTagline().trim()
                        : "A quiet space for shared scholarship.");
                group.setVisibility(normalizedVisibility);
                group.setJoinPolicy(normalizedJoinPolicy);
                group.setIsCampusVerified(true);
                group.setIsLive(true);
                group.setSessionTitle("Focus Session");
                group.setSessionEndsAt(Instant.now().plus(25, ChronoUnit.MINUTES));
                group.setThemeVariant(chosenVariant);
                group.setInviteCode(generateInviteCode());
                group.setGroupStreak(0);
                group.setCreatedAt(LocalDateTime.now());
                group.setCampus(creator.getCampus());
                group.setCreatedBy(creator);

                StudyGroup saved = sgrepo.save(group);

                StudyGroupMember ownerMember = new StudyGroupMember();
                ownerMember.setStudyGroup(saved);
                ownerMember.setUser(creator);
                ownerMember.setMemberRole("OWNER");
                ownerMember.setIsStudyingNow(true);
                ownerMember.setJoinedAt(Instant.now());
                memberRepo.save(ownerMember);

                return toResponse(saved, creator.getUserid());
        }

        @Transactional
        public StudyGroupResponse joinRoom(Long groupId, String email) {
        return joinRoom(groupId, email, null);
        }

        @Transactional
        public StudyGroupResponse joinRoom(Long groupId, String email, String providedCode) {
        User user = userRepo.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new NoSuchElementException("User not found."));
        StudyGroup group = sgrepo.findById(groupId)
                .orElseThrow(() -> new NoSuchElementException("Study Group ID " + groupId + " not found."));

        boolean alreadyMember = memberRepo.existsByStudyGroup_GroupIdAndUser_Userid(groupId, user.getUserid());
        if (!alreadyMember && "INVITE_CODE".equalsIgnoreCase(group.getJoinPolicy())) {
                String expected = group.getInviteCode() != null ? group.getInviteCode().trim() : "";
                if (providedCode == null || !expected.equalsIgnoreCase(providedCode.trim())) {
                throw new IllegalArgumentException("A valid invite code is required to join this group.");
                }
        }

        StudyGroupMember member = memberRepo
                .findByStudyGroup_GroupIdAndUser_Userid(groupId, user.getUserid())
                .orElseGet(() -> {
                        StudyGroupMember m = new StudyGroupMember();
                        m.setStudyGroup(group);
                        m.setUser(user);
                        m.setMemberRole("MEMBER");
                        m.setJoinedAt(Instant.now());
                        return m;
                });

        member.setIsStudyingNow(true);
        memberRepo.save(member);

        return toResponse(group, user.getUserid());
        }

        @Transactional
        public void leaveRoom(Long groupId, String email) {
                User user = userRepo.findByEmailIgnoreCase(email)
                        .orElseThrow(() -> new NoSuchElementException("User not found."));

                memberRepo.findByStudyGroup_GroupIdAndUser_Userid(groupId, user.getUserid())
                        .ifPresent(memberRepo::delete);
        }

        @Transactional
        public StudyGroupResponse toggleLiveStudy(Long groupId, boolean studyingNow, String email) {
                User user = userRepo.findByEmailIgnoreCase(email)
                        .orElseThrow(() -> new NoSuchElementException("User not found."));
                StudyGroup group = sgrepo.findById(groupId)
                        .orElseThrow(() -> new NoSuchElementException("Study Group ID " + groupId + " not found."));

                StudyGroupMember member = memberRepo
                        .findByStudyGroup_GroupIdAndUser_Userid(groupId, user.getUserid())
                        .orElseGet(() -> {
                        StudyGroupMember m = new StudyGroupMember();
                        m.setStudyGroup(group);
                        m.setUser(user);
                        m.setMemberRole("MEMBER");
                        m.setJoinedAt(Instant.now());
                        return m;
                        });

                member.setIsStudyingNow(studyingNow);
                memberRepo.save(member);

                long activeCount = memberRepo.countByStudyGroup_GroupIdAndIsStudyingNowTrue(groupId);
                group.setIsLive(activeCount > 0);
                if (activeCount > 0 && (group.getSessionEndsAt() == null || group.getSessionEndsAt().isBefore(Instant.now()))) {
                group.setSessionEndsAt(Instant.now().plus(25, ChronoUnit.MINUTES));
                }
                sgrepo.save(group);

                return toResponse(group, user.getUserid());
        }

        @Transactional
        public void invitePeer(Long groupId, String inviteeEmail, String inviterEmail) {
                User inviter = userRepo.findByEmailIgnoreCase(inviterEmail)
                        .orElseThrow(() -> new NoSuchElementException("Inviter not found."));
                StudyGroup group = sgrepo.findById(groupId)
                        .orElseThrow(() -> new NoSuchElementException("Study Group ID " + groupId + " not found."));

                String cleanTarget = inviteeEmail != null ? inviteeEmail.trim().toLowerCase() : "";
                if (cleanTarget.isEmpty()) {
                throw new IllegalArgumentException("Invitee email is required.");
                }

                StudyGroupInvite invite = new StudyGroupInvite();
                invite.setStudyGroup(group);
                invite.setInvitedBy(inviter);
                invite.setInvitedEmail(cleanTarget);
                userRepo.findByEmailIgnoreCase(cleanTarget).ifPresent(invite::setInvitedUser);
                invite.setStatus("PENDING");
                invite.setCreatedAt(Instant.now());

                inviteRepo.save(invite);
        }

        private StudyGroupResponse toResponse(StudyGroup group, Long currentUserId) {
                Long groupId = group.getGroupId();
                long memberCount = memberRepo.countByStudyGroup_GroupId(groupId);
                List<StudyGroupMember> activeMembers = memberRepo.findByStudyGroup_GroupIdAndIsStudyingNowTrue(groupId);
                long studyingNow = activeMembers.size();
                boolean isJoined = currentUserId != null
                        && memberRepo.existsByStudyGroup_GroupIdAndUser_Userid(groupId, currentUserId);

                List<String> scholarNames = activeMembers.stream()
                        .map(m -> resolveDisplayName(m.getUser()))
                        .toList();
                
                String hostName = group.getCreatedBy() != null
                ? resolveDisplayName(group.getCreatedBy())
                : "Group Host";

                boolean live = Boolean.TRUE.equals(group.getIsLive()) || studyingNow > 0;
                String statusText = live
                        ? studyingNow + " studying now"
                        : "Quiet room";
                String badge = Boolean.TRUE.equals(group.getIsCampusVerified())
                        ? "CAMPUS VERIFIED"
                        : "PEER GROUP";

                return new StudyGroupResponse(
                        groupId,
                        group.getCourseCode() != null ? group.getCourseCode() : "GEN 101",
                        badge,
                        group.getName(),
                        group.getTagline() != null ? group.getTagline() : "",
                        Math.max(1, memberCount),
                        studyingNow,
                        statusText,
                        live,
                        isJoined,
                        group.getThemeVariant() != null ? group.getThemeVariant() : "plum",
                        group.getVisibility() != null ? group.getVisibility() : "CAMPUS",
                        group.getInviteCode(),
                        group.getSessionTitle() != null ? group.getSessionTitle() : "A quiet afternoon",
                        group.getSessionEndsAt(),
                        scholarNames,
                        hostName,
                        group.getJoinPolicy() != null ? group.getJoinPolicy() : "OPEN"
                );
        }

        private String resolveDisplayName(User user) {
                if (user == null) return "Scholar";
                if (user instanceof Student s && s.getDisplayName() != null && !s.getDisplayName().isBlank()) {
                return s.getDisplayName();
                }
                return studentRepo.findById(user.getUserid())
                        .map(Student::getDisplayName)
                        .filter(n -> n != null && !n.isBlank())
                        .orElse(user.getEmail());
        }

        private String generateInviteCode() {
                String candidate;
                do {
                StringBuilder sb = new StringBuilder(8);
                for (int i = 0; i < 8; i++) {
                        sb.append(INVITE_CHARS.charAt(RANDOM.nextInt(INVITE_CHARS.length())));
                }
                candidate = sb.toString();
                } while (sgrepo.existsByInviteCode(candidate));
                return candidate;
        }

        public StudyGroupResponse getRoomByInviteCode(String inviteCode, String email) {
                User currentUser = userRepo.findByEmailIgnoreCase(email).orElse(null);
                Long currentUserId = currentUser != null ? currentUser.getUserid() : null;

                StudyGroup group = sgrepo.findByInviteCodeIgnoreCase(inviteCode.trim())
                        .orElseThrow(() -> new NoSuchElementException("Invite link is invalid or expired."));

                return toResponse(group, currentUserId);
        }
}