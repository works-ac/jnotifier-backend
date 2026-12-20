package com.jnotifier.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "freelance_jobs", indexes = {@Index(name = "idx_freelance_jobs_flags", columnList = "is_active, is_deleted")})
public class FreelanceJob extends BaseEntity {

    @NotBlank(message = "Job title is required.")
    @Size(max = 100, message = "Job title cannot exceed 100 characters.")
    @Column(name = "title", columnDefinition = "VARCHAR(100)", nullable = false)
    private String title;

    @NotBlank(message = "Job description is required.")
    @Size(max = 2000, message = "Job description cannot exceed 2000 characters.")
    @Column(name = "description", columnDefinition = "TEXT", nullable = false)
    private String description;

    @Column(name = "tags", columnDefinition = "TEXT")
    private String tags;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "is_deleted")
    private Boolean isDeleted = false;

    public FreelanceJob() {
    }

    public FreelanceJob(String title, String description) {
        this.title = title;
        this.description = description;
    }

    public FreelanceJob(String title, String description, String tags) {
        this.title = title;
        this.description = description;
        this.tags = tags;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Boolean getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Boolean isDeleted) {
        this.isDeleted = isDeleted;
    }
}
