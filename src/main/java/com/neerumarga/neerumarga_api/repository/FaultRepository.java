
package com.neerumarga.neerumarga_api.repository;

import com.neerumarga.neerumarga_api.entity.Fault;
import com.neerumarga.neerumarga_api.entity.FaultStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FaultRepository extends JpaRepository<Fault, Long> {

    List<Fault> findByFieldIdOrderByDetectedAtDesc(Long fieldId);

    List<Fault> findByStatusOrderByDetectedAtDesc(FaultStatus status);

    List<Fault> findAllByOrderByDetectedAtDesc();

    List<Fault> findByFieldFarmerIdOrderByDetectedAtDesc(Long farmerId);

    boolean existsByFieldIdAndStatus(Long fieldId, FaultStatus status);
}
