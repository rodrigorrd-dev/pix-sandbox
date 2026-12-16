package br.com.pixmanager.ledger.core.application.service.account;

import br.com.pixmanager.ledger.core.domain.entity.Account;
import br.com.pixmanager.ledger.core.domain.entity.Posting;
import br.com.pixmanager.ledger.core.domain.enums.PostingDirection;
import br.com.pixmanager.ledger.core.port.in.account.CreditPixUseCase;
import br.com.pixmanager.ledger.core.port.in.account.OpenAccountUseCase;
import br.com.pixmanager.ledger.core.port.in.account.QueryAccountUseCase;
import br.com.pixmanager.ledger.core.port.out.persistence.AccountPersistencePortOut;
import br.com.pixmanager.ledger.core.port.out.persistence.PostingPersistencePortOut;
import br.com.pixmanager.ledger.shared.constant.ErrorCodes;
import br.com.pixmanager.ledger.shared.exception.NotFoundException;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;
import java.util.UUID;

/** BR-LDG-05 e 06. */
public class AccountService implements OpenAccountUseCase, QueryAccountUseCase, CreditPixUseCase {

    private final AccountPersistencePortOut accounts;
    private final PostingPersistencePortOut postings;
    private final Clock clock;

    public AccountService(AccountPersistencePortOut accounts, PostingPersistencePortOut postings, Clock clock) {
        this.accounts = accounts;
        this.postings = postings;
        this.clock = clock;
    }

    @Override
    public Account open(UUID accountId, String holderName, BigDecimal initialBalance) {
        accounts.createIfAbsent(accountId, holderName, initialBalance);
        return find(accountId);
    }

    @Override
    public Account find(UUID accountId) {
        return accounts.findById(accountId)
                .orElseThrow(() -> new NotFoundException(ErrorCodes.NOT_FOUND, "Conta não encontrada."));
    }

    @Override
    public List<Posting> statement(UUID accountId) {
        find(accountId);
        return postings.findLatestByAccount(accountId);
    }

    @Override
    public boolean credit(UUID accountId, BigDecimal amount, String endToEndId) {
        find(accountId);
        if (!postings.insertIfAbsent(new Posting(accountId, amount, PostingDirection.CREDIT, endToEndId, clock.instant()))) {
            return false;
        }
        accounts.credit(accountId, amount);
        return true;
    }
}
