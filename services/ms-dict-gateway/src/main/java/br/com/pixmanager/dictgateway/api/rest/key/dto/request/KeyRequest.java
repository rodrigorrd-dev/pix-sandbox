package br.com.pixmanager.dictgateway.api.rest.key.dto.request;

import jakarta.validation.constraints.NotBlank;

public record KeyRequest(String keyType, @NotBlank String key) {}
