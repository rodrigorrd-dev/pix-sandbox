package br.com.pixmanager.utilitarios.shared.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.nio.file.Path;

/**
 * {@code externalPort}: porta dos "terceiros" (webhook e QR), com o certificado autoassinado {@code certificate}/{@code privateKey}
 * (SÓ dev).
 */
@ConfigurationProperties(prefix = "pix.utilities")
public record UtilitiesProperties(String ispb, int externalPort, Path certificate, Path privateKey, String ledgerUrl,
                                  String dictUrl, String webhookSigningKeyBase64, boolean loadOnStartup) {}
