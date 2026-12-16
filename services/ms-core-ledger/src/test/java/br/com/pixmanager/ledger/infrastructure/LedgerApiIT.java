package br.com.pixmanager.ledger.infrastructure;

import br.com.pixmanager.ledger.api.messaging.account.PixReceivedConsumer;
import br.com.pixmanager.events.v1.EventEnvelope;
import br.com.pixmanager.events.v1.PixReceivedEvent;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.confluent.kafka.serializers.KafkaAvroSerializer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest(properties = {"spring.kafka.listener.auto-startup=false", "pix.ledger.simulations=true",
        "pix.kafka.schema-registry-url=mock://ledger-api"})
@AutoConfigureMockMvc
@Testcontainers
class LedgerApiIT {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired PixReceivedConsumer consumer;

    private record Answer(int status, JsonNode body) {}

    private Answer call(MockHttpServletRequestBuilder request) throws Exception {
        var response = mvc.perform(request).andReturn().getResponse();
        String body = response.getContentAsString();
        return new Answer(response.getStatus(), body.isEmpty() ? null : mapper.readTree(body));
    }

    private Answer send(String url, Object body) throws Exception {
        return call(post(url).contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(body)));
    }

    private UUID account(String balance) throws Exception {
        UUID id = UUID.randomUUID();
        assertThat(send("/ledger/v1/accounts", Map.of("accountId", id, "holderName", "Teste", "initialBalance", balance)).status())
                .isEqualTo(200);
        return id;
    }

    private Answer reserve(String key, UUID account, String amount) throws Exception {
        return send("/ledger/v1/reservations",
                Map.of("idempotencyKey", key, "accountId", account, "amount", new BigDecimal(amount), "purpose", "PAYMENT"));
    }

    private JsonNode statement(UUID account) throws Exception {
        return call(get("/ledger/v1/accounts/{id}/statement", account)).body();
    }

    private String balance(UUID account) throws Exception {
        return call(get("/ledger/v1/accounts/{id}", account)).body().get("balance").asText();
    }

    private static String key() {
        return UUID.randomUUID().toString();
    }

    @Test
    @DisplayName("BR-LDG-04 recusas de negócio saem como 422 em problem+json, com o código do contrato")
    void refusals() throws Exception {
        UUID id = account("10.00");
        String decided = key();
        reserve(decided, id, "1.00");
        send("/ledger/v1/reservations/" + decided + "/confirmation", Map.of());
        assertRefused(reserve(key(), id, "100.00"), "INSUFFICIENT_FUNDS");
        assertRefused(reserve(key(), UUID.randomUUID(), "1.00"), "ACCOUNT_NOT_FOUND");
        assertRefused(send("/ledger/v1/reservations/" + key() + "/confirmation", Map.of()), "RESERVATION_NOT_FOUND");
        assertRefused(send("/ledger/v1/reservations/" + decided + "/cancellation", Map.of()), "RESERVATION_ALREADY_DECIDED");
    }

    private static void assertRefused(Answer answer, String code) {
        assertThat(answer.status()).isEqualTo(422);
        assertThat(answer.body().get("code").asText()).isEqualTo(code);
        assertThat(answer.body().get("type").asText()).endsWith(code);
    }

    @Test
    @DisplayName("BR-LDG-06 débito e crédito geram lançamento no extrato; cancelamento não move saldo nem lança")
    void everyMovementIsPosted() throws Exception {
        UUID id = account("100.00");
        String cancelled = key();
        reserve(cancelled, id, "5.00");
        send("/ledger/v1/reservations/" + cancelled + "/cancellation", Map.of());
        assertThat(statement(id)).isEmpty();

        String confirmed = key();
        reserve(confirmed, id, "40.00");
        send("/ledger/v1/reservations/" + confirmed + "/confirmation", Map.of());
        pixReceived(id, "15.00", "E-CREDITO-" + id);
        pixReceived(id, "15.00", "E-CREDITO-" + id);

        JsonNode postings = statement(id);
        assertThat(postings).hasSize(2);
        assertThat(postings.get(0).get("direction").asText()).isEqualTo("CREDIT");
        assertThat(postings.get(1).get("direction").asText()).isEqualTo("DEBIT");
        assertThat(balance(id)).isEqualTo("75.00");
    }

    private void pixReceived(UUID account, String amount, String endToEndId) {
        PixReceivedEvent event = PixReceivedEvent.newBuilder()
                .setEnvelope(EventEnvelope.newBuilder().setEventId(UUID.randomUUID()).setIspb("12345678").setEventType("PixReceived")
                        .setOccurredAt(Instant.now()).setAggregateId(endToEndId).build())
                .setEndToEndId(endToEndId).setReceiverAccountId(account).setAmount(new BigDecimal(amount))
                .setSettledAt(Instant.now()).setReconciliationStatus("NO_CHARGE").build();
        try (KafkaAvroSerializer serializer = new KafkaAvroSerializer()) {
            serializer.configure(Map.of("schema.registry.url", "mock://ledger-api", "avro.use.logical.type.converters", true), false);
            byte[] bytes = serializer.serialize(PixReceivedConsumer.TOPIC, event);
            consumer.onPixReceived(new ConsumerRecord<>(PixReceivedConsumer.TOPIC, 0, 0, endToEndId, bytes));
            consumer.onDeadLetter(new ConsumerRecord<>(PixReceivedConsumer.TOPIC + ".dlt", 0, 0, endToEndId, bytes));
        }
    }

    @ParameterizedTest
    @CsvSource({"99.99,422,INSUFFICIENT_FUNDS", "66.66,422,ACCOUNT_BLOCKED", "50.50,503,"})
    @DisplayName("BR-LDG-07 gatilhos de dev simulam recusa e indisponibilidade do core")
    void devTriggers(String amount, int status, String code) throws Exception {
        UUID id = account("1000.00");
        Answer answer = reserve(key(), id, amount);
        assertThat(answer.status()).isEqualTo(status);
        if (code != null) {
            assertThat(answer.body().get("code").asText()).isEqualTo(code);
        }
    }

    @Test
    @DisplayName("NFR-03 requisição inválida é 400 e conta inexistente é 404")
    void invalidRequests() throws Exception {
        assertThat(send("/ledger/v1/accounts", Map.of("holderName", "sem id")).status()).isEqualTo(400);
        assertThat(call(get("/ledger/v1/accounts/nao-e-uuid")).status()).isEqualTo(400);
        assertThat(call(get("/ledger/v1/accounts/{id}", UUID.randomUUID())).status()).isEqualTo(404);
    }
}
