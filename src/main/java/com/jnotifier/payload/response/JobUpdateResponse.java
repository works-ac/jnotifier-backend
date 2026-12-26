package com.jnotifier.payload.response;

import java.time.LocalDateTime;

public class JobUpdateResponse {
    private Long id;
    private String content;
    private LocalDateTime createdAt;
    private Boolean isActive;

    public JobUpdateResponse() {
    }

    public JobUpdateResponse(Long id, String content, LocalDateTime createdAt, Boolean isActive) {
        this.id = id;
        this.content = content;
        this.createdAt = createdAt;
        this.isActive = isActive;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
}
