package br.com.pixmanager.utilitarios.infrastructure;

import br.com.pixmanager.utilitarios.core.domain.entity.MockAccount;
import br.com.pixmanager.utilitarios.infrastructure.bootstrap.MockDataLoader;
import br.com.pixmanager.utilitarios.infrastructure.rest.bank.BankHttpAdapter;
import br.com.pixmanager.utilitarios.shared.exception.DependencyUnavailableException;
import br.com.pixmanager.utilitarios.shared.exception.IntegrationException;
import br.com.pixmanager.utilitarios.shared.properties.UtilitiesProperties;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.nio.file.Path;
import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class BankLoadingTest {

    private static UtilitiesProperties properties(boolean loadOnStartup) {
        return new UtilitiesProperties("12345678", 0, Path.of("c"), Path.of("k"), "http://ledger", "http://dict", "", loadOnStartup);
    }

    @Test
    @DisplayName("BR-UTL-01 abre a conta no core-ledger e registra a chave no DICT; falha é técnica")
    void opensAndRegisters() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        CircuitBreakerRegistry breakers = CircuitBreakerRegistry.ofDefaults();
        BankHttpAdapter bank = new BankHttpAdapter(builder, properties(false), breakers);
        MockAccount account = MockAccount.dataset("12345678").getFirst();
        server.expect(requestTo("http://ledger/ledger/v1/accounts")).andRespond(withSuccess());
        server.expect(requestTo("http://dict/dict/v1/entries")).andRespond(withSuccess());
        server.expect(requestTo("http://ledger/ledger/v1/accounts")).andRespond(withStatus(HttpStatus.BAD_GATEWAY));

        bank.openAccount(account);
        bank.registerKey(account);
        assertThatThrownBy(() -> bank.openAccount(account)).isInstanceOf(IntegrationException.class);
        server.verify();

        breakers.circuitBreaker("dict-gateway").transitionToOpenState();
        assertThatThrownBy(() -> bank.registerKey(account)).isInstanceOf(DependencyUnavailableException.class);
    }

    @Test
    @DisplayName("BR-UTL-01 repete a carga até os serviços responderem")
    void retriesUntilItWorks() throws InterruptedException {
        AtomicInteger attempts = new AtomicInteger();
        CountDownLatch loaded = new CountDownLatch(1);
        new MockDataLoader(() -> {
            if (attempts.incrementAndGet() == 1) {
                throw new IllegalStateException("ledger ainda subindo");
            }
            loaded.countDown();
        }, properties(true)).load();

        assertThat(loaded.await(Duration.ofSeconds(15).toMillis(), TimeUnit.MILLISECONDS)).isTrue();
        assertThat(attempts).hasValue(2);
    }

    @Test
    @DisplayName("BR-UTL-01 a carga pode ser desligada")
    void disabled() {
        AtomicInteger attempts = new AtomicInteger();
        new MockDataLoader(attempts::incrementAndGet, properties(false)).load();
        assertThat(attempts).hasValue(0);
    }
}
