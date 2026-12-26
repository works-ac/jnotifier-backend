package com.jnotifier.controllers;

import com.jnotifier.app.JNotifierConstants;
import com.jnotifier.helpers.CaptchaHelper;
import com.jnotifier.payload.request.AddNewStateMasterRequest;
import com.jnotifier.payload.request.UpdateStateMasterRequest;
import com.jnotifier.payload.response.ApiResponse;
import com.jnotifier.payload.response.ServiceReply;
import com.jnotifier.services.IStateMasterService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(JNotifierConstants.API_BASE_URL + "/states/master")
@PreAuthorize("hasRole('SUPERADMIN')")
public class StateMasterController {

    @Autowired
    private IStateMasterService stateMasterService;

    @Autowired
    private CaptchaHelper captchaHelper;

    @PostMapping("/add")
    public ResponseEntity<ApiResponse<?>> addNewState(@Valid @RequestBody AddNewStateMasterRequest request) {
        if (request.getCaptchaId() != null || request.getCaptcha() != null) {
            if (request.getCaptchaId() == null || request.getCaptchaId().trim().isEmpty() ||
                request.getCaptcha() == null || request.getCaptcha().trim().isEmpty() ||
                !captchaHelper.validateCaptcha(request.getCaptchaId().trim(), request.getCaptcha().trim())) {
                return ResponseEntity.badRequest().body(ApiResponse.error("INVALID_CAPTCHA", "Captcha is incorrect or expired."));
            }
            captchaHelper.clearCaptcha(request.getCaptchaId().trim());
        }
        ServiceReply reply = stateMasterService.addNewState(request);
        return ResponseEntity.status(reply.getHttpStatusCode()).body(ApiResponse.success(reply.getReply()));
    }

    @GetMapping("/list")
    public ResponseEntity<ApiResponse<?>> getAllStates(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        String createdBy = authentication.getName();
        ServiceReply reply = stateMasterService.listAllStates(page, size, createdBy);
        return ResponseEntity.status(reply.getHttpStatusCode()).body(ApiResponse.success(reply.getReply()));
    }

    @PutMapping("/update")
    public ResponseEntity<ApiResponse<?>> updateState(@Valid @RequestBody UpdateStateMasterRequest request) {
        if (request.getCaptchaId() != null || request.getCaptcha() != null) {
            if (request.getCaptchaId() == null || request.getCaptchaId().trim().isEmpty() ||
                request.getCaptcha() == null || request.getCaptcha().trim().isEmpty() ||
                !captchaHelper.validateCaptcha(request.getCaptchaId().trim(), request.getCaptcha().trim())) {
                return ResponseEntity.badRequest().body(ApiResponse.error("INVALID_CAPTCHA", "Captcha is incorrect or expired."));
            }
            captchaHelper.clearCaptcha(request.getCaptchaId().trim());
        }
        ServiceReply reply = stateMasterService.updateState(request);
        return ResponseEntity.status(reply.getHttpStatusCode()).build();
    }

    @PatchMapping("/mark/archive/{stateId}")
    public ResponseEntity<ApiResponse<?>> markStateAsArchive(@PathVariable Long stateId) {
        ServiceReply reply = stateMasterService.markStateAsArchived(stateId);
        return ResponseEntity.status(reply.getHttpStatusCode()).build();
    }

    @PatchMapping("/mark/active/{stateId}")
    public ResponseEntity<ApiResponse<?>> markStateAsActive(@PathVariable Long stateId) {
        ServiceReply reply = stateMasterService.markStateAsActive(stateId);
        return ResponseEntity.status(reply.getHttpStatusCode()).build();
    }

    @DeleteMapping("/mark/delete/{stateId}")
    public ResponseEntity<ApiResponse<?>> deleteState(@PathVariable Long stateId) {
        ServiceReply reply = stateMasterService.markStateAsDeleted(stateId);
        return ResponseEntity.status(reply.getHttpStatusCode()).build();
    }
}
