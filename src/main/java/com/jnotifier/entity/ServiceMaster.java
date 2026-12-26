package com.jnotifier.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "services", schema = "masters")
public class ServiceMaster extends BaseEntity {

    @Column(name = "service_name", length = 64, nullable = false)
    private String serviceName;

    @Column(name = "short_description", length = 128)
    private String shortDescription;

    @Column(name = "is_active", nullable = false, columnDefinition = "boolean not null default true")
    private Boolean isActive = true;

    @Column(name = "is_deleted", nullable = false, columnDefinition = "boolean not null default false")
    private Boolean isDeleted = false;

    public ServiceMaster() {
    }

    public ServiceMaster(String serviceName, String shortDescription) {
        this.serviceName = serviceName;
        this.shortDescription = shortDescription;
    }

    public ServiceMaster(String serviceName, String shortDescription, Boolean isActive, Boolean isDeleted) {
        this.serviceName = serviceName;
        this.shortDescription = shortDescription;
        this.isActive = isActive;
        this.isDeleted = isDeleted;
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
