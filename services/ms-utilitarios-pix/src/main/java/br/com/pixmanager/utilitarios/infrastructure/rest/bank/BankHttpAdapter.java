package br.com.pixmanager.utilitarios.infrastructure.rest.bank;

import br.com.pixmanager.utilitarios.core.domain.entity.MockAccount;
import br.com.pixmanager.utilitarios.core.port.out.bank.BankPortOut;
import br.com.pixmanager.utilitarios.infrastructure.rest.support.GatewayHttp;
import br.com.pixmanager.utilitarios.shared.properties.UtilitiesProperties;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Component
public class BankHttpAdapter implements BankPortOut {

    private final RestClient ledger;
    private final RestClient dict;
    private final CircuitBreaker ledgerBreaker;
    private final CircuitBreaker dictBreaker;

    public BankHttpAdapter(RestClient.Builder builder, UtilitiesProperties properties, CircuitBreakerRegistry registry) {
        this.ledger = builder.clone().baseUrl(properties.ledgerUrl()).build();
        this.dict = builder.clone().baseUrl(properties.dictUrl()).build();
        this.ledgerBreaker = registry.circuitBreaker("core-ledger");
        this.dictBreaker = registry.circuitBreaker("dict-gateway");
    }

    @Override
    public void openAccount(MockAccount a) {
        GatewayHttp.call(ledgerBreaker, "core-ledger", () -> ledger.post().uri("/ledger/v1/accounts")
                .body(Map.of("accountId", a.accountId(), "holderName", a.name(), "initialBalance", a.initialBalance()))
                .retrieve().toBodilessEntity());
    }

    @Override
    public void registerKey(MockAccount a) {
        GatewayHttp.call(dictBreaker, "dict-gateway", () -> dict.post().uri("/dict/v1/entries")
                .body(Map.of("keyType", a.keyType(), "key", a.key(),
                        "account", Map.of("ispb", a.ispb(), "branch", a.branch(), "number", a.number(), "type", a.type()),
                        "holder", Map.of("documentType", a.documentType(), "document", a.document(), "name", a.name())))
                .retrieve().toBodilessEntity());
    }
}
