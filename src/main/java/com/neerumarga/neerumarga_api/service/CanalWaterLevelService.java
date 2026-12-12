
package com.neerumarga.neerumarga_api.service;

import com.neerumarga.neerumarga_api.dto.AlertMessage;
import com.neerumarga.neerumarga_api.dto.CanalWaterLevelResponse;
import com.neerumarga.neerumarga_api.dto.SetCanalWaterLevelRequest;
import com.neerumarga.neerumarga_api.dto.RainSensorRequest;
import com.neerumarga.neerumarga_api.dto.RainSensorResponse;

import com.neerumarga.neerumarga_api.entity.CanalWaterLevel;
import com.neerumarga.neerumarga_api.entity.RainSensor;
import com.neerumarga.neerumarga_api.entity.WaterFlow;
import com.neerumarga.neerumarga_api.entity.WaterQuota;

import com.neerumarga.neerumarga_api.repository.CanalWaterLevelRepository;
import com.neerumarga.neerumarga_api.repository.RainSensorRepository;
import com.neerumarga.neerumarga_api.repository.WaterFlowRepository;
import com.neerumarga.neerumarga_api.repository.WaterQuotaRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CanalWaterLevelService {

    private static final BigDecimal CUTOFF_LEVEL =
            new BigDecimal("15.00");

    private final CanalWaterLevelRepository canalWaterLevelRepository;
    private final RainSensorRepository rainSensorRepository;
    private final WaterFlowRepository waterFlowRepository;
    private final WaterQuotaRepository waterQuotaRepository;
    private final AlertService alertService;

    public CanalWaterLevelService(
            CanalWaterLevelRepository canalWaterLevelRepository,
            RainSensorRepository rainSensorRepository,
            WaterFlowRepository waterFlowRepository,
            WaterQuotaRepository waterQuotaRepository,
            AlertService alertService) {

        this.canalWaterLevelRepository = canalWaterLevelRepository;
        this.rainSensorRepository = rainSensorRepository;
        this.waterFlowRepository = waterFlowRepository;
        this.waterQuotaRepository = waterQuotaRepository;
        this.alertService = alertService;
    }

    // ADMIN updates the canal water level
    @Transactional
    public CanalWaterLevelResponse updateWaterLevel(
            SetCanalWaterLevelRequest request) {

        CanalWaterLevel canalWaterLevel = new CanalWaterLevel();

        canalWaterLevel.setLevelPercentage(
                request.getLevelPercentage());

        canalWaterLevel.setRecordedAt(LocalDateTime.now());

        CanalWaterLevel savedLevel =
                canalWaterLevelRepository.save(canalWaterLevel);

        // Stop all active flows and broadcast alert below 15%
        if (savedLevel.getLevelPercentage()
                .compareTo(CUTOFF_LEVEL) < 0) {

            stopAllActiveFlows();

            AlertMessage alert = new AlertMessage(
                    "LOW_WATER_LEVEL",
                    "Canal water level is below 15%. Irrigation motors have been stopped.",
                    null,
                    null
            );

            alertService.sendAlert(alert);
        }

        return mapToResponse(savedLevel);
    }

    // ADMIN updates rain sensor status
    @Transactional
    public RainSensorResponse updateRainStatus(
            RainSensorRequest request) {

        RainSensor rainSensor = new RainSensor();

        rainSensor.setRaining(request.getRaining());

        RainSensor savedSensor =
                rainSensorRepository.save(rainSensor);

        // Automatically stop motors and broadcast alert when rain is detected
        if (savedSensor.isRaining()) {

            stopAllActiveFlows();

            AlertMessage alert = new AlertMessage(
                    "RAIN_DETECTED",
                    "Rain detected! All active irrigation motors have been stopped.",
                    null,
                    null
            );

            alertService.sendAlert(alert);
        }

        return new RainSensorResponse(
                savedSensor.isRaining(),
                savedSensor.getRecordedAt()
        );
    }

    // Get latest rain sensor status
    @Transactional(readOnly = true)
    public RainSensorResponse getLatestRainStatus() {

        RainSensor latest = rainSensorRepository
                .findTopByOrderByRecordedAtDesc()
                .orElse(null);

        if (latest == null) {
            return null;
        }

        return new RainSensorResponse(
                latest.isRaining(),
                latest.getRecordedAt()
        );
    }

    // Stop all active flows and calculate their consumption
    private void stopAllActiveFlows() {

        List<WaterFlow> activeFlows =
                waterFlowRepository.findByStatus("ACTIVE");

        LocalDateTime stoppedAt = LocalDateTime.now();

        for (WaterFlow flow : activeFlows) {

            long durationMillis = Duration.between(
                    flow.getStartedAt(),
                    stoppedAt
            ).toMillis();

            if (durationMillis < 0) {
                durationMillis = 0;
            }

            BigDecimal calculatedConsumption =
                    flow.getFlowRateLitresPerMinute()
                            .multiply(BigDecimal.valueOf(durationMillis))
                            .divide(
                                    BigDecimal.valueOf(60000),
                                    2,
                                    RoundingMode.HALF_UP
                            );

            // Lock all quotas belonging to this field
            List<WaterQuota> quotas =
                    waterQuotaRepository.findByFieldIdWithLock(
                            flow.getField().getId()
                    );

            WaterQuota activeQuota = quotas.stream()
                    .filter(quota ->
                            "ACTIVE".equals(quota.getStatus()))
                    .findFirst()
                    .orElse(null);

            if (activeQuota != null) {

                BigDecimal remaining =
                        activeQuota.getQuotaLitres()
                                .subtract(activeQuota.getConsumedLitres());

                if (remaining.compareTo(BigDecimal.ZERO) < 0) {
                    remaining = BigDecimal.ZERO;
                }

                BigDecimal actualConsumption =
                        calculatedConsumption.min(remaining);

                BigDecimal newConsumed =
                        activeQuota.getConsumedLitres()
                                .add(actualConsumption);

                activeQuota.setConsumedLitres(newConsumed);

                if (newConsumed.compareTo(
                        activeQuota.getQuotaLitres()) >= 0) {

                    activeQuota.setStatus("EXHAUSTED");
                }

                waterQuotaRepository.save(activeQuota);
            }

            flow.setStatus("STOPPED");
            flow.setStoppedAt(stoppedAt);
        }

        waterFlowRepository.saveAll(activeFlows);
    }

    // Get latest canal water-level reading
    @Transactional(readOnly = true)
    public CanalWaterLevelResponse getLatestWaterLevel() {

        CanalWaterLevel latest =
                canalWaterLevelRepository
                        .findTopByOrderByRecordedAtDesc()
                        .orElse(null);

        if (latest == null) {
            return null;
        }

        return mapToResponse(latest);
    }

    // Get complete canal water-level history
    @Transactional(readOnly = true)
    public List<CanalWaterLevelResponse> getWaterLevelHistory() {

        return canalWaterLevelRepository
                .findAllByOrderByRecordedAtDesc()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Convert entity into response DTO
    private CanalWaterLevelResponse mapToResponse(
            CanalWaterLevel level) {

        return new CanalWaterLevelResponse(
                level.getId(),
                level.getLevelPercentage(),
                level.getRecordedAt()
        );
    }
}
