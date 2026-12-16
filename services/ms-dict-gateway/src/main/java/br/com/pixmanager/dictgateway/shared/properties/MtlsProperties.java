package br.com.pixmanager.dictgateway.shared.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Set;

/** CNs aceitos (docs/specs/05-mtls.md). Vazio = mTLS desligado. */
@ConfigurationProperties(prefix = "pix.mtls")
public record MtlsProperties(Set<String> allowedClients) {

    public MtlsProperties {
        allowedClients = allowedClients == null ? Set.of() : Set.copyOf(allowedClients);
    }
}
