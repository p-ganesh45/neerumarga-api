
package com.neerumarga.neerumarga_api.service;

import com.neerumarga.neerumarga_api.dto.CreateWaterQuotaRequest;
import com.neerumarga.neerumarga_api.dto.ConsumeWaterRequest;
import com.neerumarga.neerumarga_api.dto.WaterQuotaResponse;
import com.neerumarga.neerumarga_api.dto.TransferWaterQuotaRequest;
import com.neerumarga.neerumarga_api.dto.TransferWaterQuotaResponse;
import com.neerumarga.neerumarga_api.dto.WaterQuotaTransferHistoryResponse;

import com.neerumarga.neerumarga_api.entity.Field;
import com.neerumarga.neerumarga_api.entity.User;
import com.neerumarga.neerumarga_api.entity.WaterQuota;
import com.neerumarga.neerumarga_api.entity.WaterQuotaTransfer;

import com.neerumarga.neerumarga_api.repository.FieldRepository;
import com.neerumarga.neerumarga_api.repository.UserRepository;
import com.neerumarga.neerumarga_api.repository.WaterQuotaRepository;
import com.neerumarga.neerumarga_api.repository.WaterQuotaTransferRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@Service
public class WaterQuotaService {

    private static final BigDecimal DEFAULT_QUOTA =
            new BigDecimal("25000.00");

    private final WaterQuotaRepository waterQuotaRepository;
    private final FieldRepository fieldRepository;
    private final UserRepository userRepository;
    private final WaterQuotaTransferRepository transferRepository;

    public WaterQuotaService(
            WaterQuotaRepository waterQuotaRepository,
            FieldRepository fieldRepository,
            UserRepository userRepository,
            WaterQuotaTransferRepository transferRepository) {

        this.waterQuotaRepository = waterQuotaRepository;
        this.fieldRepository = fieldRepository;
        this.userRepository = userRepository;
        this.transferRepository = transferRepository;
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

    // Allocate water quota manually to a field
    @Transactional
    public WaterQuotaResponse allocateQuota(
            CreateWaterQuotaRequest request) {

        User farmer = getLoggedInFarmer();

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
                    "You are not allowed to allocate quota to this field"
            );
        }

