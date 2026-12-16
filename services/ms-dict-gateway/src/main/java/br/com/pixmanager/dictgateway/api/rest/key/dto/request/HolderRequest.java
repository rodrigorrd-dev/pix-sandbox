package br.com.pixmanager.dictgateway.api.rest.key.dto.request;

import jakarta.validation.constraints.NotBlank;

public record HolderRequest(String documentType, @NotBlank String document, @NotBlank String name) {}
