package com.jnotifier.payload.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class FeedbackRequest {

    public static final String FEEDBACK_REGEX = "^[A-Za-z0-9\\s().,/_#$\\u20B9@'\"+*\\-]+$";

    @NotBlank(message = "Feedback is required.")
    @Size(max = 512, message = "Feedback cannot exceed 512 characters.")
    @Pattern(
            regexp = FEEDBACK_REGEX,
            message = "Only letters, numbers, spaces, and () . , / - _ # $ ₹ @ ' \" + * are allowed in feedback."
    )
    private String message;

    public FeedbackRequest() {
    }

    public FeedbackRequest(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
