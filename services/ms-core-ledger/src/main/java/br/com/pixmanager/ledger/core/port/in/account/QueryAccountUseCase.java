package br.com.pixmanager.ledger.core.port.in.account;

import br.com.pixmanager.ledger.core.domain.entity.Account;
import br.com.pixmanager.ledger.core.domain.entity.Posting;

import java.util.List;
import java.util.UUID;

public interface QueryAccountUseCase {

    Account find(UUID accountId);

    List<Posting> statement(UUID accountId);
}
