package br.com.pixmanager.ledger.core.domain.entity;

import java.math.BigDecimal;
import java.util.UUID;

/** Conta do core: {@code held} é o valor bloqueado por reservas ainda não decididas. */
public record Account(UUID accountId, String holderName, BigDecimal balance, BigDecimal held, boolean active) {

    public BigDecimal available() {
        return balance.subtract(held);
    }
}
