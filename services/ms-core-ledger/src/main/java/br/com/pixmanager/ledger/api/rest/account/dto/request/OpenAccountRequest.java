package br.com.pixmanager.ledger.api.rest.account.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.util.UUID;

public record OpenAccountRequest(@NotNull UUID accountId, @NotBlank String holderName,
                                 @NotNull @PositiveOrZero BigDecimal initialBalance) {}
