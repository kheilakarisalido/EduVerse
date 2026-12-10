package com.csit321g3.agenda.eduverse.controller;

import com.csit321g3.agenda.eduverse.entity.Student;
import com.csit321g3.agenda.eduverse.entity.StudyGroup;
import com.csit321g3.agenda.eduverse.entity.StudyResource;
import com.csit321g3.agenda.eduverse.entity.StudyResourceFeedback;
import com.csit321g3.agenda.eduverse.entity.User;
import com.csit321g3.agenda.eduverse.repository.StudentRepository;
import com.csit321g3.agenda.eduverse.repository.StudyGroupMemberRepository;
import com.csit321g3.agenda.eduverse.repository.StudyGroupRepository;
import com.csit321g3.agenda.eduverse.repository.StudyResourceFeedbackRepository;
import com.csit321g3.agenda.eduverse.repository.StudyResourceRepository;
import com.csit321g3.agenda.eduverse.repository.UserRepository;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/resources")
public class StudyResourceController {

    private static final long MAX_PDF_BYTES = 20L * 1024L * 1024L;
    private static final long MAX_TXT_BYTES = 2L * 1024L * 1024L;
    private static final String KEY_MESSAGE = "message";
    private static final Set<String> ALLOWED_TYPES = Set.of(
            "REVIEWER", "STUDY NOTES", "ANNOTATIONS", "TEXTBOOK"
    );
    private static final Set<String> ALLOWED_THEMES = Set.of(
            "parchment", "sage", "terracotta", "plum", "umber"
    );

    private final StudyResourceRepository resourceRepo;
    private final StudyResourceFeedbackRepository feedbackRepo;
    private final UserRepository userRepo;
    private final StudentRepository studentRepo;
    private final StudyGroupRepository studyGroupRepo;
    private final StudyGroupMemberRepository studyGroupMemberRepo;
    private final HttpClient httpClient = HttpClient.newHttpClient();

    @Value("${supabase.url}")
    private String supabaseUrl;

    @Value("${supabase.service-key}")
    private String supabaseServiceKey;

    @Value("${supabase.storage.bucket:study-resources}")
    private String bucketName;

    public StudyResourceController(
            StudyResourceRepository resourceRepo,
            StudyResourceFeedbackRepository feedbackRepo,
            UserRepository userRepo,
            StudentRepository studentRepo,
            StudyGroupRepository studyGroupRepo,
            StudyGroupMemberRepository studyGroupMemberRepo
    ) {
        this.resourceRepo = resourceRepo;
        this.feedbackRepo = feedbackRepo;
        this.userRepo = userRepo;
        this.studentRepo = studentRepo;
        this.studyGroupRepo = studyGroupRepo;
        this.studyGroupMemberRepo = studyGroupMemberRepo;
    }

    @GetMapping
    public List<Map<String, Object>> listResources(Authentication auth) {
        Long currentUserId = resolveCurrentUserId(auth);
        return resourceRepo.findAllByStudyGroupIsNullOrderByCreatedAtDesc().stream()
                .map(r -> toDto(r, currentUserId, null))
                .toList();
    }

