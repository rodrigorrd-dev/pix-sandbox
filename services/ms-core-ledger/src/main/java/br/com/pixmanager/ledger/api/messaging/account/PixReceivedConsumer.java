package br.com.pixmanager.ledger.api.messaging.account;

import br.com.pixmanager.events.v1.PixReceivedEvent;
import br.com.pixmanager.ledger.core.port.in.account.CreditPixUseCase;
import br.com.pixmanager.ledger.shared.messaging.DltMetrics;
import br.com.pixmanager.ledger.shared.messaging.PixKafkaListener;
import br.com.pixmanager.ledger.shared.util.AvroPayloadDecoder;
import io.github.springwolf.core.asyncapi.annotations.AsyncListener;
import io.github.springwolf.core.asyncapi.annotations.AsyncOperation;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.stereotype.Component;

import java.util.UUID;

/** BR-LDG-05: é aqui que o dinheiro cai na conta do recebedor. */
@Component
public class PixReceivedConsumer {

    public static final String TOPIC = "pix.received.v1";
    public static final String CONSUMER_GROUP = "ms-core-ledger.pix-received";
    private static final Logger log = LoggerFactory.getLogger(PixReceivedConsumer.class);

    private final CreditPixUseCase credit;
    private final AvroPayloadDecoder decoder;
    private final DltMetrics dltMetrics;

    public PixReceivedConsumer(CreditPixUseCase credit, AvroPayloadDecoder decoder, DltMetrics dltMetrics) {
        this.credit = credit;
        this.decoder = decoder;
        this.dltMetrics = dltMetrics;
    }

    @PixKafkaListener(topic = TOPIC, group = CONSUMER_GROUP)
    @AsyncListener(operation = @AsyncOperation(channelName = TOPIC, description = "Pix recebido e conciliado: crédito na conta",
            payloadType = PixReceivedEvent.class))
    public void onPixReceived(ConsumerRecord<String, byte[]> record) {
        PixReceivedEvent event = decoder.decode(record.topic(), record.value(), PixReceivedEvent.class);
        UUID accountId = UUID.fromString(String.valueOf(event.getReceiverAccountId()));
        boolean credited = credit.credit(accountId, event.getAmount(), event.getEndToEndId());
        log.info("Pix recebido e2e={} creditado={}", event.getEndToEndId(), credited);
    }

    @DltHandler
    public void onDeadLetter(ConsumerRecord<String, byte[]> record) {
        dltMetrics.onDeadLetter(record);
    }
}
