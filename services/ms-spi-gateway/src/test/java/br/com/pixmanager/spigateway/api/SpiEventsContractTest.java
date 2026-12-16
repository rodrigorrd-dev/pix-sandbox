package br.com.pixmanager.spigateway.api;

import br.com.pixmanager.spigateway.api.messaging.payment.PaymentOrderConsumer;
import br.com.pixmanager.spigateway.api.messaging.refund.RefundConsumer;
import br.com.pixmanager.spigateway.core.application.service.settlement.SettlePaymentService;
import br.com.pixmanager.spigateway.core.application.service.settlement.SettleRefundService;
import br.com.pixmanager.spigateway.core.domain.entity.AutoSettlement;
import br.com.pixmanager.spigateway.core.domain.entity.HolderAccount;
import br.com.pixmanager.spigateway.infrastructure.event.spi.KafkaSpiPublisherAdapter;
import br.com.pixmanager.spigateway.shared.exception.BusinessException;
import br.com.pixmanager.spigateway.shared.exception.IntegrationException;
import br.com.pixmanager.spigateway.shared.messaging.DltMetrics;
import br.com.pixmanager.spigateway.shared.properties.SchemaRegistryProperties;
import br.com.pixmanager.spigateway.shared.util.AvroPayloadDecoder;
import br.com.pixmanager.events.v1.EventEnvelope;
import br.com.pixmanager.events.v1.PaymentOrderEvent;
import br.com.pixmanager.events.v1.RefundEvent;
import br.com.pixmanager.events.v1.SpiPaymentSettled;
import br.com.pixmanager.events.v1.SpiPaymentStatus;
import br.com.pixmanager.events.v1.SpiRefundStatus;
import io.confluent.kafka.serializers.KafkaAvroSerializer;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.apache.avro.specific.SpecificRecord;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Do evento Avro que o ms publica até os eventos Avro que o SPI simulado devolve (registry em memória). */
class SpiEventsContractTest {

    private static final String REGISTRY = "mock://spi-contract";

    private record Sent(String topic, String key, Object event) {}

    private final List<Sent> sent = new ArrayList<>();
    private final AvroPayloadDecoder decoder = new AvroPayloadDecoder(REGISTRY, "");
    private final DltMetrics dlt = new DltMetrics(new SimpleMeterRegistry());

    @SuppressWarnings("unchecked")
    private KafkaSpiPublisherAdapter publisher() {
        KafkaTemplate<String, byte[]> kafka = mock(KafkaTemplate.class);
        when(kafka.send(anyString(), anyString(), any(byte[].class))).thenAnswer(call -> {
            String topic = call.getArgument(0);
            Class<?> type = topic.contains("payment-status") ? SpiPaymentStatus.class
                    : topic.contains("refund") ? SpiRefundStatus.class : SpiPaymentSettled.class;
            sent.add(new Sent(topic, call.getArgument(1), decoder.decode(topic, call.getArgument(2), type)));
            return CompletableFuture.completedFuture(null);
        });
        return new KafkaSpiPublisherAdapter(kafka, Clock.systemUTC(), new SchemaRegistryProperties(REGISTRY, true));
    }

    private PaymentOrderConsumer payments() {
        var holder = new HolderAccount(UUID.randomUUID(), "Fulano", "CPF", "52998224725", "12345678", "0001", "100001", "CACC");
        var service = new SettlePaymentService(publisher(), id -> Optional.of(holder), new AutoSettlement(true), "12345678");
        return new PaymentOrderConsumer(service, decoder, dlt);
    }

    private static EventEnvelope envelope(String type) {
        return EventEnvelope.newBuilder().setEventId(UUID.randomUUID()).setIspb("12345678").setEventType(type)
                .setOccurredAt(Instant.now()).setAggregateId("a").build();
    }

    private static ConsumerRecord<String, byte[]> record(String topic, SpecificRecord event) {
        try (KafkaAvroSerializer serializer = new KafkaAvroSerializer()) {
            serializer.configure(Map.of("schema.registry.url", REGISTRY, "avro.use.logical.type.converters", true), false);
            return new ConsumerRecord<>(topic, 0, 0, "k", serializer.serialize(topic, event));
        }
    }

    private static ConsumerRecord<String, byte[]> order(String status) {
        return record(PaymentOrderConsumer.TOPIC, PaymentOrderEvent.newBuilder().setEnvelope(envelope("Payment"))
                .setPaymentOrderId(UUID.randomUUID()).setPayerAccountId(UUID.randomUUID()).setStatus(status)
                .setAmount(new BigDecimal("50.00")).setEndToEndId("E123").setDestinationIspb("12345678")
                .setDestinationBranch("0001").setDestinationAccount("100002").setDestinationAccountType("CACC").build());
    }

