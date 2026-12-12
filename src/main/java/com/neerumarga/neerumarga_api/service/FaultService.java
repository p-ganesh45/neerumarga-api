
package com.neerumarga.neerumarga_api.service;

import com.neerumarga.neerumarga_api.dto.AlertMessage;
import com.neerumarga.neerumarga_api.dto.CreateFaultRequest;
import com.neerumarga.neerumarga_api.dto.FaultResponse;
import com.neerumarga.neerumarga_api.entity.*;
import com.neerumarga.neerumarga_api.repository.*;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
public class FaultService {

    private final FaultRepository faultRepository;
    private final FieldRepository fieldRepository;
    private final UserRepository userRepository;
    private final WaterFlowRepository waterFlowRepository;
    private final WaterFlowService waterFlowService;
    private final AlertService alertService;

    public FaultService(
            FaultRepository faultRepository,
            FieldRepository fieldRepository,
            UserRepository userRepository,
            WaterFlowRepository waterFlowRepository,
            WaterFlowService waterFlowService,
            AlertService alertService) {

        this.faultRepository = faultRepository;
        this.fieldRepository = fieldRepository;
        this.userRepository = userRepository;
        this.waterFlowRepository = waterFlowRepository;
        this.waterFlowService = waterFlowService;
        this.alertService = alertService;
    }

    private User getLoggedInFarmer() {

        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));
    }

    @Transactional
    public FaultResponse reportFault(CreateFaultRequest request) {

        User farmer = getLoggedInFarmer();

        Field field = fieldRepository.findById(request.getFieldId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Field not found"));

        if (!Objects.equals(field.getFarmer().getId(), farmer.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not allowed to report faults for this field");
        }

        Fault fault = new Fault();
        fault.setField(field);
        fault.setFaultType(request.getFaultType());
        fault.setDescription(request.getDescription());
        fault.setStatus(FaultStatus.ACTIVE);

        Fault savedFault = faultRepository.save(fault);

        // Automatically stop active water flow
        waterFlowRepository.findByFieldIdAndStatus(field.getId(), "ACTIVE")
                .ifPresent(activeFlow ->
                        waterFlowService.stopWaterFlow(activeFlow.getId()));

        // Broadcast real-time fault alert
        AlertMessage alert = new AlertMessage(
                savedFault.getFaultType().name(),
                savedFault.getDescription(),
                field.getId(),
                field.getFieldNo()
        );

        alertService.sendAlert(alert);

        return new FaultResponse(savedFault);
    }

    // Farmer: View own fault history
    @Transactional(readOnly = true)
    public List<FaultResponse> getMyFaults() {

        User farmer = getLoggedInFarmer();

        return faultRepository
                .findByFieldFarmerIdOrderByDetectedAtDesc(farmer.getId())
                .stream()
                .map(FaultResponse::new)
                .toList();
    }

    // Admin: View all farmers' faults
    @Transactional(readOnly = true)
    public List<FaultResponse> getAllFaults() {

        return faultRepository
                .findAllByOrderByDetectedAtDesc()
                .stream()
                .map(FaultResponse::new)
                .toList();
    }

    // Farmer: Resolve own fault
    @Transactional
    public FaultResponse resolveFault(Long faultId) {

        User farmer = getLoggedInFarmer();

        Fault fault = faultRepository.findById(faultId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Fault not found"));

        if (!Objects.equals(
                fault.getField().getFarmer().getId(),
                farmer.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not allowed to resolve this fault");
        }

        return markFaultResolved(fault);
    }

    // Admin: Resolve any farmer's fault
    @Transactional
    public FaultResponse resolveFaultByAdmin(Long faultId) {

        Fault fault = faultRepository.findById(faultId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Fault not found"));

        return markFaultResolved(fault);
    }

    private FaultResponse markFaultResolved(Fault fault) {

        if (fault.getStatus() == FaultStatus.RESOLVED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Fault is already resolved");
        }

        fault.setStatus(FaultStatus.RESOLVED);
        fault.setResolvedAt(LocalDateTime.now());

        return new FaultResponse(faultRepository.save(fault));
    }
}
