package br.com.pixmanager.dictgateway.api.rest.recovery.dto.request;

import jakarta.validation.constraints.NotBlank;

public record FundsRecoveryRequest(@NotBlank String endToEndId, String type, String description, int layer) {}
