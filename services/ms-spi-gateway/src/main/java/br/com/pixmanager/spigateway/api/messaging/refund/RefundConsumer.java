package br.com.pixmanager.spigateway.api.messaging.refund;

import br.com.pixmanager.events.v1.RefundEvent;
import br.com.pixmanager.spigateway.core.port.in.settlement.SettleRefundUseCase;
import br.com.pixmanager.spigateway.shared.messaging.DltMetrics;
import br.com.pixmanager.spigateway.shared.messaging.PixKafkaListener;
import br.com.pixmanager.spigateway.shared.util.AvroPayloadDecoder;
import io.github.springwolf.core.asyncapi.annotations.AsyncListener;
import io.github.springwolf.core.asyncapi.annotations.AsyncOperation;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.stereotype.Component;

/** BR-SPI-05: só a devolução com saldo já reservado vai ao SPI. */
@Component
public class RefundConsumer {

    public static final String TOPIC = "pix.refund.v1";
    public static final String CONSUMER_GROUP = "ms-spi-gateway.refund";

    private final SettleRefundUseCase settleRefund;
    private final AvroPayloadDecoder decoder;
    private final DltMetrics dltMetrics;

    public RefundConsumer(SettleRefundUseCase settleRefund, AvroPayloadDecoder decoder, DltMetrics dltMetrics) {
        this.settleRefund = settleRefund;
        this.decoder = decoder;
        this.dltMetrics = dltMetrics;
    }

    @PixKafkaListener(topic = TOPIC, group = CONSUMER_GROUP)
    @AsyncListener(operation = @AsyncOperation(channelName = TOPIC, description = "Devolução a enviar ao SPI (pacs.004)",
            payloadType = RefundEvent.class))
    public void onRefund(ConsumerRecord<String, byte[]> record) {
        RefundEvent event = decoder.decode(record.topic(), record.value(), RefundEvent.class);
        if ("RefundReserved".equals(event.getEnvelope().getEventType()) && event.getRtrId() != null) {
            settleRefund.settle(event.getRtrId(), event.getEndToEndId());
        }
    }

    @DltHandler
    public void onDeadLetter(ConsumerRecord<String, byte[]> record) {
        dltMetrics.onDeadLetter(record);
    }
}
