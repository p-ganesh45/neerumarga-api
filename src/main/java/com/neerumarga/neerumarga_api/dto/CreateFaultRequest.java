package com.neerumarga.neerumarga_api.dto;

import com.neerumarga.neerumarga_api.entity.FaultType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CreateFaultRequest {

    @NotNull(message = "Field ID is required")
    private Long fieldId;

    @NotNull(message = "Fault type is required")
    private FaultType faultType;

    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;

    public Long getFieldId() {
        return fieldId;
    }

    public void setFieldId(Long fieldId) {
        this.fieldId = fieldId;
    }

    public FaultType getFaultType() {
        return faultType;
    }

    public void setFaultType(FaultType faultType) {
        this.faultType = faultType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}