package br.com.pixmanager.spigateway.shared.config;

import br.com.pixmanager.spigateway.core.application.service.settlement.ConfigureSettlementService;
import br.com.pixmanager.spigateway.core.application.service.settlement.ReceiveExternalPixService;
import br.com.pixmanager.spigateway.core.application.service.settlement.SettlePaymentService;
import br.com.pixmanager.spigateway.core.application.service.settlement.SettleRefundService;
import br.com.pixmanager.spigateway.core.domain.entity.AutoSettlement;
import br.com.pixmanager.spigateway.core.port.in.settlement.ConfigureSettlementUseCase;
import br.com.pixmanager.spigateway.core.port.in.settlement.ReceiveExternalPixUseCase;
import br.com.pixmanager.spigateway.core.port.in.settlement.SettlePaymentUseCase;
import br.com.pixmanager.spigateway.core.port.in.settlement.SettleRefundUseCase;
import br.com.pixmanager.spigateway.core.port.out.directory.AccountDirectoryPortOut;
import br.com.pixmanager.spigateway.core.port.out.event.SpiPublisherPortOut;
import br.com.pixmanager.spigateway.shared.properties.InstitutionProperties;
import br.com.pixmanager.spigateway.shared.properties.SettlementProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/** Services do core são classes puras: viram bean aqui (sem transação: este serviço não tem banco). */
@Configuration
public class UseCaseConfig {

    @Bean
    AutoSettlement autoSettlement(SettlementProperties properties) {
        return new AutoSettlement(properties.autoSettle());
    }

    @Bean
    SettlePaymentUseCase settlePaymentUseCase(SpiPublisherPortOut publisher, AccountDirectoryPortOut directory,
                                              AutoSettlement automatic, InstitutionProperties institution) {
        return new SettlePaymentService(publisher, directory, automatic, institution.ispb());
    }

    @Bean
    SettleRefundUseCase settleRefundUseCase(SpiPublisherPortOut publisher, AutoSettlement automatic) {
        return new SettleRefundService(publisher, automatic);
    }

    @Bean
    ReceiveExternalPixUseCase receiveExternalPixUseCase(SpiPublisherPortOut publisher, AccountDirectoryPortOut directory,
                                                        InstitutionProperties institution, Clock clock) {
        return new ReceiveExternalPixService(publisher, directory, institution.ispb(), clock);
    }

    @Bean
    ConfigureSettlementUseCase configureSettlementUseCase(AutoSettlement automatic) {
        return new ConfigureSettlementService(automatic);
    }
}
