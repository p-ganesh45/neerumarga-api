
package com.neerumarga.neerumarga_api.repository;

import com.neerumarga.neerumarga_api.entity.SystemControl;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface SystemControlRepository
        extends JpaRepository<SystemControl, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM SystemControl s WHERE s.id = :id")
    Optional<SystemControl> findByIdWithLock(
            @Param("id") Long id
    );
}
