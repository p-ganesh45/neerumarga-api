
package com.neerumarga.neerumarga_api.controller;

import com.neerumarga.neerumarga_api.dto.StartWaterFlowRequest;
import com.neerumarga.neerumarga_api.dto.WaterFlowResponse;
import com.neerumarga.neerumarga_api.service.WaterFlowService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/water-flows")
public class WaterFlowController {

    private final WaterFlowService waterFlowService;

    public WaterFlowController(WaterFlowService waterFlowService) {
        this.waterFlowService = waterFlowService;
    }

    // Start water flow
    @PostMapping("/start")
    @ResponseStatus(HttpStatus.CREATED)
    public WaterFlowResponse startWaterFlow(
            @Valid @RequestBody StartWaterFlowRequest request) {

        return waterFlowService.startWaterFlow(request);
    }

    // Get water flows belonging to logged-in farmer
    @GetMapping
    public List<WaterFlowResponse> getMyWaterFlows() {

        return waterFlowService.getMyWaterFlows();
    }

    // Stop water flow
    @PutMapping("/{flowId}/stop")
    public WaterFlowResponse stopWaterFlow(
            @PathVariable Long flowId) {

        return waterFlowService.stopWaterFlow(flowId);
    }

    // ADMIN: Get all farmers' water flows
    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<WaterFlowResponse>> getAllWaterFlows() {

        return ResponseEntity.ok(
                waterFlowService.getAllWaterFlows()
        );
    }
}
