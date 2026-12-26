package com.jnotifier.payload.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class AddNewStateMasterRequest {

    public static final String ALPHA_SPACE_REGEX = "^[A-Za-z0-9 ]+$";

    @NotBlank(message = "State name is required.")
    @Size(max = 48, message = "State name cannot exceed 48 characters.")
    @Pattern(
            regexp = ALPHA_SPACE_REGEX,
            message = "State name can only contain letters, numbers, and spaces."
    )
    private String stateName;

    @Size(max = 48, message = "Capital city name cannot exceed 48 characters.")
    private String capitalCityName;

    private Boolean isActive;
    private Boolean isDeleted;

    private String captchaId;
    private String captcha;

    public AddNewStateMasterRequest() {
    }

    public AddNewStateMasterRequest(String stateName, String capitalCityName) {
        this.stateName = stateName;
        this.capitalCityName = capitalCityName;
    }

    public AddNewStateMasterRequest(String stateName, String capitalCityName, String captchaId, String captcha) {
        this.stateName = stateName;
        this.capitalCityName = capitalCityName;
        this.captchaId = captchaId;
        this.captcha = captcha;
    }

    public String getStateName() {
        return stateName;
    }

    public void setStateName(String stateName) {
        this.stateName = stateName;
    }

    public String getCapitalCityName() {
        return capitalCityName;
    }

    public void setCapitalCityName(String capitalCityName) {
        this.capitalCityName = capitalCityName;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Boolean getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Boolean isDeleted) {
        this.isDeleted = isDeleted;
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
