package com.csit321g3.agenda.eduverse.controller;

import com.csit321g3.agenda.eduverse.entity.Student;
import com.csit321g3.agenda.eduverse.entity.StudyResource;
import com.csit321g3.agenda.eduverse.entity.User;
import com.csit321g3.agenda.eduverse.repository.StudentRepository;
import com.csit321g3.agenda.eduverse.repository.StudyResourceRepository;
import com.csit321g3.agenda.eduverse.repository.UserRepository;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/resources")
public class StudyResourceController {

    private static final long MAX_PDF_BYTES = 20L * 1024L * 1024L;
    private static final long MAX_TXT_BYTES = 2L * 1024L * 1024L;

    private final StudyResourceRepository resourceRepo;
    private final UserRepository userRepo;
    private final StudentRepository studentRepo;
    private final HttpClient httpClient = HttpClient.newHttpClient();

    @Value("${supabase.url}")
    private String supabaseUrl;

    @Value("${supabase.service-key}")
    private String supabaseServiceKey;

    @Value("${supabase.storage.bucket:study-resources}")
    private String bucketName;

    public StudyResourceController(
            StudyResourceRepository resourceRepo,
            UserRepository userRepo,
            StudentRepository studentRepo
    ) {
        this.resourceRepo = resourceRepo;
        this.userRepo = userRepo;
        this.studentRepo = studentRepo;
    }

    @GetMapping
        public List<Map<String, Object>> listResources(Authentication auth) {
        Long currentUserId = resolveCurrentUserId(auth);
        return resourceRepo.findAllByOrderByCreatedAtDesc().stream()
                .map(r -> toDto(r, currentUserId))
                .toList();
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Transactional
    public ResponseEntity<?> uploadResource(
            @RequestParam("title") String title,
            @RequestParam("courseCode") String courseCode,
            @RequestParam(value = "type", required = false, defaultValue = "REVIEWER") String type,
            @RequestParam(value = "description", required = false) String description,
            @RequestPart("file") MultipartFile file,
            Authentication auth
    ) {
        if (title == null || title.isBlank() || courseCode == null || courseCode.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Title and course code are required."));
        }

        if (file == null || file.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Please attach a PDF or TXT file."));
        }

        String originalName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "document";
        String lowerName = originalName.toLowerCase();
        if (!lowerName.endsWith(".pdf") && !lowerName.endsWith(".txt")) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Only .pdf and .txt files are supported."));
        }

        boolean isTxt = lowerName.endsWith(".txt");
        long maxBytes = isTxt ? MAX_TXT_BYTES : MAX_PDF_BYTES;
        if (file.getSize() > maxBytes) {
            String limitLabel = isTxt ? "2 MB" : "20 MB";
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "File exceeds the " + limitLabel + " limit."));
        }

        User uploader = userRepo.findByEmailIgnoreCase(auth.getName())
                .orElseThrow(() -> new NoSuchElementException("User not found."));

        try {
            String ext = isTxt ? "txt" : "pdf";
            String contentType = isTxt ? "text/plain" : "application/pdf";
            String storagePath = uploader.getUserid() + "/" + UUID.randomUUID() + "." + ext;

            String uploadEndpoint = supabaseUrl + "/storage/v1/object/" + bucketName + "/" + storagePath;
            HttpRequest storageReq = HttpRequest.newBuilder()
                    .uri(URI.create(uploadEndpoint))
                    .header("Authorization", "Bearer " + supabaseServiceKey)
                    .header("apikey", supabaseServiceKey)
                    .header("Content-Type", contentType)
                    .POST(HttpRequest.BodyPublishers.ofByteArray(file.getBytes()))
                    .build();

            HttpResponse<String> storageRes = httpClient.send(storageReq, HttpResponse.BodyHandlers.ofString());
            if (storageRes.statusCode() < 200 || storageRes.statusCode() >= 300) {
                return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                        .body(Map.of("message", "Supabase storage upload failed: " + storageRes.body()));
            }

            String publicUrl = supabaseUrl + "/storage/v1/object/public/" + bucketName + "/" + storagePath;
            String normalizedType = (type != null && !type.isBlank())
                    ? type.trim().toUpperCase()
                    : "REVIEWER";

            StudyResource resource = new StudyResource();
            resource.setTitle(title.trim());
            resource.setCourseCode(courseCode.trim().toUpperCase());
            resource.setDescription(
                    (description != null && !description.isBlank()) ? description.trim() : normalizedType
            );
            resource.setFileName(originalName);
            resource.setFileType(ext.toUpperCase());
            resource.setFileSizeBytes(file.getSize());
            resource.setDownloads(0);
            resource.setStoragePath(storagePath);
            resource.setPublicUrl(publicUrl);
            resource.setUploadedBy(uploader);
            resource.setCreatedAt(Instant.now());

            StudyResource saved = resourceRepo.save(resource);
            return ResponseEntity.status(HttpStatus.CREATED).body(toDto(saved, uploader.getUserid()));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Unable to upload resource."));
        }
    }

    @PostMapping("/{id}/download")
    @Transactional
    public ResponseEntity<?> recordDownload(@PathVariable Long id, Authentication auth) {
        StudyResource resource = resourceRepo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Resource not found."));

        resource.setDownloads(resource.getDownloads() + 1);
        StudyResource updated = resourceRepo.save(resource);

        Long currentUserId = resolveCurrentUserId(auth);
        return ResponseEntity.ok(toDto(updated, currentUserId));
    }

    private Long resolveCurrentUserId(Authentication auth) {
        if (auth == null || auth.getName() == null) {
            return null;
        }
        return userRepo.findByEmailIgnoreCase(auth.getName())
                .map(User::getUserid)
                .orElse(null);
    }

    private Map<String, Object> toDto(StudyResource r, Long currentUserId) {
        User u = r.getUploadedBy();
        String authorName = "Campus Scholar";
        Long uploaderId = null;

        if (u != null) {
            uploaderId = u.getUserid();
            authorName = studentRepo.findById(u.getUserid())
                    .map(Student::getDisplayName)
                    .filter(name -> name != null && !name.isBlank())
                    .orElse(u.getEmail());
        }

        String resolvedType = (r.getDescription() != null && !r.getDescription().isBlank())
                ? r.getDescription().toUpperCase()
                : "STUDY NOTES";

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", r.getResourceId());
        map.put("courseCode", r.getCourseCode());
        map.put("university", "CIT UNIVERSITY");
        map.put("type", resolvedType);
        map.put("format", r.getFileType());
        map.put("title", r.getTitle());
        map.put("author", authorName);
        map.put("isMine", currentUserId != null && currentUserId.equals(uploaderId));
        map.put("rating", 5.0);
        map.put("downloads", r.getDownloads());
        map.put("fileName", r.getFileName());
        map.put("fileUrl", r.getPublicUrl());
        return map;
    }
}