    @GetMapping("/groups/{groupId}")
    public List<Map<String, Object>> listGroupResources(
            @PathVariable Long groupId,
            Authentication auth
    ) {
        User user = requireGroupMember(groupId, auth);
        return resourceRepo.findAllByStudyGroup_GroupIdOrderByCreatedAtDesc(groupId).stream()
                .map(resource -> toDto(resource, user.getUserid(), null))
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getResource(@PathVariable Long id, Authentication auth) {
        StudyResource resource = resourceRepo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Resource not found."));
        requireResourceAccess(resource, auth);
        Long currentUserId = resolveCurrentUserId(auth);
        StudyResourceFeedback feedback = currentUserId != null
                ? feedbackRepo.findByResourceIdAndUserId(id, currentUserId).orElse(null)
                : null;
        return ResponseEntity.ok(toDto(resource, currentUserId, feedback));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Transactional
    public ResponseEntity<Map<String, Object>> uploadResource(
            @RequestParam("title") String title,
            @RequestParam("authorName") String authorName,
            @RequestParam("courseCode") String courseCode,
            @RequestParam(value = "type", defaultValue = "REVIEWER") String type,
            @RequestParam(value = "coverTheme", defaultValue = "parchment") String coverTheme,
            @RequestParam(value = "isOriginalWork", defaultValue = "true") boolean isOriginalWork,
            @RequestParam(value = "citationText", required = false) String citationText,
            @RequestParam(value = "agreedToGuidelines", defaultValue = "false") boolean agreedToGuidelines,
            @RequestPart("file") MultipartFile file,
            Authentication auth
    ) {
        User uploader = userRepo.findByEmailIgnoreCase(auth.getName())
                .orElseThrow(() -> new NoSuchElementException("User not found."));
        return storeResource(
                title, authorName, courseCode, type, coverTheme, isOriginalWork,
                citationText, agreedToGuidelines, file, null, uploader
        );
    }

    @PostMapping(path = "/groups/{groupId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Transactional
    public ResponseEntity<Map<String, Object>> uploadGroupResource(
            @PathVariable Long groupId,
            @RequestParam("title") String title,
            @RequestParam("authorName") String authorName,
            @RequestParam("courseCode") String courseCode,
            @RequestParam(value = "type", defaultValue = "REVIEWER") String type,
            @RequestParam(value = "coverTheme", defaultValue = "parchment") String coverTheme,
            @RequestParam(value = "isOriginalWork", defaultValue = "true") boolean isOriginalWork,
            @RequestParam(value = "citationText", required = false) String citationText,
            @RequestParam(value = "agreedToGuidelines", defaultValue = "false") boolean agreedToGuidelines,
            @RequestPart("file") MultipartFile file,
            Authentication auth
    ) {
        User uploader = requireGroupMember(groupId, auth);
        StudyGroup group = studyGroupRepo.findById(groupId)
                .orElseThrow(() -> new NoSuchElementException("Study room not found."));
        return storeResource(
                title, authorName, courseCode, type, coverTheme, isOriginalWork,
                citationText, agreedToGuidelines, file, group, uploader
        );
    }

    private ResponseEntity<Map<String, Object>> storeResource(
            String title,
            String authorName,
            String courseCode,
            String type,
            String coverTheme,
            boolean isOriginalWork,
            String citationText,
            boolean agreedToGuidelines,
            MultipartFile file,
            StudyGroup group,
            User uploader
    ) {
        String validationError = validateUploadRequest(
                title, authorName, courseCode, isOriginalWork, citationText, agreedToGuidelines, file
        );
        if (validationError != null) {
            return ResponseEntity.badRequest().body(Map.of(KEY_MESSAGE, validationError));
        }

        String originalName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "document";
        boolean isTxt = originalName.toLowerCase().endsWith(".txt");
        String ext = isTxt ? "txt" : "pdf";
        String contentType = isTxt ? "text/plain" : "application/pdf";
        String storagePath = String.join("/", String.valueOf(uploader.getUserid()), UUID.randomUUID() + "." + ext);

        byte[] fileBytes;
        try {
            fileBytes = file.getBytes();
            String uploadError = pushToSupabaseStorage(storagePath, contentType, fileBytes);
            if (uploadError != null) {
                return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(Map.of(KEY_MESSAGE, uploadError));
            }
        } catch (IOException ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(KEY_MESSAGE, "Unable to read uploaded file."));
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(KEY_MESSAGE, "Upload interrupted."));
        }

        String normalizedType = normalizeMaterialType(type);
        String normalizedTheme = normalizeCoverTheme(coverTheme);
        String publicUrl = String.join("/", supabaseUrl, "storage", "v1", "object", "public", bucketName, storagePath);

        StudyResource resource = new StudyResource();
        resource.setTitle(title.trim());
        resource.setAuthorName(authorName.trim());
        resource.setCourseCode(courseCode.trim().toUpperCase());
        resource.setMaterialType(normalizedType);
        resource.setCoverTheme(normalizedTheme);
        resource.setIsOriginalWork(isOriginalWork);
        resource.setCitationText(isOriginalWork ? null : citationText.trim());
        resource.setContentText(isTxt ? new String(fileBytes, StandardCharsets.UTF_8) : null);
        resource.setDescription(normalizedType);
        resource.setFileName(originalName);
        resource.setFileType(ext.toUpperCase());
        resource.setFileSizeBytes(file.getSize());
        resource.setDownloads(0);
        resource.setAverageRating(5.0);
        resource.setRatingCount(0);
        resource.setHelpfulCount(0);
        resource.setNotUsefulCount(0);
        resource.setStoragePath(storagePath);
        resource.setPublicUrl(publicUrl);
        resource.setUploadedBy(uploader);
        resource.setStudyGroup(group);
        resource.setCreatedAt(Instant.now());

        StudyResource saved = resourceRepo.save(resource);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(saved, uploader.getUserid(), null));
    }

