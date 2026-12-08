package com.jnotifier.payload.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public class BulkFreelanceJobRequest {

    @NotEmpty(message = "Freelance jobs list cannot be empty.")
    @Size(max = 25, message = "You can create at most 25 freelance jobs at a time.")
    @Valid
    private List<FreelanceJobRequest> freelanceJobs;

    public BulkFreelanceJobRequest() {
    }

    public BulkFreelanceJobRequest(List<FreelanceJobRequest> freelanceJobs) {
        this.freelanceJobs = freelanceJobs;
    }

    public List<FreelanceJobRequest> getFreelanceJobs() {
        return freelanceJobs;
    }

    public void setFreelanceJobs(List<FreelanceJobRequest> freelanceJobs) {
        this.freelanceJobs = freelanceJobs;
    }
}
