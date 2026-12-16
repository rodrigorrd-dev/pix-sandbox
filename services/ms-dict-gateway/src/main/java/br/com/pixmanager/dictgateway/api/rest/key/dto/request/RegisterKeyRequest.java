package br.com.pixmanager.dictgateway.api.rest.key.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RegisterKeyRequest(@NotBlank String keyType, @NotBlank String key, @NotNull @Valid AccountRequest account,
                                 @NotNull @Valid HolderRequest holder) {}
