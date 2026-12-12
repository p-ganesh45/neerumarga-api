package com.neerumarga.neerumarga_api.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "water_quota_transfers")
public class WaterQuotaTransfer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_quota_id", nullable = false)
    private WaterQuota senderQuota;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recipient_quota_id", nullable = false)
    private WaterQuota recipientQuota;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal transferredLitres;

    @Column(nullable = false)
    private LocalDateTime transferredAt;

    @PrePersist
    protected void onCreate() {
        transferredAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public WaterQuota getSenderQuota() {
        return senderQuota;
    }

    public void setSenderQuota(WaterQuota senderQuota) {
        this.senderQuota = senderQuota;
    }

    public WaterQuota getRecipientQuota() {
        return recipientQuota;
    }

    public void setRecipientQuota(WaterQuota recipientQuota) {
        this.recipientQuota = recipientQuota;
    }

    public BigDecimal getTransferredLitres() {
        return transferredLitres;
    }

    public void setTransferredLitres(BigDecimal transferredLitres) {
        this.transferredLitres = transferredLitres;
    }

    public LocalDateTime getTransferredAt() {
        return transferredAt;
    }
}