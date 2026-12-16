package br.com.pixmanager.utilitarios.infrastructure.bootstrap;

import br.com.pixmanager.utilitarios.core.port.in.mockdata.LoadMockDataUseCase;
import br.com.pixmanager.utilitarios.shared.properties.UtilitiesProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.Duration;

/** Carrega os dados fictícios, insistindo enquanto ledger/DICT ainda sobem. */
@Component
public class MockDataLoader {

    private static final Logger log = LoggerFactory.getLogger(MockDataLoader.class);

    private final LoadMockDataUseCase mockData;
    private final boolean enabled;

    public MockDataLoader(LoadMockDataUseCase mockData, UtilitiesProperties properties) {
        this.mockData = mockData;
        this.enabled = properties.loadOnStartup();
    }

    @EventListener(ApplicationReadyEvent.class)
    public void load() {
        if (enabled) {
            Thread.ofVirtual().start(this::loadUntilSuccess);
        }
    }

    private void loadUntilSuccess() {
        while (true) {
            try {
                mockData.load();
                log.info("Dados fictícios carregados no core-ledger e no DICT");
                return;
            } catch (RuntimeException exception) {
                log.warn("Aguardando core-ledger/DICT: {}", exception.getMessage());
                try {
                    Thread.sleep(Duration.ofSeconds(3));
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }
    }
}
