package br.com.pixmanager.ledger.core.port.out.persistence;

import br.com.pixmanager.ledger.core.domain.entity.Account;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

public interface AccountPersistencePortOut {

    void createIfAbsent(UUID accountId, String holderName, BigDecimal initialBalance);

    Optional<Account> findById(UUID accountId);

    /** Atômico: só bloqueia se a conta está ativa e há saldo disponível. */
    boolean hold(UUID accountId, BigDecimal amount);

    void release(UUID accountId, BigDecimal amount);

    void debitHeld(UUID accountId, BigDecimal amount);

    void credit(UUID accountId, BigDecimal amount);
}