        if (waterQuotaRepository
                .findByFieldIdAndStatus(field.getId(), "ACTIVE")
                .isPresent()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This field already has an active water quota"
            );
        }

        WaterQuota quota = new WaterQuota();

        quota.setField(field);
        quota.setQuotaLitres(DEFAULT_QUOTA);
        quota.setConsumedLitres(BigDecimal.ZERO);
        quota.setStatus("ACTIVE");

        WaterQuota savedQuota =
                waterQuotaRepository.save(quota);

        return mapToResponse(savedQuota);
    }

    // Automatically allocate default quota to a newly registered field
    @Transactional
    public void allocateDefaultQuotaForNewField(Field field) {

        if (waterQuotaRepository
                .findByFieldIdAndStatus(field.getId(), "ACTIVE")
                .isPresent()) {

            return;
        }

        WaterQuota quota = new WaterQuota();

        quota.setField(field);
        quota.setQuotaLitres(DEFAULT_QUOTA);
        quota.setConsumedLitres(BigDecimal.ZERO);
        quota.setStatus("ACTIVE");

        waterQuotaRepository.save(quota);
    }

    // Get all water quotas belonging to logged-in farmer
    @Transactional(readOnly = true)
    public List<WaterQuotaResponse> getMyQuotas() {

        User farmer = getLoggedInFarmer();

        return waterQuotaRepository
                .findByFieldFarmerId(farmer.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ADMIN: Get all farmers' water quotas
    @Transactional(readOnly = true)
    public List<WaterQuotaResponse> getAllQuotasForAdmin() {

        return waterQuotaRepository
                .findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Record water consumption
    @Transactional
    public WaterQuotaResponse consumeWater(
            Long quotaId,
            ConsumeWaterRequest request) {

        User farmer = getLoggedInFarmer();

        WaterQuota quota = waterQuotaRepository
                .findByIdWithLock(quotaId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Water quota not found"
                ));

        if (!Objects.equals(
                quota.getField().getFarmer().getId(),
                farmer.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not allowed to use this water quota"
            );
        }

        if (!"ACTIVE".equals(quota.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Water quota is not active"
            );
        }

        BigDecimal litres = request.getLitres();

        BigDecimal remaining = quota.getQuotaLitres()
                .subtract(quota.getConsumedLitres());

        if (litres.compareTo(remaining) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Consumption exceeds remaining water quota"
            );
        }

        BigDecimal newConsumed = quota.getConsumedLitres()
                .add(litres);

        quota.setConsumedLitres(newConsumed);

        if (newConsumed.compareTo(quota.getQuotaLitres()) >= 0) {
            quota.setStatus("EXHAUSTED");
        }

        WaterQuota savedQuota =
                waterQuotaRepository.save(quota);

        return mapToResponse(savedQuota);
    }

    // Transfer unused water quota to another farmer
    @Transactional
    public TransferWaterQuotaResponse transferQuota(
            Long senderQuotaId,
            TransferWaterQuotaRequest request) {

        User farmer = getLoggedInFarmer();

        Long recipientQuotaId = request.getRecipientQuotaId();

        if (senderQuotaId.equals(recipientQuotaId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot transfer quota to the same quota"
            );
        }

        // Lock both quota records in ascending ID order
        Long firstId = Math.min(senderQuotaId, recipientQuotaId);
        Long secondId = Math.max(senderQuotaId, recipientQuotaId);

        WaterQuota firstQuota = waterQuotaRepository
                .findByIdWithLock(firstId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Water quota not found"
                ));

        WaterQuota secondQuota = waterQuotaRepository
                .findByIdWithLock(secondId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Water quota not found"
                ));

        WaterQuota senderQuota =
                senderQuotaId.equals(firstId)
                        ? firstQuota : secondQuota;

        WaterQuota recipientQuota =
                recipientQuotaId.equals(firstId)
                        ? firstQuota : secondQuota;

        // Verify sender ownership
        if (!Objects.equals(
                senderQuota.getField().getFarmer().getId(),
                farmer.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not allowed to transfer this water quota"
            );
        }

        // Destination must belong to another farmer
        if (Objects.equals(
                senderQuota.getField().getFarmer().getId(),
                recipientQuota.getField().getFarmer().getId())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Water quota can only be transferred to another farmer"
            );
        }

        // Both quotas must be active
        if (!"ACTIVE".equals(senderQuota.getStatus())
                || !"ACTIVE".equals(recipientQuota.getStatus())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Both water quotas must be active"
            );
        }

        Field senderField = senderQuota.getField();
        Field recipientField = recipientQuota.getField();

        // Basic location check
        String senderLocation = senderField.getLocation();
        String recipientLocation = recipientField.getLocation();

        if (senderLocation == null
                || recipientLocation == null
                || !senderLocation.trim().equalsIgnoreCase(
                recipientLocation.trim())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Water can only be transferred between fields with the same recorded location"
            );
        }

        BigDecimal litres = request.getLitres();

        if (litres == null
                || litres.compareTo(BigDecimal.ZERO) <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Transfer litres must be greater than zero"
            );
        }

        // Calculate sender's remaining quota
        BigDecimal senderRemaining = senderQuota.getQuotaLitres()
                .subtract(senderQuota.getConsumedLitres());

        if (litres.compareTo(senderRemaining) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Transfer exceeds sender's remaining water quota"
            );
        }

        // Reduce sender's total quota
        BigDecimal newSenderQuota = senderQuota.getQuotaLitres()
                .subtract(litres);

        senderQuota.setQuotaLitres(newSenderQuota);

        // Increase recipient's total quota
        BigDecimal newRecipientQuota = recipientQuota.getQuotaLitres()
                .add(litres);

        recipientQuota.setQuotaLitres(newRecipientQuota);

        // Exhaust sender quota if no remaining water exists
        if (newSenderQuota.compareTo(
                senderQuota.getConsumedLitres()) <= 0) {

            senderQuota.setStatus("EXHAUSTED");
        }

        // Save both quota updates
        waterQuotaRepository.save(senderQuota);
        waterQuotaRepository.save(recipientQuota);

        // Save transfer history in the same transaction
        WaterQuotaTransfer transfer = new WaterQuotaTransfer();

        transfer.setSenderQuota(senderQuota);
        transfer.setRecipientQuota(recipientQuota);
        transfer.setTransferredLitres(litres);

        transferRepository.save(transfer);

        return new TransferWaterQuotaResponse(
                litres,
                mapToResponse(senderQuota),
                mapToResponse(recipientQuota)
        );
    }

    // Get incoming and outgoing transfer history
    @Transactional(readOnly = true)
    public List<WaterQuotaTransferHistoryResponse> getMyTransferHistory() {

        User farmer = getLoggedInFarmer();

        return transferRepository
                .findMyTransferHistory(farmer.getId())
                .stream()
                .map(transfer -> new WaterQuotaTransferHistoryResponse(
                        transfer.getId(),
                        transfer.getSenderQuota().getField().getFieldNo(),
                        transfer.getRecipientQuota().getField().getFieldNo(),
                        transfer.getTransferredLitres(),
                        transfer.getTransferredAt()
                ))
                .toList();
    }

    // Convert entity into response DTO
    private WaterQuotaResponse mapToResponse(WaterQuota quota) {

        BigDecimal remaining = quota.getQuotaLitres()
                .subtract(quota.getConsumedLitres());

        if (remaining.compareTo(BigDecimal.ZERO) < 0) {
            remaining = BigDecimal.ZERO;
        }

        return new WaterQuotaResponse(
                quota.getId(),
                quota.getField().getFieldNo(),
                quota.getField().getFieldName(),
                quota.getQuotaLitres(),
                quota.getConsumedLitres(),
                remaining,
                quota.getStatus(),
                quota.getCycleStartedAt()
        );
    }
}
