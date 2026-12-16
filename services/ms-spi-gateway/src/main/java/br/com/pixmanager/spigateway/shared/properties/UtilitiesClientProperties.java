package br.com.pixmanager.spigateway.shared.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "pix.utilities")
public record UtilitiesClientProperties(String baseUrl) {}
