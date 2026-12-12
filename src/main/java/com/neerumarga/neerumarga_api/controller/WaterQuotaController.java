
package com.neerumarga.neerumarga_api.controller;

import com.neerumarga.neerumarga_api.dto.CreateWaterQuotaRequest;
import com.neerumarga.neerumarga_api.dto.ConsumeWaterRequest;
import com.neerumarga.neerumarga_api.dto.WaterQuotaResponse;
import com.neerumarga.neerumarga_api.dto.TransferWaterQuotaRequest;
import com.neerumarga.neerumarga_api.dto.TransferWaterQuotaResponse;
import com.neerumarga.neerumarga_api.dto.WaterQuotaTransferHistoryResponse;

import com.neerumarga.neerumarga_api.service.WaterQuotaService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/water-quotas")
public class WaterQuotaController {

    private final WaterQuotaService waterQuotaService;

    public WaterQuotaController(
            WaterQuotaService waterQuotaService) {

        this.waterQuotaService = waterQuotaService;
    }

    // Allocate water quota to a field
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WaterQuotaResponse allocateQuota(
            @Valid @RequestBody CreateWaterQuotaRequest request) {

        return waterQuotaService.allocateQuota(request);
    }

    // Get all quotas belonging to logged-in farmer
    @GetMapping
    public List<WaterQuotaResponse> getMyQuotas() {

        return waterQuotaService.getMyQuotas();
    }

    // ADMIN: Get all farmers' water quotas
    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public List<WaterQuotaResponse> getAllQuotasForAdmin() {

        return waterQuotaService.getAllQuotasForAdmin();
    }

    // Record water consumption
    @PostMapping("/{quotaId}/consume")
    public WaterQuotaResponse consumeWater(
            @PathVariable Long quotaId,
            @Valid @RequestBody ConsumeWaterRequest request) {

        return waterQuotaService.consumeWater(quotaId, request);
    }

    // Transfer unused water quota to another farmer
    @PostMapping("/{quotaId}/transfer")
    public TransferWaterQuotaResponse transferQuota(
            @PathVariable Long quotaId,
            @Valid @RequestBody TransferWaterQuotaRequest request) {

        return waterQuotaService.transferQuota(quotaId, request);
    }

    // Get incoming and outgoing transfer history
    @GetMapping("/transfers/history")
    public List<WaterQuotaTransferHistoryResponse> getMyTransferHistory() {

        return waterQuotaService.getMyTransferHistory();
    }
}
