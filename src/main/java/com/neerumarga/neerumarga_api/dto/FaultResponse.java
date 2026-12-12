package com.neerumarga.neerumarga_api.dto;

import com.neerumarga.neerumarga_api.entity.Fault;
import com.neerumarga.neerumarga_api.entity.FaultStatus;
import com.neerumarga.neerumarga_api.entity.FaultType;

import java.time.LocalDateTime;

public class FaultResponse {

    private Long id;
    private Long fieldId;
    private String fieldNo;
    private String fieldName;
    private FaultType faultType;
    private String description;
    private FaultStatus status;
    private LocalDateTime detectedAt;
    private LocalDateTime resolvedAt;

    public FaultResponse(Fault fault) {
        this.id = fault.getId();
        this.fieldId = fault.getField().getId();
        this.fieldNo = fault.getField().getFieldNo();
        this.fieldName = fault.getField().getFieldName();
        this.faultType = fault.getFaultType();
        this.description = fault.getDescription();
        this.status = fault.getStatus();
        this.detectedAt = fault.getDetectedAt();
        this.resolvedAt = fault.getResolvedAt();
    }

    public Long getId() {
        return id;
    }

    public Long getFieldId() {
        return fieldId;
    }

    public String getFieldNo() {
        return fieldNo;
    }

    public String getFieldName() {
        return fieldName;
    }

    public FaultType getFaultType() {
        return faultType;
    }

    public String getDescription() {
        return description;
    }

    public FaultStatus getStatus() {
        return status;
    }

    public LocalDateTime getDetectedAt() {
        return detectedAt;
    }

    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }
}