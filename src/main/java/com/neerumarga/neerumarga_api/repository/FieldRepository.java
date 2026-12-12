
package com.neerumarga.neerumarga_api.repository;

import com.neerumarga.neerumarga_api.entity.Field;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface FieldRepository extends JpaRepository<Field, Long> {

    List<Field> findByFarmerId(Long farmerId);

    Optional<Field> findByFieldNo(String fieldNo);

    boolean existsByFieldNo(String fieldNo);

    @Query(value = "SELECT nextval('field_number_seq')", nativeQuery = true)
    Long getNextFieldNumber();
}
