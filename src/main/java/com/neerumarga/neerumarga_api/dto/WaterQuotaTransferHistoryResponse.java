package com.neerumarga.neerumarga_api.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class WaterQuotaTransferHistoryResponse {

    private Long id;
    private String senderFieldNo;
    private String recipientFieldNo;
    private BigDecimal transferredLitres;
    private LocalDateTime transferredAt;

    public WaterQuotaTransferHistoryResponse(
            Long id,
            String senderFieldNo,
            String recipientFieldNo,
            BigDecimal transferredLitres,
            LocalDateTime transferredAt) {

        this.id = id;
        this.senderFieldNo = senderFieldNo;
        this.recipientFieldNo = recipientFieldNo;
        this.transferredLitres = transferredLitres;
        this.transferredAt = transferredAt;
    }

    public Long getId() {
        return id;
    }

    public String getSenderFieldNo() {
        return senderFieldNo;
    }

    public String getRecipientFieldNo() {
        return recipientFieldNo;
    }

    public BigDecimal getTransferredLitres() {
        return transferredLitres;
    }

    public LocalDateTime getTransferredAt() {
        return transferredAt;
    }
}