package br.com.pixmanager.ledger.api.rest.reservation.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record ReserveRequest(@NotBlank String idempotencyKey, @NotNull UUID accountId, @NotNull BigDecimal amount,
                             String purpose) {}
