
package com.neerumarga.neerumarga_api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class TransferWaterQuotaRequest {

    @NotNull(message = "Recipient quota ID is required")
    private Long recipientQuotaId;

    @NotNull(message = "Transfer litres are required")
    @DecimalMin(
            value = "0.01",
            message = "Transfer amount must be greater than zero"
    )
    private BigDecimal litres;

    public Long getRecipientQuotaId() {
        return recipientQuotaId;
    }

    public void setRecipientQuotaId(Long recipientQuotaId) {
        this.recipientQuotaId = recipientQuotaId;
    }

    public BigDecimal getLitres() {
        return litres;
    }

    public void setLitres(BigDecimal litres) {
        this.litres = litres;
    }
}
