package br.com.pixmanager.spigateway.shared.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** ISPB da instituição: NUNCA literal no código. */
@ConfigurationProperties(prefix = "pix.institution")
public record InstitutionProperties(String ispb) {

    public InstitutionProperties {
        if (ispb == null || !ispb.matches("[0-9]{8}")) {
            throw new IllegalStateException("pix.institution.ispb é obrigatório (8 dígitos)");
        }
    }
}
