package com.neerumarga.neerumarga_api.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record WaterQuotaResponse(
        Long id,
        String fieldNo,
        String fieldName,
        BigDecimal quotaLitres,
        BigDecimal consumedLitres,
        BigDecimal remainingLitres,
        String status,
        LocalDateTime cycleStartedAt
) {
}
