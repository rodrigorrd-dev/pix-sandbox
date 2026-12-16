package br.com.pixmanager.dictgateway.shared.config;

import br.com.pixmanager.dictgateway.core.application.service.key.DictKeyService;
import br.com.pixmanager.dictgateway.core.application.service.recovery.FundsRecoveryService;
import br.com.pixmanager.dictgateway.core.port.in.key.DeleteKeyUseCase;
import br.com.pixmanager.dictgateway.core.port.in.key.LookupKeyUseCase;
import br.com.pixmanager.dictgateway.core.port.in.key.RegisterKeyUseCase;
import br.com.pixmanager.dictgateway.core.port.in.recovery.FundsRecoveryUseCase;
import br.com.pixmanager.dictgateway.core.port.out.persistence.DictEntryPersistencePortOut;
import br.com.pixmanager.dictgateway.core.port.out.persistence.FundsRecoveryPersistencePortOut;
import br.com.pixmanager.dictgateway.shared.properties.DictProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import java.time.Clock;

import static br.com.pixmanager.dictgateway.shared.config.TransactionalUseCases.wrap;

@Configuration
public class UseCaseConfig {

    @Bean
    RegisterKeyUseCase registerKeyUseCase(DictEntryPersistencePortOut entries, DictProperties properties, Clock clock,
                                          PlatformTransactionManager tx) {
        return wrap(RegisterKeyUseCase.class, new DictKeyService(entries, properties.externalFallback(), clock), tx);
    }

    @Bean
    DeleteKeyUseCase deleteKeyUseCase(DictEntryPersistencePortOut entries, DictProperties properties, Clock clock,
                                      PlatformTransactionManager tx) {
        return wrap(DeleteKeyUseCase.class, new DictKeyService(entries, properties.externalFallback(), clock), tx);
    }

    @Bean
    LookupKeyUseCase lookupKeyUseCase(DictEntryPersistencePortOut entries, DictProperties properties, Clock clock,
                                      PlatformTransactionManager tx) {
        return wrap(LookupKeyUseCase.class, new DictKeyService(entries, properties.externalFallback(), clock), tx);
    }

    @Bean
    FundsRecoveryUseCase fundsRecoveryUseCase(FundsRecoveryPersistencePortOut recoveries, PlatformTransactionManager tx) {
        return wrap(FundsRecoveryUseCase.class, new FundsRecoveryService(recoveries), tx);
    }
}
