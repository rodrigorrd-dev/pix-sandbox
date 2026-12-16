package br.com.pixmanager.utilitarios.shared.config;

import br.com.pixmanager.utilitarios.core.application.service.mockdata.MockDataService;
import br.com.pixmanager.utilitarios.core.application.service.otp.OtpInboxService;
import br.com.pixmanager.utilitarios.core.application.service.qr.BrCodeService;
import br.com.pixmanager.utilitarios.core.application.service.qr.QrPayloadService;
import br.com.pixmanager.utilitarios.core.application.service.webhook.WebhookReceiverService;
import br.com.pixmanager.utilitarios.core.domain.entity.MockAccount;
import br.com.pixmanager.utilitarios.core.port.in.otp.OtpInboxUseCase;
import br.com.pixmanager.utilitarios.core.port.in.qr.GenerateBrCodeUseCase;
import br.com.pixmanager.utilitarios.core.port.in.qr.QrPayloadUseCase;
import br.com.pixmanager.utilitarios.core.port.in.webhook.WebhookReceiverUseCase;
import br.com.pixmanager.utilitarios.core.port.out.bank.BankPortOut;
import br.com.pixmanager.utilitarios.core.port.out.qr.QrPayloadSignerPortOut;
import br.com.pixmanager.utilitarios.core.port.out.store.MessageStorePortOut;
import br.com.pixmanager.utilitarios.shared.properties.UtilitiesProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.util.Base64;

@Configuration
public class UseCaseConfig {

    /** Um único bean atende {@code LoadMockDataUseCase} e {@code QueryMockDataUseCase}. */
    @Bean
    MockDataService mockDataService(BankPortOut bank, UtilitiesProperties properties) {
        return new MockDataService(bank, MockAccount.dataset(properties.ispb()));
    }

    @Bean
    GenerateBrCodeUseCase generateBrCodeUseCase() {
        return new BrCodeService();
    }

    @Bean
    QrPayloadUseCase qrPayloadUseCase(QrPayloadSignerPortOut signer, Clock clock) {
        return new QrPayloadService(signer, clock);
    }

    @Bean
    OtpInboxUseCase otpInboxUseCase(MessageStorePortOut store) {
        return new OtpInboxService(store);
    }

    @Bean
    WebhookReceiverUseCase webhookReceiverUseCase(MessageStorePortOut store, UtilitiesProperties properties, Clock clock) {
        return new WebhookReceiverService(store, Base64.getDecoder().decode(properties.webhookSigningKeyBase64()), clock);
    }
}
