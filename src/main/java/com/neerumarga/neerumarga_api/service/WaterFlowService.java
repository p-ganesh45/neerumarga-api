
package com.neerumarga.neerumarga_api.service;

import com.neerumarga.neerumarga_api.dto.StartWaterFlowRequest;
import com.neerumarga.neerumarga_api.dto.WaterFlowResponse;
import com.neerumarga.neerumarga_api.entity.CanalWaterLevel;
import com.neerumarga.neerumarga_api.entity.FaultStatus;
import com.neerumarga.neerumarga_api.entity.Field;
import com.neerumarga.neerumarga_api.entity.RainSensor;
import com.neerumarga.neerumarga_api.entity.User;
import com.neerumarga.neerumarga_api.entity.WaterFlow;
import com.neerumarga.neerumarga_api.entity.WaterQuota;
import com.neerumarga.neerumarga_api.repository.CanalWaterLevelRepository;
import com.neerumarga.neerumarga_api.repository.FaultRepository;
import com.neerumarga.neerumarga_api.repository.FieldRepository;
import com.neerumarga.neerumarga_api.repository.RainSensorRepository;
import com.neerumarga.neerumarga_api.repository.SystemControlRepository;
import com.neerumarga.neerumarga_api.repository.UserRepository;
import com.neerumarga.neerumarga_api.repository.WaterFlowRepository;
import com.neerumarga.neerumarga_api.repository.WaterQuotaRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
public class WaterFlowService {

    private static final BigDecimal MAX_TOTAL_FLOW =
            new BigDecimal("1000.00");

    private static final BigDecimal MIN_CANAL_LEVEL =
            new BigDecimal("15.00");

    private final WaterFlowRepository waterFlowRepository;
    private final FieldRepository fieldRepository;
    private final UserRepository userRepository;
    private final WaterQuotaRepository waterQuotaRepository;
    private final CanalWaterLevelRepository canalWaterLevelRepository;
    private final SystemControlRepository systemControlRepository;
    private final RainSensorRepository rainSensorRepository;
    private final FaultRepository faultRepository;

    public WaterFlowService(
            WaterFlowRepository waterFlowRepository,
            FieldRepository fieldRepository,
            UserRepository userRepository,
            WaterQuotaRepository waterQuotaRepository,
            CanalWaterLevelRepository canalWaterLevelRepository,
            SystemControlRepository systemControlRepository,
            RainSensorRepository rainSensorRepository,
            FaultRepository faultRepository) {

        this.waterFlowRepository = waterFlowRepository;
        this.fieldRepository = fieldRepository;
        this.userRepository = userRepository;
        this.waterQuotaRepository = waterQuotaRepository;
        this.canalWaterLevelRepository = canalWaterLevelRepository;
        this.systemControlRepository = systemControlRepository;
        this.rainSensorRepository = rainSensorRepository;
        this.faultRepository = faultRepository;
    }

