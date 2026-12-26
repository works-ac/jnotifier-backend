package com.jnotifier.payload.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class AddNewServiceMasterRequest {

    public static final String SERVICE_NAME_REGEX = "^[A-Za-z0-9 (),/\\-]+$";
    public static final String SHORT_DESC_REGEX = "^[A-Za-z0-9 (),/'\\.&\\-]+$";

    @NotBlank(message = "Service name is required.")
    @Size(max = 64, message = "Service name cannot exceed 64 characters.")
    @Pattern(
            regexp = SERVICE_NAME_REGEX,
            message = "Service name can only contain letters, numbers, spaces, parentheses (), commas (,), hyphens (-), and forward slashes (/)."
    )
    private String serviceName;

    @Size(max = 128, message = "Short description cannot exceed 128 characters.")
    private String shortDescription;

    private String captchaId;
    private String captcha;

    public AddNewServiceMasterRequest() {
    }

    public AddNewServiceMasterRequest(String serviceName, String shortDescription) {
        this.serviceName = serviceName;
        this.shortDescription = shortDescription;
    }

    public AddNewServiceMasterRequest(String serviceName, String shortDescription, String captchaId, String captcha) {
        this.serviceName = serviceName;
        this.shortDescription = shortDescription;
        this.captchaId = captchaId;
        this.captcha = captcha;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public String getShortDescription() {
        return shortDescription;
    }

    public void setShortDescription(String shortDescription) {
        this.shortDescription = shortDescription;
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
}
