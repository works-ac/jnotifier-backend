package com.jnotifier.payload.request;

import jakarta.validation.constraints.NotNull;

public class UpdateServiceMasterRequest extends AddNewServiceMasterRequest {
    @NotNull(message = "Service ID is required.")
    private Long serviceId;

    private Boolean isActive;
    private Boolean isDeleted;

    public UpdateServiceMasterRequest() {
    }

    public UpdateServiceMasterRequest(Long serviceId, String serviceName, String shortDescription, Boolean isActive, Boolean isDeleted) {
        super(serviceName, shortDescription);
        this.serviceId = serviceId;
        this.isActive = isActive;
        this.isDeleted = isDeleted;
    }

    public UpdateServiceMasterRequest(Long serviceId, String serviceName, String shortDescription, Boolean isActive, Boolean isDeleted, String captchaId, String captcha) {
        super(serviceName, shortDescription, captchaId, captcha);
        this.serviceId = serviceId;
        this.isActive = isActive;
        this.isDeleted = isDeleted;
    }

    public Long getServiceId() {
        return serviceId;
    }

    public void setServiceId(Long serviceId) {
        this.serviceId = serviceId;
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
}
