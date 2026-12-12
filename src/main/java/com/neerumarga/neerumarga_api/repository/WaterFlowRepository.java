
package com.neerumarga.neerumarga_api.repository;

import com.neerumarga.neerumarga_api.entity.WaterFlow;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WaterFlowRepository
        extends JpaRepository<WaterFlow, Long> {

    List<WaterFlow> findByFieldId(Long fieldId);

    Optional<WaterFlow> findByFieldIdAndStatus(
            Long fieldId,
            String status
    );

    List<WaterFlow> findByFieldFarmerId(Long farmerId);

    // Find all water flows with a particular status
    List<WaterFlow> findByStatus(String status);

    // ADMIN: Get all water flows, newest first
    List<WaterFlow> findAllByOrderByStartedAtDesc();
}
