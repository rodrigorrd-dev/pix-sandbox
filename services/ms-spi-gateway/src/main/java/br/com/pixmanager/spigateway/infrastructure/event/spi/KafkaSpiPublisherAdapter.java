package br.com.pixmanager.spigateway.infrastructure.event.spi;

import br.com.pixmanager.events.v1.SpiPaymentSettled;
import br.com.pixmanager.events.v1.SpiPaymentStatus;
import br.com.pixmanager.events.v1.SpiRefundStatus;
import br.com.pixmanager.events.v1.SpiValueComponent;
import br.com.pixmanager.spigateway.core.domain.entity.HolderAccount;
import br.com.pixmanager.spigateway.core.domain.entity.SettledPix;
import br.com.pixmanager.spigateway.core.domain.enums.SettlementStatus;
import br.com.pixmanager.spigateway.core.port.out.event.SpiPublisherPortOut;
import br.com.pixmanager.spigateway.shared.constant.ErrorCodes;
import br.com.pixmanager.spigateway.shared.exception.IntegrationException;
import br.com.pixmanager.spigateway.shared.properties.SchemaRegistryProperties;
import io.confluent.kafka.serializers.KafkaAvroSerializer;
import org.apache.avro.specific.SpecificRecord;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Component
public class KafkaSpiPublisherAdapter implements SpiPublisherPortOut {

    public static final String PAYMENT_STATUS = "pix.spi.payment-status.v1";
    public static final String PAYMENT_SETTLED = "pix.spi.payment-settled.v1";
    public static final String REFUND_STATUS = "pix.spi.refund-status.v1";

    private final KafkaTemplate<String, byte[]> kafka;
    private final KafkaAvroSerializer serializer = new KafkaAvroSerializer();
    private final Clock clock;

    public KafkaSpiPublisherAdapter(KafkaTemplate<String, byte[]> kafka, Clock clock, SchemaRegistryProperties registry) {
        this.kafka = kafka;
        this.clock = clock;
        serializer.configure(Map.of("schema.registry.url", registry.schemaRegistryUrl(), "avro.use.logical.type.converters", true,
                "auto.register.schemas", registry.autoRegisterSchemas(), "use.latest.version", !registry.autoRegisterSchemas()),
                false);
    }

    @Override
    public void paymentStatus(String messageId, String endToEndId, SettlementStatus status, String reasonCode) {
        send(PAYMENT_STATUS, endToEndId, SpiPaymentStatus.newBuilder().setMessageId(messageId).setEndToEndId(endToEndId)
                .setStatus(status.name()).setReasonCode(reasonCode).setOccurredAt(clock.instant()).build());
    }

    @Override
    public void paymentSettled(SettledPix pix) {
        HolderAccount payer = pix.payer();
        var component = SpiValueComponent.newBuilder().setType("ORIGINAL").setAmount(pix.amount()).build();
        var builder = SpiPaymentSettled.newBuilder().setMessageId(pix.messageId()).setEndToEndId(pix.endToEndId())
                .setTxid(pix.txid()).setAmount(pix.amount()).setSettledAt(clock.instant()).setReceiverIspb(pix.receiverIspb())
                .setReceiverBranch(pix.receiverBranch()).setReceiverAccount(pix.receiverAccount())
                .setReceiverAccountType(pix.receiverAccountType()).setComponents(List.of(component));
        if (payer != null) {
            builder.setPayerDocumentType(payer.documentType()).setPayerDocument(payer.document()).setPayerName(payer.name())
                    .setPayerIspb(payer.ispb()).setPayerBranch(payer.branch()).setPayerAccount(payer.number())
                    .setPayerAccountType(payer.type());
        }
        send(PAYMENT_SETTLED, pix.endToEndId(), builder.build());
    }

    @Override
    public void refundStatus(String messageId, String rtrId, String endToEndId, SettlementStatus status) {
        send(REFUND_STATUS, rtrId, SpiRefundStatus.newBuilder().setMessageId(messageId).setRtrId(rtrId)
                .setEndToEndId(endToEndId).setStatus(status.name()).setOccurredAt(clock.instant()).build());
    }

    /** Síncrono: se o broker não confirmar, o consumer falha e o retry cuida. */
    private void send(String topic, String key, SpecificRecord record) {
        try {
            kafka.send(topic, key, serializer.serialize(topic, record)).get(10, TimeUnit.SECONDS);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw failure(topic, exception);
        } catch (Exception exception) {
            throw failure(topic, exception);
        }
    }

    private static IntegrationException failure(String topic, Exception cause) {
        return new IntegrationException(ErrorCodes.DEPENDENCY_FAILURE, "Falha ao publicar em " + topic, cause);
    }
}
