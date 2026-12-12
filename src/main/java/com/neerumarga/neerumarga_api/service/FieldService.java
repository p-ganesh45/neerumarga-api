
package com.neerumarga.neerumarga_api.service;

import com.neerumarga.neerumarga_api.dto.CreateFieldRequest;
import com.neerumarga.neerumarga_api.dto.FieldResponse;

import com.neerumarga.neerumarga_api.entity.Field;
import com.neerumarga.neerumarga_api.entity.User;

import com.neerumarga.neerumarga_api.repository.FieldRepository;
import com.neerumarga.neerumarga_api.repository.UserRepository;
import com.neerumarga.neerumarga_api.repository.WaterQuotaRepository;
import com.neerumarga.neerumarga_api.repository.WaterFlowRepository;
import com.neerumarga.neerumarga_api.repository.FaultRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;

@Service
public class FieldService {

    private final FieldRepository fieldRepository;
    private final UserRepository userRepository;
    private final WaterQuotaRepository waterQuotaRepository;
    private final WaterFlowRepository waterFlowRepository;
    private final FaultRepository faultRepository;
    private final WaterQuotaService waterQuotaService;

    public FieldService(
            FieldRepository fieldRepository,
            UserRepository userRepository,
            WaterQuotaRepository waterQuotaRepository,
            WaterFlowRepository waterFlowRepository,
            FaultRepository faultRepository,
            WaterQuotaService waterQuotaService) {

        this.fieldRepository = fieldRepository;
        this.userRepository = userRepository;
        this.waterQuotaRepository = waterQuotaRepository;
        this.waterFlowRepository = waterFlowRepository;
        this.faultRepository = faultRepository;
        this.waterQuotaService = waterQuotaService;
    }

    // Get currently logged-in farmer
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

    // Register a new field and automatically allocate water quota
    @Transactional
    public FieldResponse createField(CreateFieldRequest request) {

        User farmer = getLoggedInFarmer();

        Long nextNumber = fieldRepository.getNextFieldNumber();
        String fieldNo = "FIELD-" + nextNumber;

        Field field = new Field();

        field.setFieldNo(fieldNo);
        field.setFieldName(request.getFieldName());
        field.setAreaInAcres(request.getAreaInAcres());
        field.setLocation(request.getLocation());
        field.setCropType(request.getCropType());
        field.setFarmer(farmer);

        // Save the new field
        Field savedField = fieldRepository.save(field);

        // Automatically allocate default 25,000 litre quota
        waterQuotaService.allocateDefaultQuotaForNewField(savedField);

        return mapToResponse(savedField);
    }

    // Get all fields belonging to logged-in farmer
    @Transactional(readOnly = true)
    public List<FieldResponse> getMyFields() {

        User farmer = getLoggedInFarmer();

        return fieldRepository.findByFarmerId(farmer.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Find a field using field number
    @Transactional(readOnly = true)
    public FieldResponse getFieldByNumber(String fieldNo) {

        User farmer = getLoggedInFarmer();

        Field field = fieldRepository.findByFieldNo(fieldNo)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Field not found"
                ));

        if (!Objects.equals(
                field.getFarmer().getId(),
                farmer.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not allowed to access this field"
            );
        }

        return mapToResponse(field);
    }

    // ADMIN: Get all registered fields
    @Transactional(readOnly = true)
    public List<FieldResponse> getAllFieldsForAdmin() {

        return fieldRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Delete a field belonging to the logged-in farmer
    @Transactional
    public void deleteMyField(Long fieldId) {

        User farmer = getLoggedInFarmer();

        Field field = fieldRepository.findById(fieldId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Field not found"
                ));

        // Verify ownership
        if (!Objects.equals(
                field.getFarmer().getId(),
                farmer.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not allowed to delete this field"
            );
        }

        // Do not delete fields with quota history
        if (!waterQuotaRepository.findByFieldId(fieldId).isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete this field because water quota records exist"
            );
        }

        // Do not delete fields with water-flow history
        if (!waterFlowRepository.findByFieldId(fieldId).isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete this field because water flow records exist"
            );
        }

        // Do not delete fields with fault history
        if (!faultRepository
                .findByFieldIdOrderByDetectedAtDesc(fieldId)
                .isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete this field because fault records exist"
            );
        }

        fieldRepository.delete(field);
    }

    // Convert Field entity into FieldResponse DTO
    private FieldResponse mapToResponse(Field field) {

        return new FieldResponse(
                field.getId(),
                field.getFieldNo(),
                field.getFieldName(),
                field.getAreaInAcres(),
                field.getLocation(),
                field.getCropType(),
                field.getCreatedAt()
        );
    }
}
