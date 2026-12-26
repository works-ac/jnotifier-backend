package com.jnotifier.payload.request;

import jakarta.validation.constraints.NotNull;

public class UpdateStateMasterRequest extends AddNewStateMasterRequest {
    @NotNull(message = "State ID is required.")
    private Long stateId;

    public UpdateStateMasterRequest() {
    }

    public UpdateStateMasterRequest(Long stateId, String stateName, String capitalCityName, Boolean isActive, Boolean isDeleted) {
        super(stateName, capitalCityName);
        this.stateId = stateId;
        setIsActive(isActive);
        setIsDeleted(isDeleted);
    }

    public UpdateStateMasterRequest(Long stateId, String stateName, String capitalCityName, Boolean isActive, Boolean isDeleted, String captchaId, String captcha) {
        super(stateName, capitalCityName, captchaId, captcha);
        this.stateId = stateId;
        setIsActive(isActive);
        setIsDeleted(isDeleted);
    }

    public Long getStateId() {
        return stateId;
    }

    public void setStateId(Long stateId) {
        this.stateId = stateId;
    }
}
