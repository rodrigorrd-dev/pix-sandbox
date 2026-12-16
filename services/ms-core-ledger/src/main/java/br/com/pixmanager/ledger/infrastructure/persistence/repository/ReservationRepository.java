package br.com.pixmanager.ledger.infrastructure.persistence.repository;

import br.com.pixmanager.ledger.infrastructure.persistence.entity.ReservationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.UUID;

public interface ReservationRepository extends JpaRepository<ReservationEntity, String> {

    @Modifying(clearAutomatically = true)
    @Query(value = "INSERT INTO reservation (idempotency_key, ledger_ref, account_id, amount, purpose, status) "
            + "VALUES (:key, :ref, :account, :amount, :purpose, :status) ON CONFLICT DO NOTHING", nativeQuery = true)
    int insertIfAbsent(@Param("key") String key, @Param("ref") String ref, @Param("account") UUID account,
                       @Param("amount") BigDecimal amount, @Param("purpose") String purpose, @Param("status") String status);

    @Modifying(clearAutomatically = true)
    @Query("update ReservationEntity r set r.status = :status where r.idempotencyKey = :key and r.status = 'RESERVED'")
    int decide(@Param("key") String key, @Param("status") String status);
}
