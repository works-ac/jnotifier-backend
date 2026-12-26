package com.jnotifier.payload.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public class BulkFreelanceJobRequest {

    public static final int DEFAULT_EXCEL_FILE_SIZE_MB = 5;
    public static final int MAX_EXCEL_FILE_SIZE_MB_CAP = 6;

    public static int resolveEffectiveMaxExcelSizeMb(int configuredMb) {
        if (configuredMb <= 0) {
            return DEFAULT_EXCEL_FILE_SIZE_MB;
        }
        return Math.min(MAX_EXCEL_FILE_SIZE_MB_CAP, configuredMb);
    }

    @NotEmpty(message = "Freelance jobs list cannot be empty.")
    @Size(max = 25, message = "You can create at most 25 freelance jobs at a time.")
    @Valid
    private List<BulkFreelanceJobItem> freelanceJobs;

    @NotBlank(message = "Captcha ID is required.")
    private String captchaId;

    @NotBlank(message = "Captcha is required.")
    private String captcha;

    public BulkFreelanceJobRequest() {
    }

    public BulkFreelanceJobRequest(List<BulkFreelanceJobItem> freelanceJobs, String captchaId, String captcha) {
        this.freelanceJobs = freelanceJobs;
        this.captchaId = captchaId;
        this.captcha = captcha;
    }

    public List<BulkFreelanceJobItem> getFreelanceJobs() {
        return freelanceJobs;
    }

    public void setFreelanceJobs(List<BulkFreelanceJobItem> freelanceJobs) {
        this.freelanceJobs = freelanceJobs;
    }

    public String getCaptchaId() {
        return captchaId;
    }

    public void setCaptchaId(String captchaId) {
        this.captchaId = captchaId;
    }

    public String getCaptcha() {
        return captcha;
    }

    public void setCaptcha(String captcha) {
        this.captcha = captcha;
    }

    public static class BulkFreelanceJobItem {

        @NotBlank(message = "Job title is required.")
        @Size(min = 5, max = 100, message = "Job title must be between 5 and 100 characters.")
        @Pattern(regexp = FreelanceJobRequest.TITLE_REGEX, message = "Job title can only contain letters, numbers, spaces, and / ( ) , & . - characters.")
        private String title;

        private String tags;

        public BulkFreelanceJobItem() {
        }

        public BulkFreelanceJobItem(String title, String tags) {
            this.title = title;
            this.tags = tags;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getTags() {
            return tags;
        }

        public void setTags(String tags) {
            this.tags = tags;
        }
    }
}
