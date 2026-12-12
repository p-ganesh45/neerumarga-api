
package com.neerumarga.neerumarga_api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class ConsumeWaterRequest {

    @NotNull(message = "Litres cannot be empty")
    @DecimalMin(value = "0.01", message = "Litres must be greater than zero")
    private BigDecimal litres;

    public BigDecimal getLitres() {
        return litres;
    }

    public void setLitres(BigDecimal litres) {
        this.litres = litres;
    }
}
