package br.com.pixmanager.utilitarios.core.application.service.webhook;

import br.com.pixmanager.utilitarios.core.domain.entity.WebhookDelivery;
import br.com.pixmanager.utilitarios.core.port.in.webhook.WebhookReceiverUseCase;
import br.com.pixmanager.utilitarios.core.port.out.store.MessageStorePortOut;
import br.com.pixmanager.utilitarios.shared.constant.ErrorCodes;
import br.com.pixmanager.utilitarios.shared.exception.NotFoundException;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Clock;
import java.util.HexFormat;

/** BR-UTL-05: confere HMAC-SHA256 de {@code timestamp.corpo} e a idade do envio. */
public class WebhookReceiverService implements WebhookReceiverUseCase {

    private final MessageStorePortOut store;
    private final byte[] signingKey;
    private final Clock clock;

    public WebhookReceiverService(MessageStorePortOut store, byte[] signingKey, Clock clock) {
        this.store = store;
        this.signingKey = signingKey.clone();
        this.clock = clock;
    }

    @Override
    public void receive(String mode, String timestamp, String signature, String body) {
        byte[] expected = ("v1=" + hmac(timestamp + "." + body)).getBytes(StandardCharsets.UTF_8);
        boolean valid = MessageDigest.isEqual(expected, signature.getBytes(StandardCharsets.UTF_8));
        boolean fresh = timestamp.matches("[0-9]{1,12}")
                && Math.abs(clock.instant().getEpochSecond() - Long.parseLong(timestamp)) <= 300;
        store.save(new WebhookDelivery(mode, valid, fresh, body));
    }

    @Override
    public WebhookDelivery last() {
        return store.lastWebhook().orElseThrow(() -> new NotFoundException(ErrorCodes.NOT_FOUND, "nenhum webhook recebido"));
    }

    private String hmac(String content) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(signingKey, "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(content.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("HMAC indisponível", exception);
        }
    }
}
