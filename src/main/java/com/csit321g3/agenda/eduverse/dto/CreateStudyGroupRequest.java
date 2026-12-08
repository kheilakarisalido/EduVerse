package com.csit321g3.agenda.eduverse.dto;

public class CreateStudyGroupRequest {
    private String code;
    private String title;
    private String tagline;
    private String visibility;
    private String variant;
    private String joinPolicy;

    public String getJoinPolicy() { return joinPolicy; }
    public void setJoinPolicy(String joinPolicy) { this.joinPolicy = joinPolicy; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getTagline() { return tagline; }
    public void setTagline(String tagline) { this.tagline = tagline; }

    public String getVisibility() { return visibility; }
    public void setVisibility(String visibility) { this.visibility = visibility; }

    public String getVariant() { return variant; }
    public void setVariant(String variant) { this.variant = variant; }
}