    private User getLoggedInFarmer() {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));
    }

    private void checkActiveFault(Long fieldId) {

        if (faultRepository.existsByFieldIdAndStatus(
                fieldId, FaultStatus.ACTIVE)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot start water flow while an active fault is reported for this field"
            );
        }
    }

    // Start water flow for a field
    @Transactional
    public WaterFlowResponse startWaterFlow(
            StartWaterFlowRequest request) {

        User farmer = getLoggedInFarmer();

        // RAIN INTERLOCK
        RainSensor latestRain = rainSensorRepository
                .findTopByOrderByRecordedAtDesc()
                .orElse(null);

        if (latestRain != null && latestRain.isRaining()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot start water flow while rain is detected"
            );
        }

        CanalWaterLevel latestLevel =
                canalWaterLevelRepository
                        .findTopByOrderByRecordedAtDesc()
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.CONFLICT,
                                "Cannot start water flow because canal water level has not been recorded"
                        ));

        if (latestLevel.getLevelPercentage()
                .compareTo(MIN_CANAL_LEVEL) < 0) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot start water flow. Canal water level is below 15%"
            );
        }

        Field field = fieldRepository.findByFieldNo(
                request.getFieldNo()
        ).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Field not found"
        ));

        if (!Objects.equals(
                field.getFarmer().getId(),
                farmer.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not allowed to start water flow for this field"
            );
        }

        // ACTIVE FAULT INTERLOCK
        checkActiveFault(field.getId());

        WaterQuota quota = waterQuotaRepository
                .findByFieldIdAndStatus(field.getId(), "ACTIVE")
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "This field does not have an active water quota"
                ));

        BigDecimal remaining = quota.getQuotaLitres()
                .subtract(quota.getConsumedLitres());

        if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No water quota remaining"
            );
        }

        // Lock the central system-control record
        systemControlRepository.findByIdWithLock(1L)
                .orElseThrow(() -> new IllegalStateException(
                        "System control record with ID 1 is missing"
                ));

        // Recheck rain status after acquiring the system lock
        latestRain = rainSensorRepository
                .findTopByOrderByRecordedAtDesc()
                .orElse(null);

        if (latestRain != null && latestRain.isRaining()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot start water flow while rain is detected"
            );
        }

        // Recheck active faults after acquiring the system lock
        checkActiveFault(field.getId());

        if (waterFlowRepository
                .findByFieldIdAndStatus(field.getId(), "ACTIVE")
                .isPresent()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Water flow is already active for this field"
            );
        }

        List<WaterFlow> activeFlows =
                waterFlowRepository.findByStatus("ACTIVE");

        BigDecimal currentTotalFlow = activeFlows.stream()
                .map(WaterFlow::getFlowRateLitresPerMinute)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal requestedFlow =
                request.getFlowRateLitresPerMinute();

        BigDecimal newTotalFlow =
                currentTotalFlow.add(requestedFlow);

        if (newTotalFlow.compareTo(MAX_TOTAL_FLOW) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Total system flow cannot exceed 1000 litres per minute"
            );
        }

        WaterFlow waterFlow = new WaterFlow();

        waterFlow.setField(field);
        waterFlow.setFlowRateLitresPerMinute(requestedFlow);
        waterFlow.setStatus("ACTIVE");
        waterFlow.setStartedAt(LocalDateTime.now());

        WaterFlow savedFlow =
                waterFlowRepository.save(waterFlow);

        return mapToResponse(savedFlow);
    }

    // Stop flow and automatically calculate water consumption
    @Transactional
    public WaterFlowResponse stopWaterFlow(Long flowId) {

        User farmer = getLoggedInFarmer();

        WaterFlow waterFlow = waterFlowRepository.findById(flowId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Water flow not found"
                ));

        if (!Objects.equals(
                waterFlow.getField().getFarmer().getId(),
                farmer.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not allowed to stop this water flow"
            );
        }

        if (!"ACTIVE".equals(waterFlow.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Water flow is already stopped"
            );
        }

        LocalDateTime stoppedAt = LocalDateTime.now();

        long durationMillis = Duration.between(
                waterFlow.getStartedAt(),
                stoppedAt
        ).toMillis();

        BigDecimal calculatedConsumption =
                waterFlow.getFlowRateLitresPerMinute()
                        .multiply(BigDecimal.valueOf(durationMillis))
                        .divide(
                                BigDecimal.valueOf(60000),
                                2,
                                RoundingMode.HALF_UP
                        );

        WaterQuota quota = waterQuotaRepository
                .findByFieldIdAndStatusWithLock(
                        waterFlow.getField().getId(),
                        "ACTIVE"
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "No active water quota found for this field"
                ));

        BigDecimal remaining = quota.getQuotaLitres()
                .subtract(quota.getConsumedLitres());

        if (remaining.compareTo(BigDecimal.ZERO) < 0) {
            remaining = BigDecimal.ZERO;
        }

        BigDecimal actualConsumption =
                calculatedConsumption.min(remaining);

        BigDecimal newConsumed =
                quota.getConsumedLitres().add(actualConsumption);

        quota.setConsumedLitres(newConsumed);

        if (newConsumed.compareTo(quota.getQuotaLitres()) >= 0) {
            quota.setStatus("EXHAUSTED");
        }

        waterQuotaRepository.save(quota);

        waterFlow.setStatus("STOPPED");
        waterFlow.setStoppedAt(stoppedAt);

        WaterFlow savedFlow =
                waterFlowRepository.save(waterFlow);

        return mapToResponse(savedFlow);
    }

    // Get all water flows belonging to logged-in farmer
    @Transactional(readOnly = true)
    public List<WaterFlowResponse> getMyWaterFlows() {

        User farmer = getLoggedInFarmer();

        return waterFlowRepository
                .findByFieldFarmerId(farmer.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ADMIN: Get all farmers' water flows
    @Transactional(readOnly = true)
    public List<WaterFlowResponse> getAllWaterFlows() {

        return waterFlowRepository
                .findAllByOrderByStartedAtDesc()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private WaterFlowResponse mapToResponse(WaterFlow flow) {

        return new WaterFlowResponse(
                flow.getId(),
                flow.getField().getFieldNo(),
                flow.getField().getFieldName(),
                flow.getFlowRateLitresPerMinute(),
                flow.getStatus(),
                flow.getStartedAt(),
                flow.getStoppedAt()
        );
    }
}
