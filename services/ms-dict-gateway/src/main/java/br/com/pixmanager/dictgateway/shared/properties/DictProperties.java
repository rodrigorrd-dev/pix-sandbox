package br.com.pixmanager.dictgateway.shared.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** {@code externalFallback}: chave desconhecida = "outro banco" (BR-DICT-06); desligado por padrão. */
@ConfigurationProperties(prefix = "pix.dict")
public record DictProperties(boolean externalFallback) {}
