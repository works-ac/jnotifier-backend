package com.jnotifier.controllers;

import com.jnotifier.app.JNotifierConstants;
import com.jnotifier.helpers.CaptchaHelper;
import com.jnotifier.payload.request.AddNewServiceMasterRequest;
import com.jnotifier.payload.request.UpdateServiceMasterRequest;
import com.jnotifier.payload.response.ApiResponse;
import com.jnotifier.payload.response.ServiceReply;
import com.jnotifier.services.IServiceMasterService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(JNotifierConstants.API_BASE_URL + "/services/master")
@PreAuthorize("hasRole('SUPERADMIN')")
public class ServiceMasterController {

    @Autowired
    private IServiceMasterService serviceMasterService;

    @Autowired
    private CaptchaHelper captchaHelper;

    @PostMapping("/add")
    public ResponseEntity<ApiResponse<?>> addNewService(@Valid @RequestBody AddNewServiceMasterRequest request) {
        if (request.getCaptchaId() != null || request.getCaptcha() != null) {
            if (request.getCaptchaId() == null || request.getCaptchaId().trim().isEmpty() ||
                request.getCaptcha() == null || request.getCaptcha().trim().isEmpty() ||
                !captchaHelper.validateCaptcha(request.getCaptchaId().trim(), request.getCaptcha().trim())) {
                return ResponseEntity.badRequest().body(ApiResponse.error("INVALID_CAPTCHA", "Captcha is incorrect or expired."));
            }
            captchaHelper.clearCaptcha(request.getCaptchaId().trim());
        }
        ServiceReply reply = serviceMasterService.addNewService(request);
        return ResponseEntity.status(reply.getHttpStatusCode()).body(ApiResponse.success(reply.getReply()));
    }

    @GetMapping("/list")
    public ResponseEntity<ApiResponse<?>> getAllServices(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        String createdBy = authentication.getName();
        ServiceReply reply = serviceMasterService.listAllServices(page, size, createdBy);
        return ResponseEntity.status(reply.getHttpStatusCode()).body(ApiResponse.success(reply.getReply()));
    }

    @PutMapping("/update")
    public ResponseEntity<ApiResponse<?>> updateService(@Valid @RequestBody UpdateServiceMasterRequest request) {
        if (request.getCaptchaId() != null || request.getCaptcha() != null) {
            if (request.getCaptchaId() == null || request.getCaptchaId().trim().isEmpty() ||
                request.getCaptcha() == null || request.getCaptcha().trim().isEmpty() ||
                !captchaHelper.validateCaptcha(request.getCaptchaId().trim(), request.getCaptcha().trim())) {
                return ResponseEntity.badRequest().body(ApiResponse.error("INVALID_CAPTCHA", "Captcha is incorrect or expired."));
            }
            captchaHelper.clearCaptcha(request.getCaptchaId().trim());
        }
        ServiceReply reply = serviceMasterService.updateService(request);
        return ResponseEntity.status(reply.getHttpStatusCode()).build();
    }

    @PatchMapping("/mark/archive/{serviceId}")
    public ResponseEntity<ApiResponse<?>> markServiceAsArchive(@PathVariable Long serviceId) {
        ServiceReply reply = serviceMasterService.markServiceAsArchived(serviceId);
        return ResponseEntity.status(reply.getHttpStatusCode()).build();
    }

    @PatchMapping("/mark/active/{serviceId}")
    public ResponseEntity<ApiResponse<?>> markServiceAsActive(@PathVariable Long serviceId) {
        ServiceReply reply = serviceMasterService.markServiceAsActive(serviceId);
        return ResponseEntity.status(reply.getHttpStatusCode()).build();
    }

    @DeleteMapping("/mark/delete/{serviceId}")
    public ResponseEntity<ApiResponse<?>> deleteService(@PathVariable Long serviceId) {
        ServiceReply reply = serviceMasterService.markServiceAsDeleted(serviceId);
        return ResponseEntity.status(reply.getHttpStatusCode()).build();
    }
}
