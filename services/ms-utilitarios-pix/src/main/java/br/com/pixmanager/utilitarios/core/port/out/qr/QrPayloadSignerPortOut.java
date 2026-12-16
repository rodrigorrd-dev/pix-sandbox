package br.com.pixmanager.utilitarios.core.port.out.qr;

import java.util.Map;

public interface QrPayloadSignerPortOut {

    /** JWS com {@code payload}; a assinatura cobre {@code signedInstead} (diferente só no cenário "adulterado"). */
    String sign(Map<String, Object> payload, Map<String, Object> signedInstead);
}
