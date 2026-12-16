package br.com.pixmanager.spigateway.shared.messaging;

import io.micrometer.core.instrument.MeterRegistry;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Mensagem na DLT: log sem o payload (PII) e métrica {@code pix_dlt_messages_total{topic}}. */
@Component
public class DltMetrics {

    private static final Logger log = LoggerFactory.getLogger(DltMetrics.class);

    private final MeterRegistry registry;

    public DltMetrics(MeterRegistry registry) {
        this.registry = registry;
    }

    public void onDeadLetter(ConsumerRecord<String, byte[]> record) {
        log.error("Mensagem na DLT: topic={} partition={} offset={} key={}", record.topic(), record.partition(),
                record.offset(), record.key());
        registry.counter("pix.dlt.messages", "topic", record.topic()).increment();
    }
}
