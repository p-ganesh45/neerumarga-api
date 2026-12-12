
package com.neerumarga.neerumarga_api.controller;

import com.neerumarga.neerumarga_api.dto.CanalWaterLevelResponse;
import com.neerumarga.neerumarga_api.dto.SetCanalWaterLevelRequest;
import com.neerumarga.neerumarga_api.dto.RainSensorRequest;
import com.neerumarga.neerumarga_api.dto.RainSensorResponse;

import com.neerumarga.neerumarga_api.service.CanalWaterLevelService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/canal-water-level")
public class CanalWaterLevelController {

    private final CanalWaterLevelService canalWaterLevelService;

    public CanalWaterLevelController(
            CanalWaterLevelService canalWaterLevelService) {

        this.canalWaterLevelService = canalWaterLevelService;
    }

    // ADMIN updates the canal water level
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public CanalWaterLevelResponse updateWaterLevel(
            @Valid @RequestBody SetCanalWaterLevelRequest request) {

        return canalWaterLevelService.updateWaterLevel(request);
    }

    // Get the latest canal water-level reading
    @GetMapping("/latest")
    public CanalWaterLevelResponse getLatestWaterLevel() {
        return canalWaterLevelService.getLatestWaterLevel();
    }

    // Get complete canal water-level history
    @GetMapping("/history")
    public List<CanalWaterLevelResponse> getWaterLevelHistory() {
        return canalWaterLevelService.getWaterLevelHistory();
    }

    // ADMIN updates rain sensor status
    @PostMapping("/rain")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public RainSensorResponse updateRainStatus(
            @Valid @RequestBody RainSensorRequest request) {

        return canalWaterLevelService.updateRainStatus(request);
    }

    // Get latest rain sensor status
    @GetMapping("/rain/latest")
    public RainSensorResponse getLatestRainStatus() {
        return canalWaterLevelService.getLatestRainStatus();
    }
}