    private static ConsumerRecord<String, byte[]> refund(String eventType, String rtrId) {
        return record(RefundConsumer.TOPIC, RefundEvent.newBuilder().setEnvelope(envelope(eventType)).setRefundId(UUID.randomUUID())
                .setClientRefundId("c1").setEndToEndId("E123").setRtrId(rtrId).setAmount(new BigDecimal("10.00"))
                .setNature("ORIGINAL").setStatus("EM_PROCESSAMENTO").build());
    }

    private List<String> messageIds() {
        return sent.stream().map(s -> switch (s.event()) {
            case SpiPaymentStatus status -> status.getMessageId();
            case SpiPaymentSettled settled -> settled.getMessageId();
            case SpiRefundStatus status -> status.getMessageId();
            default -> throw new IllegalStateException();
        }).map(String::valueOf).toList();
    }

    @Test
    @DisplayName("BR-SPI-01 ordem RESERVED gera SENT e SETTLED no tópico de status, com key = endToEndId")
    void reservedOrderIsSettled() {
        payments().onPaymentOrder(order("RESERVED"));

        assertThat(sent).extracting(Sent::topic).containsExactly("pix.spi.payment-status.v1", "pix.spi.payment-status.v1",
                "pix.spi.payment-settled.v1");
        assertThat(sent).extracting(Sent::key).containsOnly("E123");
        assertThat(sent).filteredOn(s -> s.event() instanceof SpiPaymentStatus)
                .extracting(s -> String.valueOf(((SpiPaymentStatus) s.event()).getStatus())).containsExactly("SENT", "SETTLED");
    }

    @Test
    @DisplayName("BR-SPI-01 outros status da ordem são ignorados")
    void otherStatusesAreIgnored() {
        PaymentOrderConsumer consumer = payments();
        for (String status : List.of("VALIDATED", "SENT_TO_SPI", "SETTLED", "REJECTED")) {
            consumer.onPaymentOrder(order(status));
        }
        assertThat(sent).isEmpty();
    }

    @Test
    @DisplayName("BR-SPI-06 a reentrega repete os mesmos messageId, que o inbox do ms descarta")
    void redeliveryKeepsMessageIds() {
        PaymentOrderConsumer consumer = payments();
        ConsumerRecord<String, byte[]> delivery = order("RESERVED");
        consumer.onPaymentOrder(delivery);
        consumer.onPaymentOrder(delivery);

        List<String> ids = messageIds();
        assertThat(ids.subList(0, 3)).containsExactly("spi-E123-SENT", "spi-E123-SETTLED", "spi-E123-IN");
        assertThat(ids.subList(3, 6)).isEqualTo(ids.subList(0, 3));
    }

    @Test
    @DisplayName("BR-SPI-05 só RefundReserved com rtrId é liquidado")
    void onlyReservedRefunds() {
        var consumer = new RefundConsumer(new SettleRefundService(publisher(), new AutoSettlement(true)), decoder, dlt);
        consumer.onRefund(refund("RefundRequested", "D1"));
        consumer.onRefund(refund("RefundReserved", null));
        assertThat(sent).isEmpty();

        consumer.onRefund(refund("RefundReserved", "D1"));

        assertThat(messageIds()).containsExactly("spi-D1-SETTLED");
    }

    @Test
    @DisplayName("NFR-05 payload que não é Avro é erro de negócio (DLT); falha ao publicar é técnica (retry)")
    void errorKinds() {
        var broken = new ConsumerRecord<>(PaymentOrderConsumer.TOPIC, 0, 0, "k", new byte[]{1, 2, 3});
        assertThatThrownBy(() -> payments().onPaymentOrder(broken)).isInstanceOf(BusinessException.class);
        payments().onDeadLetter(broken);
        new RefundConsumer(null, decoder, dlt).onDeadLetter(broken);

        @SuppressWarnings("unchecked")
        KafkaTemplate<String, byte[]> down = mock(KafkaTemplate.class);
        when(down.send(anyString(), anyString(), any(byte[].class)))
                .thenReturn(CompletableFuture.failedFuture(new IllegalStateException("broker fora")));
        var adapter = new KafkaSpiPublisherAdapter(down, Clock.systemUTC(), new SchemaRegistryProperties(REGISTRY, true));
        assertThatThrownBy(() -> adapter.refundStatus("m", "D1", "E1", br.com.pixmanager.spigateway.core.domain.enums.SettlementStatus.SETTLED))
                .isInstanceOf(IntegrationException.class);
    }
}
