package br.com.pixmanager.ledger.infrastructure.persistence.repository;

import br.com.pixmanager.ledger.infrastructure.persistence.entity.AccountEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.UUID;

public interface AccountRepository extends JpaRepository<AccountEntity, UUID> {

    @Modifying(clearAutomatically = true)
    @Query(value = "INSERT INTO account (id, holder_name, balance) VALUES (:id, :name, :balance) ON CONFLICT DO NOTHING",
            nativeQuery = true)
    void insertIfAbsent(@Param("id") UUID id, @Param("name") String name, @Param("balance") BigDecimal balance);

    @Modifying(clearAutomatically = true)
    @Query("update AccountEntity a set a.held = a.held + :amount "
            + "where a.id = :id and a.active = true and a.balance - a.held >= :amount")
    int hold(@Param("id") UUID id, @Param("amount") BigDecimal amount);

    @Modifying(clearAutomatically = true)
    @Query("update AccountEntity a set a.held = a.held - :amount where a.id = :id")
    void release(@Param("id") UUID id, @Param("amount") BigDecimal amount);

    @Modifying(clearAutomatically = true)
    @Query("update AccountEntity a set a.held = a.held - :amount, a.balance = a.balance - :amount where a.id = :id")
    void debitHeld(@Param("id") UUID id, @Param("amount") BigDecimal amount);

    @Modifying(clearAutomatically = true)
    @Query("update AccountEntity a set a.balance = a.balance + :amount where a.id = :id")
    void credit(@Param("id") UUID id, @Param("amount") BigDecimal amount);
}
