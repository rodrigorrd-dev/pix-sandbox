package br.com.pixmanager.utilitarios.api.rest.otp.dto.request;

import jakarta.validation.constraints.NotBlank;

public record OtpRequest(@NotBlank String channel, @NotBlank String destination, @NotBlank String code, long validForSeconds) {}
