package br.com.pixmanager.ledger.core.port.in.account;

import br.com.pixmanager.ledger.core.domain.entity.Account;

import java.math.BigDecimal;
import java.util.UUID;

public interface OpenAccountUseCase {

    /** Cria se não existir; nunca altera saldo existente. */
    Account open(UUID accountId, String holderName, BigDecimal initialBalance);
}
