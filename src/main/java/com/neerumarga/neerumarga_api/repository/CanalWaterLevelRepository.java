package com.neerumarga.neerumarga_api.repository;

import com.neerumarga.neerumarga_api.entity.CanalWaterLevel;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CanalWaterLevelRepository
        extends JpaRepository<CanalWaterLevel, Long> {

    // Get the latest canal water-level reading
    Optional<CanalWaterLevel> findTopByOrderByRecordedAtDesc();

    // Get complete canal water-level history
    List<CanalWaterLevel> findAllByOrderByRecordedAtDesc();
}
