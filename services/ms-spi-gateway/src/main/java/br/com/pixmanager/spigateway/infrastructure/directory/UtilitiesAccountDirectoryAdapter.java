package br.com.pixmanager.spigateway.infrastructure.directory;

import br.com.pixmanager.spigateway.core.domain.entity.HolderAccount;
import br.com.pixmanager.spigateway.core.port.out.directory.AccountDirectoryPortOut;
import br.com.pixmanager.spigateway.infrastructure.rest.support.GatewayHttp;
import br.com.pixmanager.spigateway.shared.properties.UtilitiesClientProperties;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.Optional;
import java.util.UUID;

/** Dados do titular no ms-utilitarios-pix. 404 = desconhecido; falha técnica sobe e o consumer retenta. */
@Component
public class UtilitiesAccountDirectoryAdapter implements AccountDirectoryPortOut {

    private static final String DEPENDENCY = "utilities";

    private final RestClient http;
    private final CircuitBreaker breaker;

    public UtilitiesAccountDirectoryAdapter(RestClient.Builder builder, UtilitiesClientProperties properties,
                                            CircuitBreakerRegistry registry) {
        this.http = builder.baseUrl(properties.baseUrl()).build();
        this.breaker = registry.circuitBreaker(DEPENDENCY);
    }

    @Override
    public Optional<HolderAccount> find(UUID accountId) {
        return GatewayHttp.call(breaker, DEPENDENCY, () -> {
            try {
                return Optional.ofNullable(http.get().uri("/mock/v1/accounts/{id}", accountId).retrieve().body(HolderAccount.class));
            } catch (HttpClientErrorException.NotFound exception) {
                return Optional.empty();
            }
        });
    }
}
