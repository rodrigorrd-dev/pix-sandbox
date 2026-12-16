package br.com.pixmanager.ledger.core.port.in.account;

import java.math.BigDecimal;
import java.util.UUID;

public interface CreditPixUseCase {

    /** Idempotente por {@code endToEndId}; {@code false} = já creditado. */
    boolean credit(UUID accountId, BigDecimal amount, String endToEndId);
}
