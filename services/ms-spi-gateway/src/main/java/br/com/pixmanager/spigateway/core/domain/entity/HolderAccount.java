package br.com.pixmanager.spigateway.core.domain.entity;

import java.util.UUID;

public record HolderAccount(UUID accountId, String name, String documentType, String document, String ispb, String branch,
                            String number, String type) {}
