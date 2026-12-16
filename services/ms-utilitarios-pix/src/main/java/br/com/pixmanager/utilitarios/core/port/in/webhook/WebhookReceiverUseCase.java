package br.com.pixmanager.utilitarios.core.port.in.webhook;

import br.com.pixmanager.utilitarios.core.domain.entity.WebhookDelivery;

public interface WebhookReceiverUseCase {

    void receive(String mode, String timestamp, String signature, String body);

    WebhookDelivery last();
}
