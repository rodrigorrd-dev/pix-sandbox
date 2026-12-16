package br.com.pixmanager.spigateway.infrastructure;

import br.com.pixmanager.spigateway.infrastructure.directory.UtilitiesAccountDirectoryAdapter;
import br.com.pixmanager.spigateway.shared.exception.DependencyUnavailableException;
import br.com.pixmanager.spigateway.shared.exception.IntegrationException;
import br.com.pixmanager.spigateway.shared.properties.UtilitiesClientProperties;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class UtilitiesAccountDirectoryAdapterTest {

    private final RestClient.Builder builder = RestClient.builder();
    private final MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    private final CircuitBreakerRegistry breakers = CircuitBreakerRegistry.ofDefaults();
    private final UtilitiesAccountDirectoryAdapter directory =
            new UtilitiesAccountDirectoryAdapter(builder, new UtilitiesClientProperties("http://utl"), breakers);
    private final UUID id = UUID.randomUUID();

    @Test
    @DisplayName("BR-SPI-02 os dados do pagador vêm do ms-utilitarios-pix; conta desconhecida segue sem documento")
    void findsHolder() {
        server.expect(requestTo("http://utl/mock/v1/accounts/" + id))
                .andRespond(withSuccess("{\"name\":\"Fulano\",\"document\":\"52998224725\"}", MediaType.APPLICATION_JSON));
        server.expect(requestTo("http://utl/mock/v1/accounts/" + id)).andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThat(directory.find(id)).get().extracting("name").isEqualTo("Fulano");
        assertThat(directory.find(id)).isEmpty();
    }

    @Test
    @DisplayName("NFR-03 5xx é falha técnica e circuito aberto é indisponibilidade")
    void technicalFailures() {
        server.expect(requestTo("http://utl/mock/v1/accounts/" + id)).andRespond(withStatus(HttpStatus.BAD_GATEWAY));
        assertThatThrownBy(() -> directory.find(id)).isInstanceOf(IntegrationException.class);

        breakers.circuitBreaker("utilities").transitionToOpenState();
        assertThatThrownBy(() -> directory.find(id)).isInstanceOf(DependencyUnavailableException.class);
    }
}
