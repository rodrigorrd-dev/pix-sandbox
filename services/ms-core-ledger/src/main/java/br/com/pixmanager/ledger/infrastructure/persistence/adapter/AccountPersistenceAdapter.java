package br.com.pixmanager.ledger.infrastructure.persistence.adapter;

import br.com.pixmanager.ledger.core.domain.entity.Account;
import br.com.pixmanager.ledger.core.port.out.persistence.AccountPersistencePortOut;
import br.com.pixmanager.ledger.infrastructure.persistence.adapter.mapper.LedgerEntityMapper;
import br.com.pixmanager.ledger.infrastructure.persistence.repository.AccountRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@Component
public class AccountPersistenceAdapter implements AccountPersistencePortOut {

    private final AccountRepository repository;

    public AccountPersistenceAdapter(AccountRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public void createIfAbsent(UUID accountId, String holderName, BigDecimal initialBalance) {
        repository.insertIfAbsent(accountId, holderName, initialBalance);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Account> findById(UUID accountId) {
        return repository.findById(accountId).map(LedgerEntityMapper::toDomain);
    }

    @Override
    @Transactional
    public boolean hold(UUID accountId, BigDecimal amount) {
        return repository.hold(accountId, amount) == 1;
    }

    @Override
    @Transactional
    public void release(UUID accountId, BigDecimal amount) {
        repository.release(accountId, amount);
    }

    @Override
    @Transactional
    public void debitHeld(UUID accountId, BigDecimal amount) {
        repository.debitHeld(accountId, amount);
    }

    @Override
    @Transactional
    public void credit(UUID accountId, BigDecimal amount) {
        repository.credit(accountId, amount);
    }
}
