package br.com.pixmanager.utilitarios.infrastructure.store;

import br.com.pixmanager.utilitarios.core.domain.entity.OtpMessage;
import br.com.pixmanager.utilitarios.core.domain.entity.WebhookDelivery;
import br.com.pixmanager.utilitarios.core.port.out.store.MessageStorePortOut;
import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;

/** Memória, de propósito: são só mensagens de teste. Guarda os 50 últimos códigos. */
@Component
public class InMemoryMessageStoreAdapter implements MessageStorePortOut {

    private final Deque<OtpMessage> messages = new ArrayDeque<>();
    private volatile WebhookDelivery webhook;

    @Override
    public synchronized void save(OtpMessage message) {
        messages.addFirst(message);
        while (messages.size() > 50) {
            messages.removeLast();
        }
    }

    @Override
    public synchronized Optional<OtpMessage> lastOtp(String destination) {
        return messages.stream().filter(message -> message.destination().equals(destination)).findFirst();
    }

    @Override
    public void save(WebhookDelivery delivery) {
        this.webhook = delivery;
    }

    @Override
    public Optional<WebhookDelivery> lastWebhook() {
        return Optional.ofNullable(webhook);
    }
}
