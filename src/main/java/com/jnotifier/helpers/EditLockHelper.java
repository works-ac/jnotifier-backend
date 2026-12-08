package com.jnotifier.helpers;

import com.jnotifier.exception.GenericException;
import com.jnotifier.payload.response.ApiResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class EditLockHelper {

    @Value("${jnotifier.app.edit-window-days:7}")
    private int editWindowDays = 7;

    public EditLockHelper() {
    }

    public EditLockHelper(int editWindowDays) {
        this.editWindowDays = editWindowDays;
    }

    public int getEditWindowDays() {
        return editWindowDays;
    }

    public boolean isEditLocked(LocalDateTime createdAt) {
        return isEditLocked(createdAt, LocalDateTime.now());
    }

    public boolean isEditLocked(LocalDateTime createdAt, LocalDateTime referenceTime) {
        if (createdAt == null) {
            return false;
        }
        if (editWindowDays <= 0) {
            return true;
        }
        LocalDateTime now = referenceTime != null ? referenceTime : LocalDateTime.now();
        return now.isAfter(createdAt.plusDays(editWindowDays));
    }

    public void validateEditable(LocalDateTime createdAt, String resourceLabel) {
        if (isEditLocked(createdAt)) {
            throw new GenericException(ApiResponse.error(
                    "CONTENT_EDIT_LOCKED",
                    "Content is locked. " + resourceLabel + " can only be edited within " + editWindowDays + " days of creation."
            ));
        }
    }
}
