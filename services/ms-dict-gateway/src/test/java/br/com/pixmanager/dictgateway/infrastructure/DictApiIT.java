package br.com.pixmanager.dictgateway.infrastructure;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/** Sem o perfil de fallback: aqui a chave desconhecida é 404 (BR-DICT-06, desligado). */
@SpringBootTest(properties = "pix.dict.external-fallback=false")
@AutoConfigureMockMvc
@Testcontainers
class DictApiIT {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    private record Answer(int status, JsonNode body) {}

    private Answer send(String url, Object body) throws Exception {
        var response = mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(body)))
                .andReturn().getResponse();
        String text = response.getContentAsString();
        return new Answer(response.getStatus(), text.isEmpty() ? null : mapper.readTree(text));
    }

    private static Map<String, Object> entry(String key, String account) {
        return Map.of("keyType", "EMAIL", "key", key,
                "account", Map.of("ispb", "12345678", "branch", "0001", "number", account, "type", "CACC"),
                "holder", Map.of("documentType", "CPF", "document", "39053344705", "name", "Teste"));
    }

    @Test
    @DisplayName("BR-DICT-02 chave de outra conta é 409 em problem+json")
    void conflict() throws Exception {
        String key = UUID.randomUUID() + "@example.com";
        assertThat(send("/dict/v1/entries", entry(key, "100002")).status()).isEqualTo(200);
        Answer refused = send("/dict/v1/entries", entry(key, "999999"));
        assertThat(refused.status()).isEqualTo(409);
        assertThat(refused.body().get("code").asText()).isNotBlank();
    }

    @Test
    @DisplayName("BR-DICT-04 a consulta devolve titular e conta")
    void lookup() throws Exception {
        String key = UUID.randomUUID() + "@example.com";
        send("/dict/v1/entries", entry(key, "100002"));
        JsonNode found = send("/dict/v1/entries/lookup", Map.of("keyType", "EMAIL", "key", key)).body();
        assertThat(found.at("/owner/name").asText()).isEqualTo("Teste");
        assertThat(found.at("/account/number").asText()).isEqualTo("100002");
    }

    @Test
    @DisplayName("BR-DICT-03 remover duas vezes dá o mesmo resultado")
    void deletionIsIdempotent() throws Exception {
        String key = UUID.randomUUID() + "@example.com";
        send("/dict/v1/entries", entry(key, "100002"));
        assertThat(send("/dict/v1/entries/deletion", Map.of("key", key)).status()).isEqualTo(200);
        assertThat(send("/dict/v1/entries/deletion", Map.of("key", key)).status()).isEqualTo(200);
    }

    @Test
    @DisplayName("BR-DICT-05 BR-DICT-06 chave inexistente, ou desconhecida com o fallback desligado, é 404")
    void unknownKeys() throws Exception {
        for (String key : new String[]{"naoexiste@example.com", "outra@example.com"}) {
            assertThat(send("/dict/v1/entries/lookup", Map.of("keyType", "EMAIL", "key", key)).status()).isEqualTo(404);
        }
    }

    @Test
    @DisplayName("BR-DICT-07 pedido de recuperação devolve id e o cancelamento é idempotente")
    void fundsRecovery() throws Exception {
        Answer opened = send("/dict/v1/funds-recoveries", Map.of("endToEndId", "E1", "layer", 1));
        assertThat(opened.status()).isEqualTo(201);
        String url = "/dict/v1/funds-recoveries/" + opened.body().get("id").asText() + "/cancellation";
        assertThat(send(url, Map.of()).status()).isEqualTo(200);
        assertThat(send(url, Map.of()).status()).isEqualTo(200);
    }

    @Test
    @DisplayName("NFR-03 corpo inválido é 400")
    void invalidPayload() throws Exception {
        assertThat(send("/dict/v1/entries", Map.of("key", "sem-conta")).status()).isEqualTo(400);
    }
}
