package br.com.pixmanager.ledger.core.domain.entity;

import br.com.pixmanager.ledger.core.domain.enums.PostingDirection;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Lançamento do extrato. {@code reference} é o e2eId/rtrId que originou o movimento. */
public record Posting(UUID accountId, BigDecimal amount, PostingDirection direction, String reference, Instant createdAt) {}
