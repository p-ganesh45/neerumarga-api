
package com.neerumarga.neerumarga_api.repository;

import com.neerumarga.neerumarga_api.entity.WaterQuotaTransfer;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface WaterQuotaTransferRepository
        extends JpaRepository<WaterQuotaTransfer, Long> {

    List<WaterQuotaTransfer> findBySenderQuotaId(Long senderQuotaId);

    List<WaterQuotaTransfer> findByRecipientQuotaId(Long recipientQuotaId);

    @Query("""
           SELECT t FROM WaterQuotaTransfer t
           WHERE t.senderQuota.field.farmer.id = :farmerId
           OR t.recipientQuota.field.farmer.id = :farmerId
           ORDER BY t.transferredAt DESC
           """)
    List<WaterQuotaTransfer> findMyTransferHistory(
            @Param("farmerId") Long farmerId
    );
}
