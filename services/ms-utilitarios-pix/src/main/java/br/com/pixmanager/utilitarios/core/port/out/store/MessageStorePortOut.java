package br.com.pixmanager.utilitarios.core.port.out.store;

import br.com.pixmanager.utilitarios.core.domain.entity.OtpMessage;
import br.com.pixmanager.utilitarios.core.domain.entity.WebhookDelivery;

import java.util.Optional;

public interface MessageStorePortOut {

    void save(OtpMessage message);

    Optional<OtpMessage> lastOtp(String destination);

    void save(WebhookDelivery delivery);

    Optional<WebhookDelivery> lastWebhook();
}