    @PostMapping("/{id}/download")
    @Transactional
    public ResponseEntity<?> recordDownload(@PathVariable Long id, Authentication auth) {
        StudyResource resource = resourceRepo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Resource not found."));
        requireResourceAccess(resource, auth);

        resource.setDownloads(resource.getDownloads() + 1);
        StudyResource updated = resourceRepo.save(resource);

        Long currentUserId = resolveCurrentUserId(auth);
        StudyResourceFeedback feedback = currentUserId != null
                ? feedbackRepo.findByResourceIdAndUserId(id, currentUserId).orElse(null)
                : null;
        return ResponseEntity.ok(toDto(updated, currentUserId, feedback));
    }

    @PostMapping("/{id}/feedback")
    @Transactional
    public ResponseEntity<?> submitFeedback(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body,
            Authentication auth
    ) {
        StudyResource resource = resourceRepo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Resource not found."));
        requireResourceAccess(resource, auth);

        User user = userRepo.findByEmailIgnoreCase(auth.getName())
                .orElseThrow(() -> new NoSuchElementException("User not found."));

        StudyResourceFeedback feedback = feedbackRepo.findByResourceIdAndUserId(id, user.getUserid())
                .orElseGet(() -> {
                    StudyResourceFeedback created = new StudyResourceFeedback();
                    created.setResourceId(id);
                    created.setUserId(user.getUserid());
                    return created;
                });

        if (body.containsKey("rating")) {
            Object rawRating = body.get("rating");
            if (rawRating == null) {
                feedback.setRating(null);
            } else {
                int r = Integer.parseInt(String.valueOf(rawRating));
                if (r < 1 || r > 5) {
                    return ResponseEntity.badRequest().body(Map.of(KEY_MESSAGE, "Rating must be between 1 and 5."));
                }
                feedback.setRating(r);
            }
        }

        if (body.containsKey("vote")) {
            Object rawVote = body.get("vote");
            if (rawVote == null || String.valueOf(rawVote).isBlank()) {
                feedback.setVote(null);
            } else {
                String normalizedVote = String.valueOf(rawVote).trim().toUpperCase();
                if (!"HELPFUL".equals(normalizedVote) && !"NOT_USEFUL".equals(normalizedVote)) {
                    return ResponseEntity.badRequest().body(Map.of(KEY_MESSAGE, "Invalid vote value."));
                }
                feedback.setVote(normalizedVote);
            }
        }

        feedback.setUpdatedAt(Instant.now());
        feedbackRepo.save(feedback);

        List<StudyResourceFeedback> allFeedback = feedbackRepo.findAllByResourceId(id);
        int helpful = 0;
        int notUseful = 0;
        int ratingSum = 0;
        int ratingTotal = 0;

        for (StudyResourceFeedback entry : allFeedback) {
            if ("HELPFUL".equals(entry.getVote())) {
                helpful++;
            } else if ("NOT_USEFUL".equals(entry.getVote())) {
                notUseful++;
            }
            if (entry.getRating() != null) {
                ratingSum += entry.getRating();
                ratingTotal++;
            }
        }

        resource.setHelpfulCount(helpful);
        resource.setNotUsefulCount(notUseful);
        resource.setRatingCount(ratingTotal);
        resource.setAverageRating(
                ratingTotal > 0 ? Math.round((ratingSum * 10.0) / ratingTotal) / 10.0 : 5.0
        );

        StudyResource savedResource = resourceRepo.save(resource);
        return ResponseEntity.ok(toDto(savedResource, user.getUserid(), feedback));
    }

    private User requireGroupMember(Long groupId, Authentication auth) {
        StudyGroup group = studyGroupRepo.findById(groupId)
                .orElseThrow(() -> new NoSuchElementException("Study room not found."));
        User user = auth != null && auth.getName() != null
                ? userRepo.findByEmailIgnoreCase(auth.getName())
                    .orElseThrow(() -> new NoSuchElementException("User not found."))
                : null;
        if (user == null
                || !studyGroupMemberRepo.existsByStudyGroup_GroupIdAndUser_Userid(group.getGroupId(), user.getUserid())) {
            throw new AccessDeniedException("Only study room members can access its resources.");
        }
        return user;
    }

    private void requireResourceAccess(StudyResource resource, Authentication auth) {
        StudyGroup group = resource.getStudyGroup();
        if (group != null) {
            requireGroupMember(group.getGroupId(), auth);
        }
    }

