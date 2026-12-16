package br.com.pixmanager.ledger.infrastructure.persistence.repository;

import br.com.pixmanager.ledger.infrastructure.persistence.entity.PostingEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface PostingRepository extends JpaRepository<PostingEntity, Long> {

    @Modifying(clearAutomatically = true)
    @Query(value = "INSERT INTO posting (account_id, amount, direction, reference, created_at) "
            + "VALUES (:account, :amount, :direction, :reference, :createdAt) ON CONFLICT DO NOTHING", nativeQuery = true)
    int insertIfAbsent(@Param("account") UUID account, @Param("amount") BigDecimal amount, @Param("direction") String direction,
                       @Param("reference") String reference, @Param("createdAt") Instant createdAt);

    List<PostingEntity> findTop100ByAccountIdOrderByIdDesc(UUID accountId);
}
