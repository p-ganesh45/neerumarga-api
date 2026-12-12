
package com.neerumarga.neerumarga_api.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class SetCanalWaterLevelRequest {

    @NotNull(message = "Water level is required")
    @DecimalMin(value = "0.00", message = "Water level cannot be below 0%")
    @DecimalMax(value = "100.00", message = "Water level cannot exceed 100%")
    private BigDecimal levelPercentage;

    public BigDecimal getLevelPercentage() {
        return levelPercentage;
    }

    public void setLevelPercentage(BigDecimal levelPercentage) {
        this.levelPercentage = levelPercentage;
    }
}
