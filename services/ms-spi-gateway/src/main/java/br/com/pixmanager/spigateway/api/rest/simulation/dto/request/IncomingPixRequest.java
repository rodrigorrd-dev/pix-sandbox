package br.com.pixmanager.spigateway.api.rest.simulation.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.UUID;

public record IncomingPixRequest(@NotNull UUID accountId, @NotNull @Positive BigDecimal amount, String txid, String payerName) {}
