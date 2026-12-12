
package com.neerumarga.neerumarga_api.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CanalWaterLevelResponse {

    private Long id;
    private BigDecimal levelPercentage;
    private LocalDateTime recordedAt;

    public CanalWaterLevelResponse(
            Long id,
            BigDecimal levelPercentage,
            LocalDateTime recordedAt) {

        this.id = id;
        this.levelPercentage = levelPercentage;
        this.recordedAt = recordedAt;
    }

    public Long getId() {
        return id;
    }

    public BigDecimal getLevelPercentage() {
        return levelPercentage;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }
}
