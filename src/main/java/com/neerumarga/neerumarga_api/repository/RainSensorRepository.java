
package com.neerumarga.neerumarga_api.repository;

import com.neerumarga.neerumarga_api.entity.RainSensor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RainSensorRepository
        extends JpaRepository<RainSensor, Long> {

    Optional<RainSensor> findTopByOrderByRecordedAtDesc();
}
