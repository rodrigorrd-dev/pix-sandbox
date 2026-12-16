package br.com.pixmanager.utilitarios.infrastructure;

import br.com.pixmanager.utilitarios.UtilitariosApplication;
import br.com.pixmanager.utilitarios.support.TestPki;
import java.io.InputStream;
import java.net.ServerSocket;
import java.security.KeyStore;
import java.security.cert.CertificateFactory;
import javax.net.ssl.TrustManagerFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.yaml.snakeyaml.Yaml;

import javax.net.ssl.SSLContext;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;


@DisplayName("mTLS (SPEC 05)")
class MtlsIT {

    private static final int EXTERNAL_PORT = freePort();

    @TempDir
    static Path dir;
    private static TestPki pki;
    private static TestPki rogue;
    private static ConfigurableApplicationContext app;

    @BeforeAll
    static void start() throws IOException {
        pki = new TestPki(Files.createDirectory(dir.resolve("casa")))
                .issue("utilitarios").issue("pix-manager").issue("operator").issue("core-ledger");
        rogue = new TestPki(Files.createDirectory(dir.resolve("outra"))).issue("pix-manager");
        app = run(secrets());
    }

    @AfterAll
    static void stop() {
        if (app != null) {
            app.close();
        }
    }

    private static Map<String, String> secrets() {
        Map<String, String> secrets = new LinkedHashMap<>();
        secrets.put("PIX_MTLS_CERTIFICATE", "file:" + pki.certificate("utilitarios"));
        secrets.put("PIX_MTLS_PRIVATE_KEY", "file:" + pki.privateKey("utilitarios"));
        secrets.put("PIX_MTLS_PRIVATE_KEY_PASSWORD", TestPki.PASSWORD);
        secrets.put("PIX_MTLS_CA", "file:" + pki.caCertificate());
        return secrets;
    }

    private static ConfigurableApplicationContext run(Map<String, String> secrets) {
        SpringApplication application = new SpringApplication(UtilitariosApplication.class);
        application.setAdditionalProfiles("local", "mtls");
        Map<String, String> properties = new LinkedHashMap<>(secrets);
        properties.put("server.port", "0");
        properties.put("management.server.port", "0");
        properties.put("management.tracing.enabled", "false");
        properties.put("pix.utilities.load-on-startup", "false");
        properties.put("pix.utilities.external-port", String.valueOf(app == null ? EXTERNAL_PORT : freePort()));
        return application.run(properties.entrySet().stream().map(e -> "--" + e.getKey() + "=" + e.getValue()).toArray(String[]::new));
    }

    private static int port(String name) {
        return app.getEnvironment().getRequiredProperty(name, Integer.class);
    }

    private static HttpResponse<String> get(SSLContext tls, String url) throws IOException, InterruptedException {
        HttpClient.Builder client = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1);
        if (tls != null) {
            client.sslContext(tls);
        }
        try (HttpClient http = client.build()) {
            return http.send(HttpRequest.newBuilder(URI.create(url)).build(), HttpResponse.BodyHandlers.ofString());
        }
    }

    private static String api(String path) {
        return "https://localhost:" + port("local.server.port") + path;
    }

    @Test
    @DisplayName("BR-TLS-01 sem certificado de cliente assinado pela CA o handshake falha")
    void requiresClientCertificate() {
        assertThatThrownBy(() -> get(pki.client(pki, null), api("/nao-existe"))).isInstanceOf(IOException.class);
        assertThatThrownBy(() -> get(rogue.client(pki, "pix-manager"), api("/nao-existe"))).isInstanceOf(IOException.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"pix-manager", "operator"})
    @DisplayName("BR-TLS-02 chamador da lista passa do filtro")
    void acceptsListedCaller(String caller) throws Exception {
        assertThat(get(pki.client(pki, caller), api("/nao-existe")).statusCode()).isEqualTo(404);
    }

    @Test
    @DisplayName("BR-TLS-02 certificado válido mas fora da lista (CN) recebe 403")
    void refusesUnlistedCaller() throws Exception {
        assertThat(get(pki.client(pki, "core-ledger"), api("/nao-existe")).statusCode()).isEqualTo(403);
    }

    @Test
    @DisplayName("BR-TLS-03 com as quatro variáveis uma segunda instância sobe (controle do cenário abaixo)")
    void startsWithAllSecrets() {
        try (ConfigurableApplicationContext second = run(secrets())) {
            assertThat(second.isRunning()).isTrue();
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"PIX_MTLS_CERTIFICATE", "PIX_MTLS_PRIVATE_KEY", "PIX_MTLS_PRIVATE_KEY_PASSWORD", "PIX_MTLS_CA"})
    @DisplayName("BR-TLS-03 faltando uma variável secreta o serviço não sobe")
    void doesNotStartWithoutSecret(String missing) {
        Map<String, String> secrets = secrets();
        secrets.remove(missing);
        assertThatThrownBy(() -> run(secrets).close()).isInstanceOf(RuntimeException.class);
    }

    @Test
    @DisplayName("BR-TLS-04 health fica na porta de gerenciamento, em HTTP, e o compose não a publica")
    void healthOnManagementPort() throws Exception {
        assertThat(get(null, "http://localhost:" + port("local.management.port") + "/actuator/health").statusCode()).isEqualTo(200);
        String yaml = Files.readString(Path.of("src/main/resources/application.yml"));
        assertThat(yaml).containsPattern("port: 8081[^\n]*\n\\s+ssl:\n\\s+enabled: false");
        Map<String, Map<String, Map<String, Object>>> compose = new Yaml().load(Files.readString(Path.of("../../docker-compose.yml")));
        assertThat(String.valueOf(compose.get("services").get("utilitarios").get("ports"))).doesNotContain("8081");
    }

    @Test
    @DisplayName("BR-TLS-05 a porta de terceiros só aceita o webhook e o QR, sem certificado de cliente")
    void externalPortServesThirdPartiesOnly() throws Exception {
        SSLContext anyone = trustingDevCertificate();
        String external = "https://localhost:" + EXTERNAL_PORT;
        assertThat(get(anyone, external + "/qr/v2/ok").statusCode()).isEqualTo(200);
        assertThat(get(anyone, external + "/mock/v1/accounts").statusCode()).isEqualTo(404);
        assertThat(get(anyone, external + "/otp/v1/last?destination=a").statusCode()).isEqualTo(404);
        assertThat(get(anyone, external + "/webhook-receiver/last").statusCode()).isEqualTo(404);
        try (HttpClient http = HttpClient.newBuilder().sslContext(anyone).build()) {
            HttpRequest delivery = HttpRequest.newBuilder(URI.create(external + "/webhook-receiver/ok/pix"))
                    .POST(HttpRequest.BodyPublishers.ofString("{}")).build();
            assertThat(http.send(delivery, HttpResponse.BodyHandlers.ofString()).statusCode()).isEqualTo(200);
        }
    }

    private static SSLContext trustingDevCertificate() throws Exception {
        KeyStore trust = KeyStore.getInstance("PKCS12");
        trust.load(null, null);
        try (InputStream pem = Files.newInputStream(Path.of("../../docker/mocks/dev-cert.pem"))) {
            trust.setCertificateEntry("dev", CertificateFactory.getInstance("X.509").generateCertificate(pem));
        }
        TrustManagerFactory managers = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        managers.init(trust);
        SSLContext context = SSLContext.getInstance("TLS");
        context.init(null, managers.getTrustManagers(), null);
        return context;
    }

    private static int freePort() {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        } catch (IOException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
