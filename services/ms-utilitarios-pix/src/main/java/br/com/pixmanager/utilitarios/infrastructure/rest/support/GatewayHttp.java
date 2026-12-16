package br.com.pixmanager.utilitarios.infrastructure.rest.support;

import br.com.pixmanager.utilitarios.shared.constant.ErrorCodes;
import br.com.pixmanager.utilitarios.shared.exception.DependencyUnavailableException;
import br.com.pixmanager.utilitarios.shared.exception.IntegrationException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.util.function.Supplier;

/** Circuit breaker por dependência e tradução das falhas técnicas, como no ms-pix-manager. */
public final class GatewayHttp {

    private GatewayHttp() {}

    public static <T> T call(CircuitBreaker breaker, String dependency, Supplier<T> action) {
        try {
            return breaker.executeSupplier(action);
        } catch (CallNotPermittedException exception) {
            throw new DependencyUnavailableException("Circuito de " + dependency + " aberto", exception);
        } catch (ResourceAccessException | HttpServerErrorException exception) {
            throw new IntegrationException(ErrorCodes.DEPENDENCY_FAILURE, dependency + " indisponível", exception);
        }
    }
}
