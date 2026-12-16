package br.com.pixmanager.ledger.shared.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** {@code simulations}: gatilhos de desenvolvimento (BR-LDG-07); desligado por padrão. */
@ConfigurationProperties(prefix = "pix.ledger")
public record LedgerProperties(boolean simulations) {}
