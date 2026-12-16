package br.com.pixmanager.dictgateway.api.rest.key.dto.request;

import jakarta.validation.constraints.NotBlank;

public record AccountRequest(@NotBlank String ispb, @NotBlank String branch, @NotBlank String number, @NotBlank String type) {}
