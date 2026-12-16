package br.com.pixmanager.utilitarios.core;

import br.com.pixmanager.utilitarios.core.application.service.mockdata.MockDataService;
import br.com.pixmanager.utilitarios.core.application.service.otp.OtpInboxService;
import br.com.pixmanager.utilitarios.core.application.service.qr.BrCodeService;
import br.com.pixmanager.utilitarios.core.application.service.qr.QrPayloadService;
import br.com.pixmanager.utilitarios.core.application.service.webhook.WebhookReceiverService;
import br.com.pixmanager.utilitarios.core.domain.entity.MockAccount;
import br.com.pixmanager.utilitarios.core.domain.entity.OtpMessage;
import br.com.pixmanager.utilitarios.core.port.out.bank.BankPortOut;
import br.com.pixmanager.utilitarios.infrastructure.store.InMemoryMessageStoreAdapter;
import br.com.pixmanager.utilitarios.shared.exception.NotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UtilitiesServicesTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-01-01T12:00:00Z"), ZoneOffset.UTC);
    private final InMemoryMessageStoreAdapter store = new InMemoryMessageStoreAdapter();

    @Test
    @DisplayName("BR-UTL-01/02 carrega contas e chaves; conta desconhecida é 404")
    void mockData() {
        List<String> calls = new ArrayList<>();
        var service = new MockDataService(new BankPortOut() {
            public void openAccount(MockAccount account) { calls.add("account"); }
            public void registerKey(MockAccount account) { calls.add("key"); }
        }, MockAccount.dataset("12345678"));

        service.load();

        assertThat(calls).hasSize(service.accounts().size() * 2);
        assertThat(service.account(service.accounts().getFirst().accountId())).isNotNull();
        assertThatThrownBy(() -> service.account(UUID.randomUUID())).isInstanceOf(NotFoundException.class);
    }

    @Test
    @DisplayName("BR-UTL-03 BR Code estático com chave, valor e CRC16")
    void staticBrCode() {
        String code = new BrCodeService().staticCode("minha.conta@example.com", new BigDecimal("50"), "Minha Conta", null);
        assertThat(code).startsWith("000201010211").contains("br.gov.bcb.pix", "minha.conta@example.com", "540550.00")
                .matches(".*6304[0-9A-F]{4}");
    }

    @Test
    @DisplayName("BR-UTL-04 guarda o último código por destino")
    void otpInbox() {
        var inbox = new OtpInboxService(store);
        inbox.accept(new OtpMessage("EMAIL", "a@example.com", "111", 60));
        inbox.accept(new OtpMessage("EMAIL", "a@example.com", "222", 60));
        assertThat(inbox.last("a@example.com").code()).isEqualTo("222");
        assertThatThrownBy(() -> inbox.last("b@example.com")).isInstanceOf(NotFoundException.class);
    }

    @Test
    @DisplayName("BR-UTL-05 confere assinatura e idade do webhook")
    void webhookSignature() throws Exception {
        byte[] key = "chave-de-teste".getBytes(StandardCharsets.UTF_8);
        var receiver = new WebhookReceiverService(store, key, CLOCK);
        assertThatThrownBy(receiver::last).isInstanceOf(NotFoundException.class);
        String timestamp = String.valueOf(CLOCK.instant().getEpochSecond());
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(key, "HmacSHA256"));
        String signature = "v1=" + HexFormat.of().formatHex(mac.doFinal((timestamp + ".{}").getBytes(StandardCharsets.UTF_8)));

        receiver.receive("ok", timestamp, signature, "{}");
        assertThat(receiver.last().signatureValid()).isTrue();
        assertThat(receiver.last().timestampFresh()).isTrue();

        receiver.receive("ok", "0", "v1=errada", "{}");
        assertThat(receiver.last().signatureValid()).isFalse();
        assertThat(receiver.last().timestampFresh()).isFalse();
    }

    @Test
    @DisplayName("BR-UTL-06 cenários de QR dinâmico")
    void qrScenarios() {
        var service = new QrPayloadService((payload, signed) -> payload.toString() + "|" + signed.toString(), CLOCK);
        assertThat(service.payload("ok")).isNotBlank();
        for (String scenario : List.of("expirado", "removido", "adulterado")) {
            assertThat(service.payload(scenario)).isNotEqualTo(service.payload("ok"));
        }
    }
}
