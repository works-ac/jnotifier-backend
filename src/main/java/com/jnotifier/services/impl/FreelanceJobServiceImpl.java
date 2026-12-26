package com.jnotifier.services.impl;

import com.jnotifier.entity.FreelanceJob;
import com.jnotifier.exception.GenericException;
import com.jnotifier.helpers.EditLockHelper;
import com.jnotifier.helpers.JobValidationHelper;
import com.jnotifier.payload.pojo.FreelanceJobPublicPojo;
import com.jnotifier.payload.request.BulkFreelanceJobRequest;
import com.jnotifier.payload.request.FreelanceJobRequest;
import com.jnotifier.payload.response.ApiResponse;
import com.jnotifier.payload.response.PaginatedResponse;
import com.jnotifier.payload.response.ServiceReply;
import com.jnotifier.repository.FreelanceJobRepository;
import com.jnotifier.services.IFreelanceJobService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class FreelanceJobServiceImpl implements IFreelanceJobService {

    private static final int MAX_BULK_JOBS = 25;
    private static final Pattern TITLE_PATTERN = Pattern.compile(FreelanceJobRequest.TITLE_REGEX);
    private static final Pattern TAGS_PATTERN = Pattern.compile(FreelanceJobRequest.TAGS_REGEX);

    @Autowired
    private FreelanceJobRepository freelanceJobRepository;

    @Autowired
    private EditLockHelper editLockHelper = new EditLockHelper();

    private NormalizedFields validateAndNormalize(
            FreelanceJobRequest request,
            int minTitleLength,
            int minDescriptionLength,
            String errorPrefix) {
        if (request == null) {
            throw new GenericException(ApiResponse.error("INVALID_REQUEST", errorPrefix + "Freelance job request is required."));
        }

        String title = request.getTitle() != null ? request.getTitle().trim() : "";
        if (title.isEmpty()) {
            throw new GenericException(ApiResponse.error("INVALID_TITLE", errorPrefix + "Job title is required."));
        }
        if (title.length() < minTitleLength) {
            throw new GenericException(ApiResponse.error("INVALID_TITLE",
                    errorPrefix + "Job title must be at least " + minTitleLength + " characters."));
        }
        if (title.length() > 100) {
            throw new GenericException(ApiResponse.error("INVALID_TITLE", errorPrefix + "Job title cannot exceed 100 characters."));
        }
        if (!TITLE_PATTERN.matcher(title).matches()) {
            throw new GenericException(ApiResponse.error("INVALID_TITLE",
                    errorPrefix + "Job title can only contain letters, numbers, spaces, and / ( ) , & . - characters."));
        }

        String description = request.getDescription() != null ? request.getDescription().trim() : "";
        if (description.isEmpty()) {
            throw new GenericException(ApiResponse.error("INVALID_DESCRIPTION", errorPrefix + "Job description is required."));
        }
        if (description.length() < minDescriptionLength) {
            throw new GenericException(ApiResponse.error("INVALID_DESCRIPTION",
                    errorPrefix + "Job description must be at least " + minDescriptionLength + " characters."));
        }
        if (description.length() > 2000) {
            throw new GenericException(ApiResponse.error("INVALID_DESCRIPTION", errorPrefix + "Job description cannot exceed 2000 characters."));
        }

        String normalizedTags = null;
        if (request.getTags() != null && !request.getTags().trim().isEmpty()) {
            String rawTags = request.getTags().trim();
            if (!TAGS_PATTERN.matcher(rawTags).matches()) {
                throw new GenericException(ApiResponse.error("INVALID_TAGS",
                        errorPrefix + "Invalid tags. Only numbers, alphabets, spaces, dash (-), and forward slash (/) are allowed."));
            }
            normalizedTags = Arrays.stream(rawTags.split(","))
                    .map(String::trim)
                    .filter(tag -> !tag.isEmpty())
                    .collect(Collectors.joining(","));
            if (normalizedTags.isEmpty()) {
                normalizedTags = null;
            }
        }

        return new NormalizedFields(title, description, normalizedTags);
    }

    @Override
    @Transactional
    public ServiceReply createFreelanceJob(FreelanceJobRequest request) {
        NormalizedFields normalized = validateAndNormalize(request, 1, 1, "");

        FreelanceJob job = new FreelanceJob(normalized.title(), normalized.description(), normalized.tags());
        job.setIsActive(true);
        job.setIsDeleted(false);

        FreelanceJob saved = freelanceJobRepository.save(job);

        Map<String, Object> map = new HashMap<>();
        map.put("message", "Freelance job created successfully.");
        map.put("freelanceJob", saved);

        return new ServiceReply().build(HttpStatusCode.valueOf(201), map);
    }

    @Override
    @Transactional
    public ServiceReply createBulkFreelanceJobs(List<FreelanceJobRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            throw new GenericException(ApiResponse.error("EMPTY_REQUEST", "Freelance jobs list cannot be empty."));
        }
        if (requests.size() > MAX_BULK_JOBS) {
            throw new GenericException(ApiResponse.error("EXCEEDS_MAX_LIMIT",
                    "You can create at most " + MAX_BULK_JOBS + " freelance jobs at a time."));
        }

        List<FreelanceJob> jobsToSave = new ArrayList<>();
        for (int i = 0; i < requests.size(); i++) {
            String prefix = "Row " + (i + 1) + ": ";
            NormalizedFields normalized = validateAndNormalize(requests.get(i), 5, 10, prefix);
            FreelanceJob job = new FreelanceJob(normalized.title(), normalized.description(), normalized.tags());
            job.setIsActive(true);
            job.setIsDeleted(false);
            jobsToSave.add(job);
        }

        List<FreelanceJob> saved = freelanceJobRepository.saveAll(jobsToSave);

        Map<String, Object> map = new HashMap<>();
        map.put("message", saved.size() + " freelance jobs created successfully.");
        map.put("freelanceJobs", saved);

        return new ServiceReply().build(HttpStatusCode.valueOf(201), map);
    }

    @Override
    @Transactional
    public ServiceReply createBulkFreelanceJobsWithFiles(
            List<BulkFreelanceJobRequest.BulkFreelanceJobItem> items,
            List<MultipartFile> descriptionFiles) throws IOException {
        if (items == null || items.isEmpty()) {
            throw new GenericException(ApiResponse.error("EMPTY_REQUEST", "Freelance jobs list cannot be empty."));
        }
        if (items.size() > MAX_BULK_JOBS) {
            throw new GenericException(ApiResponse.error("EXCEEDS_MAX_LIMIT",
                    "You can create at most " + MAX_BULK_JOBS + " freelance jobs at a time."));
        }
        if (descriptionFiles == null || descriptionFiles.size() != items.size()) {
            throw new GenericException(ApiResponse.error("INVALID_FILES_COUNT",
                    "Please upload exactly " + items.size() + " Markdown (.md) job description file(s) matching the jobs."));
        }

        List<FreelanceJob> jobsToSave = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            String prefix = "Row " + (i + 1) + ": ";
            BulkFreelanceJobRequest.BulkFreelanceJobItem item = items.get(i);
            MultipartFile mdFile = descriptionFiles.get(i);

            if (mdFile == null || mdFile.isEmpty()) {
                throw new GenericException(ApiResponse.error("INVALID_FILE", prefix + "Markdown (.md) job description file is required."));
            }

            String description = JobValidationHelper.extractAndValidateMarkdown(mdFile);
            FreelanceJobRequest tempRequest = new FreelanceJobRequest(item.getTitle(), description, item.getTags());
            NormalizedFields normalized = validateAndNormalize(tempRequest, 5, 10, prefix);

            FreelanceJob job = new FreelanceJob(normalized.title(), normalized.description(), normalized.tags());
            job.setIsActive(true);
            job.setIsDeleted(false);
            jobsToSave.add(job);
        }

        List<FreelanceJob> saved = freelanceJobRepository.saveAll(jobsToSave);

        Map<String, Object> map = new HashMap<>();
        map.put("message", saved.size() + " freelance jobs created successfully.");
        map.put("freelanceJobs", saved);

        return new ServiceReply().build(HttpStatusCode.valueOf(201), map);
    }

    @Override
    @Transactional
    public ServiceReply updateFreelanceJob(Long id, FreelanceJobRequest request) {
        FreelanceJob job = freelanceJobRepository.findById(id)
                .orElseThrow(() -> new GenericException(ApiResponse.error("RESOURCE_NOT_FOUND", "Freelance job not found with id: " + id)));

        if (Boolean.TRUE.equals(job.getIsDeleted())) {
            throw new GenericException(ApiResponse.error("INVALID_REQUEST", "Deleted freelance job cannot be updated."));
        }

        editLockHelper.validateEditable(job.getCreatedAt(), "Freelance job");

        NormalizedFields normalized = validateAndNormalize(request, 1, 1, "");
        job.setTitle(normalized.title());
        job.setDescription(normalized.description());
        job.setTags(normalized.tags());

        FreelanceJob updated = freelanceJobRepository.save(job);

        Map<String, Object> map = new HashMap<>();
        map.put("message", "Freelance job updated successfully.");
        map.put("freelanceJob", updated);

        return new ServiceReply().build(HttpStatusCode.valueOf(200), map);
    }

    @Override
    @Transactional(readOnly = true)
    public ServiceReply listAdminFreelanceJobs(String createdBy, Pageable pageable) {
        Page<FreelanceJob> jobs = freelanceJobRepository.findAllAdminFreelanceJobs(createdBy, pageable);
        Map<String, Object> map = new HashMap<>();
        map.put("message", "Freelance jobs fetched successfully.");
        map.put("list", new PaginatedResponse<>(jobs));
        return new ServiceReply().build(HttpStatusCode.valueOf(200), map);
    }

    @Override
    @Transactional
    public ServiceReply toggleFreelanceJobStatus(Long id, boolean isActive) {
        FreelanceJob job = freelanceJobRepository.findById(id)
                .orElseThrow(() -> new GenericException(ApiResponse.error("RESOURCE_NOT_FOUND", "Freelance job not found with id: " + id)));

        job.setIsActive(isActive);
        freelanceJobRepository.save(job);

        Map<String, Object> map = new HashMap<>();
        map.put("message", isActive ? "Freelance job marked as active." : "Freelance job marked as archived.");
        return new ServiceReply().build(HttpStatusCode.valueOf(200), map);
    }

    @Override
    @Transactional
    public ServiceReply deleteFreelanceJob(Long id) {
        FreelanceJob job = freelanceJobRepository.findById(id)
                .orElseThrow(() -> new GenericException(ApiResponse.error("RESOURCE_NOT_FOUND", "Freelance job not found with id: " + id)));

        job.setIsDeleted(true);
        freelanceJobRepository.save(job);

        return new ServiceReply().build(HttpStatusCode.valueOf(204));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<FreelanceJobPublicPojo> findAllActivePublicFreelanceJobs(Pageable pageable) {
        return freelanceJobRepository.findAllActivePublicFreelanceJobs(pageable);
    }

    private record NormalizedFields(String title, String description, String tags) {
    }
}
