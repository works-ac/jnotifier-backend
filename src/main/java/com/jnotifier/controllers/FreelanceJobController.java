package com.jnotifier.controllers;

import com.jnotifier.app.JNotifierConstants;
import com.jnotifier.exception.GenericException;
import com.jnotifier.helpers.ExcelHelper;
import com.jnotifier.payload.request.BulkFreelanceJobRequest;
import com.jnotifier.payload.request.FreelanceJobRequest;
import com.jnotifier.payload.response.ApiResponse;
import com.jnotifier.payload.response.ServiceReply;
import com.jnotifier.services.IFreelanceJobService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping(JNotifierConstants.API_BASE_URL + "/admin/freelance-jobs")
@PreAuthorize("hasRole('ADMIN')")
public class FreelanceJobController {

    @Autowired
    private IFreelanceJobService freelanceJobService;

    @Autowired
    private ExcelHelper excelHelper;

    @PostMapping("/add")
    public ResponseEntity<ApiResponse<?>> createFreelanceJob(@Valid @RequestBody FreelanceJobRequest request) {
        ServiceReply reply = freelanceJobService.createFreelanceJob(request);
        return ResponseEntity.status(reply.getHttpStatusCode()).body(ApiResponse.success(reply.getReply()));
    }

    @PostMapping("/bulk")
    public ResponseEntity<ApiResponse<?>> createBulkFreelanceJobs(
            @Valid @RequestBody BulkFreelanceJobRequest bulkRequest) {
        ServiceReply reply = freelanceJobService.createBulkFreelanceJobs(bulkRequest.getFreelanceJobs());
        return ResponseEntity.status(reply.getHttpStatusCode()).body(ApiResponse.success(reply.getReply()));
    }

    @PostMapping("/bulk/upload")
    public ResponseEntity<ApiResponse<List<FreelanceJobRequest>>> parseBulkFreelanceExcel(
            @RequestParam("file") MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new GenericException(ApiResponse.error("INVALID_FILE", "Please upload an excel file."));
        }
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || (!originalFilename.toLowerCase().endsWith(".xlsx") && !originalFilename.toLowerCase().endsWith(".xls"))) {
            throw new GenericException(ApiResponse.error("INVALID_FILE_TYPE", "Only Excel files (.xlsx) are supported."));
        }

        List<FreelanceJobRequest> parsed = excelHelper.parseFreelanceJobsFromExcel(file.getInputStream());
        return ResponseEntity.ok(ApiResponse.success(parsed));
    }

    @GetMapping("/bulk/template")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPERADMIN')")
    public ResponseEntity<Resource> downloadBulkFreelanceTemplate() {
        Resource resource = new ClassPathResource("bulk-freelance-job-creation-template.xlsx");
        if (!resource.exists()) {
            throw new GenericException(ApiResponse.error("FILE_NOT_FOUND", "Template file not found on server."));
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"bulk-freelance-job-creation-template.xlsx\"")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(resource);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> updateFreelanceJob(
            @PathVariable Long id,
            @Valid @RequestBody FreelanceJobRequest request) {
        ServiceReply reply = freelanceJobService.updateFreelanceJob(id, request);
        return ResponseEntity.status(reply.getHttpStatusCode()).body(ApiResponse.success(reply.getReply()));
    }

    @GetMapping("/list")
    public ResponseEntity<ApiResponse<?>> listAdminFreelanceJobs(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        ServiceReply reply = freelanceJobService.listAdminFreelanceJobs(authentication.getName(), pageable);
        return ResponseEntity.status(reply.getHttpStatusCode()).body(ApiResponse.success(reply.getReply()));
    }

    @PatchMapping("/{id}/archive")
    public ResponseEntity<ApiResponse<?>> archiveFreelanceJob(@PathVariable Long id) {
        ServiceReply reply = freelanceJobService.toggleFreelanceJobStatus(id, false);
        return ResponseEntity.status(reply.getHttpStatusCode()).body(ApiResponse.success(reply.getReply()));
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<ApiResponse<?>> activateFreelanceJob(@PathVariable Long id) {
        ServiceReply reply = freelanceJobService.toggleFreelanceJobStatus(id, true);
        return ResponseEntity.status(reply.getHttpStatusCode()).body(ApiResponse.success(reply.getReply()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> deleteFreelanceJob(@PathVariable Long id) {
        ServiceReply reply = freelanceJobService.deleteFreelanceJob(id);
        return ResponseEntity.status(reply.getHttpStatusCode()).build();
    }
}
