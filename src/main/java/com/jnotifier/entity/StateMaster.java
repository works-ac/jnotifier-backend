package com.jnotifier.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "states", schema = "masters")
public class StateMaster extends BaseEntity {

    @Column(name = "state_name", length = 48, nullable = false)
    private String stateName;

    @Column(name = "capital_city_name", length = 48)
    private String capitalCityName;

    @Column(name = "is_active", nullable = false, columnDefinition = "boolean not null default true")
    private Boolean isActive = true;

    @Column(name = "is_deleted", nullable = false, columnDefinition = "boolean not null default false")
    private Boolean isDeleted = false;

    public StateMaster() {
    }

    public StateMaster(String stateName, String capitalCityName) {
        this.stateName = stateName;
        this.capitalCityName = capitalCityName;
    }

    public StateMaster(String stateName, String capitalCityName, Boolean isActive, Boolean isDeleted) {
        this.stateName = stateName;
        this.capitalCityName = capitalCityName;
        this.isActive = isActive;
        this.isDeleted = isDeleted;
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
}
