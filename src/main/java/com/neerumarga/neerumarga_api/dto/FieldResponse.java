
package com.neerumarga.neerumarga_api.dto;

import java.time.LocalDateTime;

public record FieldResponse(
        Long id,
        String fieldNo,
        String fieldName,
        Double areaInAcres,
        String location,
        String cropType,
        LocalDateTime createdAt
) {
}

