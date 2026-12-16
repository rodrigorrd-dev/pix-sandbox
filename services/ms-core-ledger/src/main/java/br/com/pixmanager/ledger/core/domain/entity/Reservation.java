package br.com.pixmanager.ledger.core.domain.entity;

import br.com.pixmanager.ledger.core.domain.enums.ReservationStatus;

import java.math.BigDecimal;
import java.util.UUID;

public record Reservation(String idempotencyKey, String ledgerRef, UUID accountId, BigDecimal amount, String purpose,
                          ReservationStatus status) {}
