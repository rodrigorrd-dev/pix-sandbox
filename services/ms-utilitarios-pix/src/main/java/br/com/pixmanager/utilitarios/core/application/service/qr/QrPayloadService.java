package br.com.pixmanager.utilitarios.core.application.service.qr;

import br.com.pixmanager.utilitarios.core.port.in.qr.QrPayloadUseCase;
import br.com.pixmanager.utilitarios.core.port.out.qr.QrPayloadSignerPortOut;

import java.time.Clock;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

/** BR-UTL-06. */
public class QrPayloadService implements QrPayloadUseCase {

    private final QrPayloadSignerPortOut signer;
    private final Clock clock;

    public QrPayloadService(QrPayloadSignerPortOut signer, Clock clock) {
        this.signer = signer;
        this.clock = clock;
    }

    @Override
    public String payload(String name) {
        String amount = name.startsWith("v-") ? name.substring(2) : "25.00";
        String txid = ("mock" + name).replaceAll("[^A-Za-z0-9]", "") + "0".repeat(26);
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("txid", txid.substring(0, 26));
        payload.put("revisao", 0);
        payload.put("calendario", Map.of("criacao", clock.instant().minus(name.equals("expirada") ? Duration.ofHours(2) : Duration.ZERO).toString(),
                "expiracao", 3600));
        payload.put("status", name.equals("paga") ? "CONCLUIDA" : "ATIVA");
        payload.put("chave", "123e4567-e89b-42d3-a456-426655440000");
        payload.put("valor", Map.of("original", amount));
        Map<String, Object> signed = new LinkedHashMap<>(payload);
        if (name.equals("adulterado")) {
            signed.put("valor", Map.of("original", "0.01"));
        }
        return signer.sign(payload, signed);
    }
}
