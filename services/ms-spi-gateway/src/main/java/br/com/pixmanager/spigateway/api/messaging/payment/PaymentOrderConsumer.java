package br.com.pixmanager.spigateway.api.messaging.payment;

import br.com.pixmanager.events.v1.PaymentOrderEvent;
import br.com.pixmanager.spigateway.core.domain.entity.PaymentInstruction;
import br.com.pixmanager.spigateway.core.port.in.settlement.SettlePaymentUseCase;
import br.com.pixmanager.spigateway.shared.messaging.DltMetrics;
import br.com.pixmanager.spigateway.shared.messaging.PixKafkaListener;
import br.com.pixmanager.spigateway.shared.util.AvroPayloadDecoder;
import io.github.springwolf.core.asyncapi.annotations.AsyncListener;
import io.github.springwolf.core.asyncapi.annotations.AsyncOperation;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.stereotype.Component;

import java.util.UUID;

/** BR-SPI-01: a ordem com saldo reservado é a que vai ao SPI. */
@Component
public class PaymentOrderConsumer {

    public static final String TOPIC = "pix.payment.v1";
    public static final String CONSUMER_GROUP = "ms-spi-gateway.payment";

    private final SettlePaymentUseCase settlePayment;
    private final AvroPayloadDecoder decoder;
    private final DltMetrics dltMetrics;

    public PaymentOrderConsumer(SettlePaymentUseCase settlePayment, AvroPayloadDecoder decoder, DltMetrics dltMetrics) {
        this.settlePayment = settlePayment;
        this.decoder = decoder;
        this.dltMetrics = dltMetrics;
    }

    @PixKafkaListener(topic = TOPIC, group = CONSUMER_GROUP)
    @AsyncListener(operation = @AsyncOperation(channelName = TOPIC, description = "Ordem a enviar ao SPI (pacs.008)",
            payloadType = PaymentOrderEvent.class))
    public void onPaymentOrder(ConsumerRecord<String, byte[]> record) {
        PaymentOrderEvent event = decoder.decode(record.topic(), record.value(), PaymentOrderEvent.class);
        if (!"RESERVED".equals(event.getStatus())) {
            return;
        }
        settlePayment.settle(new PaymentInstruction(event.getEndToEndId(),
                UUID.fromString(String.valueOf(event.getPayerAccountId())), event.getAmount(), event.getDestinationIspb(),
                event.getDestinationBranch(), event.getDestinationAccount(), event.getDestinationAccountType(), event.getTxid()));
    }

    @DltHandler
    public void onDeadLetter(ConsumerRecord<String, byte[]> record) {
        dltMetrics.onDeadLetter(record);
    }
}
