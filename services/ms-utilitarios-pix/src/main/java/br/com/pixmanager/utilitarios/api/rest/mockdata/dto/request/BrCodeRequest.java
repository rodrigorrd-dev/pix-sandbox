package br.com.pixmanager.utilitarios.api.rest.mockdata.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record BrCodeRequest(@NotBlank String key, @Positive BigDecimal amount, @NotBlank String name, String city) {}