    private String validateUploadRequest(
            String title,
            String authorName,
            String courseCode,
            boolean isOriginalWork,
            String citationText,
            boolean agreedToGuidelines,
            MultipartFile file
    ) {
        if (title == null || title.isBlank() || authorName == null || authorName.isBlank() || courseCode == null || courseCode.isBlank()) {
            return "Title, author name, and course code are required.";
        }
        if (!isOriginalWork && (citationText == null || citationText.isBlank())) {
            return "Please cite your sources (including any AI tools used) for non-original work.";
        }
        if (!agreedToGuidelines) {
            return "You must agree to the academic integrity and campus guidelines before publishing.";
        }
        if (file == null || file.isEmpty()) {
            return "Please attach a PDF or TXT file.";
        }
        String lowerName = (file.getOriginalFilename() != null ? file.getOriginalFilename() : "").toLowerCase();
        if (!lowerName.endsWith(".pdf") && !lowerName.endsWith(".txt")) {
            return "Only .pdf and .txt files are supported.";
        }
        boolean isTxt = lowerName.endsWith(".txt");
        long maxBytes = isTxt ? MAX_TXT_BYTES : MAX_PDF_BYTES;
        if (file.getSize() > maxBytes) {
            return "File exceeds the " + (isTxt ? "2 MB" : "20 MB") + " limit.";
        }
        return null;
    }

    private String pushToSupabaseStorage(String storagePath, String contentType, byte[] data)
            throws IOException, InterruptedException {
        String uploadEndpoint = String.join("/", supabaseUrl, "storage", "v1", "object", bucketName, storagePath);
        HttpRequest storageReq = HttpRequest.newBuilder()
                .uri(URI.create(uploadEndpoint))
                .header("Authorization", "Bearer " + supabaseServiceKey)
                .header("apikey", supabaseServiceKey)
                .header("Content-Type", contentType)
                .POST(HttpRequest.BodyPublishers.ofByteArray(data))
                .build();

        HttpResponse<String> storageRes = httpClient.send(storageReq, HttpResponse.BodyHandlers.ofString());
        if (storageRes.statusCode() < 200 || storageRes.statusCode() >= 300) {
            return "Supabase storage upload failed: " + storageRes.body();
        }
        return null;
    }

    private String normalizeMaterialType(String type) {
        if (type == null) return "REVIEWER";
        String upper = type.trim().toUpperCase();
        return ALLOWED_TYPES.contains(upper) ? upper : "REVIEWER";
    }

    private String normalizeCoverTheme(String theme) {
        if (theme == null) return "parchment";
        String lower = theme.trim().toLowerCase();
        return ALLOWED_THEMES.contains(lower) ? lower : "parchment";
    }

    private Long resolveCurrentUserId(Authentication auth) {
        if (auth == null || auth.getName() == null) {
            return null;
        }
        return userRepo.findByEmailIgnoreCase(auth.getName())
                .map(User::getUserid)
                .orElse(null);
    }

    private Map<String, Object> toDto(StudyResource r, Long currentUserId, StudyResourceFeedback feedback) {
        User u = r.getUploadedBy();
        Long uploaderId = u != null ? u.getUserid() : null;
        String resolvedAuthor = r.getAuthorName();

        if ((resolvedAuthor == null || resolvedAuthor.isBlank()) && u != null) {
            resolvedAuthor = studentRepo.findById(u.getUserid())
                    .map(Student::getDisplayName)
                    .filter(name -> name != null && !name.isBlank())
                    .orElse(u.getEmail());
        }
        if (resolvedAuthor == null || resolvedAuthor.isBlank()) {
            resolvedAuthor = "Campus Scholar";
        }

        String resolvedType = r.getMaterialType() != null && !r.getMaterialType().isBlank()
                ? r.getMaterialType().toUpperCase()
                : "REVIEWER";

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", r.getResourceId());
        map.put("courseCode", r.getCourseCode());
        map.put("university", "CIT UNIVERSITY");
        map.put("type", resolvedType);
        map.put("format", r.getFileType());
        map.put("title", r.getTitle());
        map.put("author", resolvedAuthor);
        map.put("coverTheme", normalizeCoverTheme(r.getCoverTheme()));
        map.put("isOriginalWork", r.getIsOriginalWork());
        map.put("citationText", r.getCitationText());
        map.put("contentText", r.getContentText());
        map.put("isMine", currentUserId != null && currentUserId.equals(uploaderId));
        map.put("rating", r.getAverageRating());
        map.put("ratingCount", r.getRatingCount());
        map.put("helpfulCount", r.getHelpfulCount());
        map.put("notUsefulCount", r.getNotUsefulCount());
        map.put("userRating", feedback != null ? feedback.getRating() : null);
        map.put("userVote", feedback != null ? feedback.getVote() : null);
        map.put("downloads", r.getDownloads());
        map.put("fileName", r.getFileName());
        map.put("fileUrl", r.getPublicUrl());
        return map;
    }
}