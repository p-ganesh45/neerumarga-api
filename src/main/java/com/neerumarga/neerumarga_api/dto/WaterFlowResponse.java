
package com.neerumarga.neerumarga_api.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class WaterFlowResponse {

    private Long id;
    private String fieldNo;
    private String fieldName;
    private BigDecimal flowRateLitresPerMinute;
    private String status;
    private LocalDateTime startedAt;
    private LocalDateTime stoppedAt;

    public WaterFlowResponse(
            Long id,
            String fieldNo,
            String fieldName,
            BigDecimal flowRateLitresPerMinute,
            String status,
            LocalDateTime startedAt,
            LocalDateTime stoppedAt) {

        this.id = id;
        this.fieldNo = fieldNo;
        this.fieldName = fieldName;
        this.flowRateLitresPerMinute = flowRateLitresPerMinute;
        this.status = status;
        this.startedAt = startedAt;
        this.stoppedAt = stoppedAt;
    }

    public Long getId() {
        return id;
    }

    public String getFieldNo() {
        return fieldNo;
    }

    public String getFieldName() {
        return fieldName;
    }

    public BigDecimal getFlowRateLitresPerMinute() {
        return flowRateLitresPerMinute;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public LocalDateTime getStoppedAt() {
        return stoppedAt;
    }
}
