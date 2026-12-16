package br.com.pixmanager.dictgateway.shared.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Autenticação é mTLS (docs/specs/05-mtls.md), não há Bearer a declarar. */
@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI openApi() {
        return new OpenAPI().info(new Info().title("ms-dict-gateway").version("1.0.0")
                .description("Peça simulada do Pix (docs/specs). Erros em application/problem+json (RFC 9457)."));
    }
}
