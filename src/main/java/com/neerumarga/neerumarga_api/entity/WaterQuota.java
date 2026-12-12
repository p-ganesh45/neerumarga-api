
package com.neerumarga.neerumarga_api.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "water_quotas")
public class WaterQuota {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "field_id", nullable = false)
    private Field field;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal quotaLitres;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal consumedLitres;

    @Column(nullable = false)
    private String status;

    private LocalDateTime cycleStartedAt;

    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {

        if (consumedLitres == null) {
            consumedLitres = BigDecimal.ZERO;
        }

        if (status == null) {
            status = "ACTIVE";
        }

        cycleStartedAt = LocalDateTime.now();
        createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Field getField() {
        return field;
    }

    public void setField(Field field) {
        this.field = field;
    }

    public BigDecimal getQuotaLitres() {
        return quotaLitres;
    }

    public void setQuotaLitres(BigDecimal quotaLitres) {
        this.quotaLitres = quotaLitres;
    }

    public BigDecimal getConsumedLitres() {
        return consumedLitres;
    }

    public void setConsumedLitres(BigDecimal consumedLitres) {
        this.consumedLitres = consumedLitres;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCycleStartedAt() {
        return cycleStartedAt;
    }

    public void setCycleStartedAt(LocalDateTime cycleStartedAt) {
        this.cycleStartedAt = cycleStartedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
