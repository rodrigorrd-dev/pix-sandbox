package br.com.pixmanager.ledger.core.port.in.reservation;

import java.math.BigDecimal;
import java.util.UUID;

public interface ReserveFundsUseCase {

    /** @return ledgerRef; repetir a mesma chave devolve o mesmo valor. */
    String reserve(ReserveFundsCommand command);

    record ReserveFundsCommand(String idempotencyKey, UUID accountId, BigDecimal amount, String purpose) {}
}
