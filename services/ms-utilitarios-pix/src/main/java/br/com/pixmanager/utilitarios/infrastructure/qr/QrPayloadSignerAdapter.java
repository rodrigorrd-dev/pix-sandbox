package br.com.pixmanager.utilitarios.infrastructure.qr;

import br.com.pixmanager.utilitarios.core.port.out.qr.QrPayloadSignerPortOut;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import br.com.pixmanager.utilitarios.shared.properties.UtilitiesProperties;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;
import java.util.List;
import java.util.Map;

/** JWS RS256 com o certificado autoassinado de DEV (x5c), como o PSP de um recebedor faria. */
@Component
public class QrPayloadSignerAdapter implements QrPayloadSignerPortOut {

    private final ObjectMapper mapper;
    private final Path certificate;
    private final Path privateKey;

    public QrPayloadSignerAdapter(ObjectMapper mapper, UtilitiesProperties properties) {
        this.mapper = mapper;
        this.certificate = properties.certificate();
        this.privateKey = properties.privateKey();
    }

    @Override
    public String sign(Map<String, Object> payload, Map<String, Object> signedInstead) {
        try {
            String header = encode(Map.of("alg", "RS256", "typ", "JWT", "x5c", List.of(pemBody(certificate))));
            Signature signature = Signature.getInstance("SHA256withRSA");
            signature.initSign(key());
            signature.update((header + "." + encode(signedInstead)).getBytes(StandardCharsets.US_ASCII));
            return header + "." + encode(payload) + "." + Base64.getUrlEncoder().withoutPadding().encodeToString(signature.sign());
        } catch (IOException | GeneralSecurityException exception) {
            throw new IllegalStateException("Não foi possível assinar o payload do QR", exception);
        }
    }

    private String encode(Map<String, Object> json) throws JsonProcessingException {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(mapper.writeValueAsBytes(json));
    }

    private PrivateKey key() throws IOException, GeneralSecurityException {
        return KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(Base64.getDecoder().decode(pemBody(privateKey))));
    }

    private static String pemBody(Path file) throws IOException {
        return Files.readAllLines(file).stream().filter(line -> !line.startsWith("-----")).reduce("", String::concat);
    }
}
