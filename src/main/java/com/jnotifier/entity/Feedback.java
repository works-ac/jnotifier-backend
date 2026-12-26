package com.jnotifier.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "feedbacks")
public class Feedback extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;

    @Column(name = "user_role", length = 30, nullable = false)
    private String userRole;

    @NotBlank(message = "Feedback is required.")
    @Size(max = 512, message = "Feedback cannot exceed 512 characters.")
    @Column(name = "message", length = 512, nullable = false)
    private String message;

    @Column(name = "is_abusive", nullable = false, columnDefinition = "boolean not null default false")
    private boolean abusive = false;

    public Feedback() {
    }

    public Feedback(User user, String userRole, String message) {
        this.user = user;
        this.userRole = userRole;
        this.message = message;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getUserRole() {
        return userRole;
    }

    public void setUserRole(String userRole) {
        this.userRole = userRole;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isAbusive() {
        return abusive;
    }

    public void setAbusive(boolean abusive) {
        this.abusive = abusive;
    }
}
