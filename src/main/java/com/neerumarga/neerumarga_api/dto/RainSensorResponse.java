
package com.neerumarga.neerumarga_api.dto;

import java.time.LocalDateTime;

public class RainSensorResponse {

    private boolean raining;
    private LocalDateTime recordedAt;

    public RainSensorResponse(
            boolean raining,
            LocalDateTime recordedAt) {
        this.raining = raining;
        this.recordedAt = recordedAt;
    }

    public boolean isRaining() {
        return raining;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }
}
