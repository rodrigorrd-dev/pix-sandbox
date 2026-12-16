package br.com.pixmanager.spigateway.shared.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "pix.kafka")
public record SchemaRegistryProperties(String schemaRegistryUrl, boolean autoRegisterSchemas) {}
