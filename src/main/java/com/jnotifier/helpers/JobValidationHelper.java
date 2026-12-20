package com.jnotifier.helpers;

import com.jnotifier.exception.GenericException;
import com.jnotifier.payload.request.ApplicationRequest;
import com.jnotifier.payload.response.ApiResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * Shared validation and file-processing rules for converting or creating job applications.
 * Mirrors the frontend AddJobModal / ConvertNoticeToJobModal validation rules.
 */
public final class JobValidationHelper {

    public static final long MAX_MARKDOWN_SIZE_BYTES = 5L * 1024 * 1024;
    public static final long MAX_PDF_SIZE_BYTES = 50L * 1024 * 1024;
    public static final int DEFAULT_JOB_START_DATE_MAX_PAST_DAYS = 10;

    private JobValidationHelper() {
    }

    /**
     * Checks whether the given application start date is older than {@code maxPastDays} before today.
     */
    public static boolean isStartDateTooOld(LocalDate startDate, int maxPastDays) {
        LocalDate today = LocalDate.now();
        LocalDate pastCurrentDate = today.minusDays(maxPastDays);
        return startDate.isBefore(today) && startDate.isBefore(pastCurrentDate);
    }

    public static void validateAndNormalizeRequest(ApplicationRequest request) {
        validateAndNormalizeRequest(request, DEFAULT_JOB_START_DATE_MAX_PAST_DAYS);
    }

    public static void validateAndNormalizeRequest(ApplicationRequest request, int maxPastDays) {
        if (request == null) {
            throw new GenericException(ApiResponse.error("INVALID_REQUEST", "Job application request is required."));
        }

        String title = request.getTitle() != null ? request.getTitle().trim() : "";
        if (title.isEmpty()) {
            throw new GenericException(ApiResponse.error("INVALID_TITLE", "Job application title is required."));
        }
        if (title.length() > 100) {
            throw new GenericException(ApiResponse.error("INVALID_TITLE", "Job application title is too long."));
        }
        request.setTitle(title);

        LocalDate startDate = request.getApplicationStartDate();
        LocalDate endDate = request.getApplicationEndDate();
        if (startDate == null) {
            throw new GenericException(ApiResponse.error("INVALID_APPLICATION_START_DATE", "Application start date is required."));
        }
        if (endDate == null) {
            throw new GenericException(ApiResponse.error("INVALID_APPLICATION_END_DATE", "Application end date is required."));
        }

        if (isStartDateTooOld(startDate, maxPastDays)) {
            throw new GenericException(ApiResponse.error("INVALID_APPLICATION_START_DATE",
                    "You're not allowed to create jobs with application start date older than " + maxPastDays + " days from today."));
        }
        if (endDate.isBefore(startDate)) {
            throw new GenericException(ApiResponse.error("INVALID_APPLICATION_END_DATE",
                    "Application end date cannot be before the application start date."));
        }

        if (request.getAdvNo() != null) {
            String trimmedAdvNo = request.getAdvNo().trim();
            if (trimmedAdvNo.length() > 100) {
                throw new GenericException(ApiResponse.error("INVALID_ADV_NO", "Advertisement number is too long."));
            }
            request.setAdvNo(trimmedAdvNo.isEmpty() ? null : trimmedAdvNo);
        }

        String applyLink = request.getApplyLink() != null ? request.getApplyLink().trim() : "";
        if (applyLink.isEmpty()) {
            throw new GenericException(ApiResponse.error("INVALID_APPLY_LINK", "Apply link is required."));
        }
        if (applyLink.length() > 250) {
            throw new GenericException(ApiResponse.error("INVALID_APPLY_LINK", "Apply link cannot exceed 250 characters."));
        }
        if (!isValidHttpUrl(applyLink)) {
            throw new GenericException(ApiResponse.error("INVALID_APPLY_LINK", "Please enter a valid Apply Link URL (e.g. https://...)."));
        }
        request.setApplyLink(applyLink);

        String shortDescription = request.getShortDescription() != null ? request.getShortDescription().trim() : "";
        if (shortDescription.isEmpty()) {
            throw new GenericException(ApiResponse.error("INVALID_DESCRIPTION", "Short description is required."));
        }
        if (shortDescription.length() > 700) {
            throw new GenericException(ApiResponse.error("INVALID_DESCRIPTION", "Short description is too long."));
        }
        request.setShortDescription(shortDescription);

        String rawTags = request.getTags() != null ? request.getTags() : "";
        String normalizedTags = Arrays.stream(rawTags.split(","))
                .map(String::trim)
                .filter(tag -> !tag.isEmpty())
                .collect(Collectors.joining(","));
        if (normalizedTags.isEmpty()) {
            throw new GenericException(ApiResponse.error("INVALID_TAGS", "At least one job tag is required."));
        }
        request.setTags(normalizedTags);
    }

    public static String extractAndValidateMarkdown(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            return null;
        }

        String originalFilename = file.getOriginalFilename();
        String contentType = file.getContentType();
        boolean hasMdExtension = originalFilename != null && originalFilename.toLowerCase().endsWith(".md");
        boolean hasMdMimeType = "text/markdown".equalsIgnoreCase(contentType);

        if (!hasMdExtension && !hasMdMimeType) {
            throw new GenericException(ApiResponse.error("INVALID_FILE_EXT", "Only .md (Markdown) files are accepted."));
        }
        if (file.getSize() > MAX_MARKDOWN_SIZE_BYTES) {
            throw new GenericException(ApiResponse.error("INVALID_FILE_SIZE", "Markdown file size cannot exceed 5 MB."));
        }

        return new String(file.getBytes(), StandardCharsets.UTF_8);
    }

    public static void validatePdf(MultipartFile advFile, FileHelper fileHelper) throws IOException {
        if (advFile == null || advFile.isEmpty()) {
            return;
        }

        String advFilename = advFile.getOriginalFilename();
        String advContentType = advFile.getContentType();
        boolean hasPdfExtension = advFilename != null && advFilename.toLowerCase().endsWith(".pdf");
        boolean hasPdfMimeType = "application/pdf".equalsIgnoreCase(advContentType);

        if (!hasPdfExtension && !hasPdfMimeType) {
            throw new GenericException(ApiResponse.error("INVALID_FILE_EXT", "Only PDF files are accepted."));
        }
        if (advFile.getSize() > MAX_PDF_SIZE_BYTES) {
            throw new GenericException(ApiResponse.error("INVALID_FILE_SIZE", "PDF file size cannot exceed 50 MB."));
        }
        if (!fileHelper.isValidPdf(advFile)) {
            throw new GenericException(ApiResponse.error("INVALID_FILE_EXTENSION", "Invalid PDF file signature."));
        }
    }

    private static boolean isValidHttpUrl(String value) {
        try {
            URL url = new URL(value);
            url.toURI();
            String protocol = url.getProtocol();
            return ("http".equalsIgnoreCase(protocol) || "https".equalsIgnoreCase(protocol))
                    && url.getHost() != null
                    && !url.getHost().isBlank();
        } catch (MalformedURLException | URISyntaxException | IllegalArgumentException ex) {
            return false;
        }
    }
}
