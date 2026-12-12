
package com.neerumarga.neerumarga_api.dto;

import java.math.BigDecimal;

public class TransferWaterQuotaResponse {

    private BigDecimal transferredLitres;
    private WaterQuotaResponse senderQuota;
    private WaterQuotaResponse recipientQuota;

    public TransferWaterQuotaResponse(
            BigDecimal transferredLitres,
            WaterQuotaResponse senderQuota,
            WaterQuotaResponse recipientQuota) {

        this.transferredLitres = transferredLitres;
        this.senderQuota = senderQuota;
        this.recipientQuota = recipientQuota;
    }

    public BigDecimal getTransferredLitres() {
        return transferredLitres;
    }

    public WaterQuotaResponse getSenderQuota() {
        return senderQuota;
    }

    public WaterQuotaResponse getRecipientQuota() {
        return recipientQuota;
    }
}
