package com.jnotifier.payload.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class FreelanceJobRequest {

    public static final String TITLE_REGEX = "^[A-Za-z0-9/(),&.\\s-]+$";
    public static final String TAGS_REGEX = "^[A-Za-z0-9\\s,/-]+$";

    @NotBlank(message = "Job title is required.")
    @Size(max = 100, message = "Job title cannot exceed 100 characters.")
    @Pattern(regexp = TITLE_REGEX, message = "Job title can only contain letters, numbers, spaces, and / ( ) , & . - characters.")
    private String title;

    @NotBlank(message = "Job description is required.")
    @Size(max = 2000, message = "Job description cannot exceed 2000 characters.")
    private String description;

    private String tags;

    public FreelanceJobRequest() {
    }

    public FreelanceJobRequest(String title, String description) {
        this.title = title;
        this.description = description;
    }

    public FreelanceJobRequest(String title, String description, String tags) {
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
}
