package br.com.pixmanager.utilitarios.infrastructure;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.Signature;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "pix.utilities.load-on-startup=false")
@AutoConfigureMockMvc
class UtilitiesApiIT {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    @Test
    @DisplayName("BR-UTL-02 expõe os dados fictícios; conta desconhecida é 404")
    void mockAccounts() throws Exception {
        mvc.perform(get("/mock/v1/accounts")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2));
        mvc.perform(get("/mock/v1/accounts/00000000-0000-0000-0000-000000000002"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.key").value("minha.conta@example.com"));
        mvc.perform(get("/mock/v1/accounts/00000000-0000-0000-0000-000000000009")).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("BR-UTL-03 o copia e cola sai pela API")
    void brCode() throws Exception {
        mvc.perform(post("/mock/v1/br-codes").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"key\":\"a@example.com\",\"amount\":1,\"name\":\"Um nome maior que vinte e cinco caracteres\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.payload").isNotEmpty());
        mvc.perform(post("/mock/v1/br-codes").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("BR-UTL-04 OTP é aceito com 202 e consultado por destino, guardando os 50 últimos")
    void otp() throws Exception {
        for (int i = 0; i <= 50; i++) {
            mvc.perform(post("/otp/v1/messages").contentType(MediaType.APPLICATION_JSON)
                            .content("{\"channel\":\"EMAIL\",\"destination\":\"d" + i + "\",\"code\":\"" + i + "\"}"))
                    .andExpect(status().isAccepted());
        }
        mvc.perform(get("/otp/v1/last").param("destination", "d50")).andExpect(jsonPath("$.code").value("50"));
        mvc.perform(get("/otp/v1/last").param("destination", "d0")).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("BR-UTL-05 o receptor confere o HMAC; no modo fail responde 503 para o ms retentar")
    void webhook() throws Exception {
        String timestamp = String.valueOf(Instant.now().getEpochSecond());
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec("dev-webhook-signing-key-32-bytes!!".getBytes(), "HmacSHA256"));
        String signature = "v1=" + HexFormat.of().formatHex(mac.doFinal((timestamp + ".{\"pix\":[]}").getBytes()));

        mvc.perform(post("/webhook-receiver/ok/pix").header("x-pix-timestamp", timestamp).header("x-pix-signature", signature)
                .content("{\"pix\":[]}")).andExpect(status().isOk());
        mvc.perform(get("/webhook-receiver/last")).andExpect(jsonPath("$.signatureValid").value(true))
                .andExpect(jsonPath("$.timestampFresh").value(true));
        mvc.perform(post("/webhook-receiver/fail/pix").content("não é json")).andExpect(status().isServiceUnavailable());
        mvc.perform(get("/webhook-receiver/last")).andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("BR-UTL-06 o payload JWS é assinado com RS256 pelo certificado enviado no x5c; o adulterado não confere")
    void signedQrPayload() throws Exception {
        assertThat(verifies("ok")).isTrue();
        assertThat(verifies("v-12.34")).isTrue();
        assertThat(verifies("adulterado")).isFalse();
    }

    private boolean verifies(String name) throws Exception {
        String[] jws = mvc.perform(get("/qr/v2/" + name)).andExpect(status().isOk()).andReturn().getResponse()
                .getContentAsString().split("\\.");
        X509Certificate certificate;
        try (InputStream pem = Files.newInputStream(Path.of("../../docker/mocks/dev-cert.pem"))) {
            certificate = (X509Certificate) CertificateFactory.getInstance("X.509").generateCertificate(pem);
        }
        assertThat(mapper.readTree(Base64.getUrlDecoder().decode(jws[0])).at("/x5c/0").asText())
                .isEqualTo(Base64.getEncoder().encodeToString(certificate.getEncoded()));
        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initVerify(certificate);
        signature.update((jws[0] + "." + jws[1]).getBytes());
        return signature.verify(Base64.getUrlDecoder().decode(jws[2]));
    }
}
