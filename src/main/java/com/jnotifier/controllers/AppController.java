package com.jnotifier.controllers;

import com.jnotifier.app.JNotifierConstants;
import com.jnotifier.helpers.EditLockHelper;
import com.jnotifier.payload.response.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;


@RestController
@RequestMapping(JNotifierConstants.API_BASE_URL + "/app")
public class AppController {

    @Autowired
    private EditLockHelper editLockHelper;

    @GetMapping("ping")
    public ResponseEntity<ApiResponse<Object>> ping() {
        Map<String, String> pingReply = new HashMap<>();
        pingReply.put("message", "pong");

        return ResponseEntity.ok(ApiResponse.success(pingReply));
    }

    @GetMapping("/config")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAppConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("editWindowDays", editLockHelper.getEditWindowDays());
        config.put("serverTime", LocalDateTime.now().toString());
        return ResponseEntity.ok(ApiResponse.success(config));
    }
}
