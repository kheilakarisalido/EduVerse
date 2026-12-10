package com.csit321g3.agenda.eduverse.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "study_resource")
public class StudyResource {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "resource_id")
    private Long resourceId;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(name = "author_name", length = 160)
    private String authorName;

    @Column(name = "course_code", nullable = false, length = 32)
    private String courseCode;

    @Column(name = "material_type", nullable = false, length = 40)
    private String materialType = "REVIEWER";

    @Column(name = "cover_theme", nullable = false, length = 32)
    private String coverTheme = "parchment";

    @Column(name = "is_original_work", nullable = false)
    private Boolean isOriginalWork = true;

    @Column(name = "citation_text", columnDefinition = "text")
    private String citationText;

    @Column(name = "content_text", columnDefinition = "text")
    private String contentText;

    @Column(columnDefinition = "text")
    private String description;

    @Column(name = "file_name", nullable = false, length = 255)
    private String fileName;

    @Column(name = "file_type", nullable = false, length = 20)
    private String fileType;

    @Column(name = "file_size_bytes", nullable = false)
    private Long fileSizeBytes = 0L;

    @Column(nullable = false)
    private Integer downloads = 0;

    @Column(name = "average_rating", nullable = false)
    private Double averageRating = 5.0;

    @Column(name = "rating_count", nullable = false)
    private Integer ratingCount = 0;

    @Column(name = "helpful_count", nullable = false)
    private Integer helpfulCount = 0;

    @Column(name = "not_useful_count", nullable = false)
    private Integer notUsefulCount = 0;

    @Column(name = "storage_path", nullable = false, columnDefinition = "text")
    private String storagePath;

    @Column(name = "public_url", nullable = false, columnDefinition = "text")
    private String publicUrl;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "uploaded_by", nullable = false)
    private User uploadedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_id")
    private StudyGroup studyGroup;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public Long getResourceId() { return resourceId; }
    public void setResourceId(Long resourceId) { this.resourceId = resourceId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }
    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }
    public String getMaterialType() { return materialType; }
    public void setMaterialType(String materialType) { this.materialType = materialType; }
    public String getCoverTheme() { return coverTheme; }
    public void setCoverTheme(String coverTheme) { this.coverTheme = coverTheme; }
    public Boolean getIsOriginalWork() { return Boolean.TRUE.equals(isOriginalWork); }
    public void setIsOriginalWork(Boolean isOriginalWork) { this.isOriginalWork = Boolean.TRUE.equals(isOriginalWork); }
    public String getCitationText() { return citationText; }
    public void setCitationText(String citationText) { this.citationText = citationText; }
    public String getContentText() { return contentText; }
    public void setContentText(String contentText) { this.contentText = contentText; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public String getFileType() { return fileType; }
    public void setFileType(String fileType) { this.fileType = fileType; }
    public Long getFileSizeBytes() { return fileSizeBytes; }
    public void setFileSizeBytes(Long fileSizeBytes) { this.fileSizeBytes = fileSizeBytes; }
    public Integer getDownloads() { return downloads != null ? downloads : 0; }
    public void setDownloads(Integer downloads) { this.downloads = downloads != null ? downloads : 0; }
    public Double getAverageRating() { return averageRating != null ? averageRating : 5.0; }
    public void setAverageRating(Double averageRating) { this.averageRating = averageRating != null ? averageRating : 5.0; }
    public Integer getRatingCount() { return ratingCount != null ? ratingCount : 0; }
    public void setRatingCount(Integer ratingCount) { this.ratingCount = ratingCount != null ? ratingCount : 0; }
    public Integer getHelpfulCount() { return helpfulCount != null ? helpfulCount : 0; }
    public void setHelpfulCount(Integer helpfulCount) { this.helpfulCount = helpfulCount != null ? helpfulCount : 0; }
    public Integer getNotUsefulCount() { return notUsefulCount != null ? notUsefulCount : 0; }
    public void setNotUsefulCount(Integer notUsefulCount) { this.notUsefulCount = notUsefulCount != null ? notUsefulCount : 0; }
    public String getStoragePath() { return storagePath; }
    public void setStoragePath(String storagePath) { this.storagePath = storagePath; }
    public String getPublicUrl() { return publicUrl; }
    public void setPublicUrl(String publicUrl) { this.publicUrl = publicUrl; }
    public User getUploadedBy() { return uploadedBy; }
    public void setUploadedBy(User uploadedBy) { this.uploadedBy = uploadedBy; }
    public StudyGroup getStudyGroup() { return studyGroup; }
    public void setStudyGroup(StudyGroup studyGroup) { this.studyGroup = studyGroup; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}