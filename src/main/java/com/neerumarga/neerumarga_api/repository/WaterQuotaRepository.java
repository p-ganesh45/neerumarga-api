
package com.neerumarga.neerumarga_api.repository;

import com.neerumarga.neerumarga_api.entity.WaterQuota;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface WaterQuotaRepository extends JpaRepository<WaterQuota, Long> {

    List<WaterQuota> findByFieldId(Long fieldId);

    Optional<WaterQuota> findByFieldIdAndStatus(
            Long fieldId,
            String status
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
           SELECT w FROM WaterQuota w
           WHERE w.field.id = :fieldId
           AND w.status = :status
           """)
    Optional<WaterQuota> findByFieldIdAndStatusWithLock(
            @Param("fieldId") Long fieldId,
            @Param("status") String status
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT w FROM WaterQuota w WHERE w.field.id = :fieldId")
    List<WaterQuota> findByFieldIdWithLock(
            @Param("fieldId") Long fieldId
    );

    List<WaterQuota> findByFieldFarmerId(Long farmerId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT w FROM WaterQuota w WHERE w.id = :id")
    Optional<WaterQuota> findByIdWithLock(
            @Param("id") Long id
    );
}
