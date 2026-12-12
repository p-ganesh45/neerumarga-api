
package com.neerumarga.neerumarga_api.dto;

import java.time.LocalDateTime;

public class AlertMessage {

    private String alertType;
    private String message;
    private Long fieldId;
    private String fieldNo;
    private LocalDateTime createdAt;

    public AlertMessage(
            String alertType,
            String message,
            Long fieldId,
            String fieldNo) {

        this.alertType = alertType;
        this.message = message;
        this.fieldId = fieldId;
        this.fieldNo = fieldNo;
        this.createdAt = LocalDateTime.now();
    }

    public String getAlertType() {
        return alertType;
    }

    public String getMessage() {
        return message;
    }

    public Long getFieldId() {
        return fieldId;
    }

    public String getFieldNo() {
        return fieldNo;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
