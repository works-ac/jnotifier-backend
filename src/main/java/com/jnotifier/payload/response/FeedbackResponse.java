package com.jnotifier.payload.response;

import java.time.LocalDateTime;

public class FeedbackResponse {
    private Long id;
    private String message;
    private String userRole;
    private String submittedBy;
    private String email;
    private boolean abusive;
    private LocalDateTime createdAt;

    public FeedbackResponse() {
    }

    public FeedbackResponse(Long id, String message, String userRole, String submittedBy, String email, boolean abusive, LocalDateTime createdAt) {
        this.id = id;
        this.message = message;
        this.userRole = userRole;
        this.submittedBy = submittedBy;
        this.email = email;
        this.abusive = abusive;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getUserRole() {
        return userRole;
    }

    public void setUserRole(String userRole) {
        this.userRole = userRole;
    }

    public String getSubmittedBy() {
        return submittedBy;
    }

    public void setSubmittedBy(String submittedBy) {
        this.submittedBy = submittedBy;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public boolean isAbusive() {
        return abusive;
    }

    public void setAbusive(boolean abusive) {
        this.abusive = abusive;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
