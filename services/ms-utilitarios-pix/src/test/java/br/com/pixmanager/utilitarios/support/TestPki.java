package br.com.pixmanager.utilitarios.support;

import javax.crypto.Cipher;
import javax.crypto.EncryptedPrivateKeyInfo;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManagerFactory;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.AlgorithmParameters;
import java.security.GeneralSecurityException;
import java.security.Key;
import java.security.KeyStore;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/** PKI descartável dos testes de mTLS (SPEC 05): gerada com o keytool do JDK em um diretório temporário, nada é versionado. */
public final class TestPki {

    public static final String PASSWORD = "senha-de-teste";
    private final Path dir;

    public TestPki(Path dir) {
        this.dir = dir;
        keytool(store(), "-genkeypair", "-alias", "ca", "-keyalg", "EC", "-groupname", "secp256r1", "-dname", "CN=ca-de-teste",
                "-ext", "bc:c=ca:true", "-ext", "ku:c=keyCertSign", "-validity", "2");
        keytool(store(), "-exportcert", "-rfc", "-alias", "ca", "-file", caCertificate().toString());
    }

    public Path caCertificate() {
        return dir.resolve("ca.crt");
    }

    public Path certificate(String commonName) {
        return dir.resolve(commonName + ".crt");
    }

    public Path privateKey(String commonName) {
        return dir.resolve(commonName + ".key");
    }

    /** Par assinado pela CA, com a chave privada cifrada (PKCS#8, AES-256), como o gen-mtls-certs.sh. */
    public TestPki issue(String commonName) {
        keytool(store(), "-genkeypair", "-alias", commonName, "-keyalg", "EC", "-groupname", "secp256r1", "-dname", "CN=" + commonName,
                "-validity", "2");
        Path request = dir.resolve(commonName + ".csr");
        keytool(store(), "-certreq", "-alias", commonName, "-file", request.toString());
        keytool(store(), "-gencert", "-rfc", "-alias", "ca", "-infile", request.toString(), "-outfile",
                certificate(commonName).toString(), "-ext", "san=dns:localhost,ip:127.0.0.1", "-ext", "eku=serverAuth,clientAuth",
                "-validity", "2");
        try {
            String password = "PBEWithHmacSHA256AndAES_256";
            Cipher cipher = Cipher.getInstance(password);
            cipher.init(Cipher.ENCRYPT_MODE, SecretKeyFactory.getInstance(password).generateSecret(new PBEKeySpec(PASSWORD.toCharArray())));
            byte[] sealed = cipher.doFinal(key(commonName).getEncoded());
            AlgorithmParameters parameters = AlgorithmParameters.getInstance("PBES2");   // o nome do cipher não tem OID próprio
            parameters.init(cipher.getParameters().getEncoded());
            byte[] encrypted = new EncryptedPrivateKeyInfo(parameters, sealed).getEncoded();
            // só o cabeçalho PEM: a chave é gerada na hora e não é versionada
            Files.writeString(privateKey(commonName), "-----BEGIN ENCRYPTED PRIVATE KEY-----\n"   // gitleaks:allow
                    + Base64.getMimeEncoder(64, "\n".getBytes()).encodeToString(encrypted) + "\n-----END ENCRYPTED PRIVATE KEY-----\n");
        } catch (GeneralSecurityException | IOException exception) {
            throw new IllegalStateException(exception);
        }
        return this;
    }

    /** Cliente que confia na CA; {@code commonName == null} = não apresenta certificado. */
    public SSLContext client(TestPki trusted, String commonName) {
        try {
            KeyStore trust = empty();
            trust.setCertificateEntry("ca", read(trusted.caCertificate()));
            TrustManagerFactory trustManagers = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
            trustManagers.init(trust);
            KeyManagerFactory keyManagers = null;
            if (commonName != null) {
                KeyStore identity = empty();
                identity.setKeyEntry("client", key(commonName), PASSWORD.toCharArray(), new Certificate[]{read(certificate(commonName))});
                keyManagers = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
                keyManagers.init(identity, PASSWORD.toCharArray());
            }
            SSLContext context = SSLContext.getInstance("TLS");
            context.init(keyManagers == null ? null : keyManagers.getKeyManagers(), trustManagers.getTrustManagers(), null);
            return context;
        } catch (GeneralSecurityException | IOException exception) {
            throw new IllegalStateException(exception);
        }
    }

    private Path store() {
        return dir.resolve("pki.p12");
    }

    private Key key(String commonName) throws GeneralSecurityException, IOException {
        KeyStore keys = KeyStore.getInstance(store().toFile(), PASSWORD.toCharArray());
        return keys.getKey(commonName, PASSWORD.toCharArray());
    }

    private static KeyStore empty() throws GeneralSecurityException, IOException {
        KeyStore store = KeyStore.getInstance("PKCS12");
        store.load(null, null);
        return store;
    }

    private static Certificate read(Path pem) throws GeneralSecurityException, IOException {
        try (InputStream input = Files.newInputStream(pem)) {
            return CertificateFactory.getInstance("X.509").generateCertificate(input);
        }
    }

    private static void keytool(Path store, String... arguments) {
        List<String> command = new ArrayList<>(List.of(Path.of(System.getProperty("java.home"), "bin", "keytool").toString()));
        command.addAll(List.of(arguments));
        command.addAll(List.of("-keystore", store.toString(), "-storetype", "PKCS12", "-storepass", PASSWORD, "-noprompt"));
        try {
            Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
            String output = new String(process.getInputStream().readAllBytes());
            if (process.waitFor() != 0) {
                throw new IllegalStateException("keytool falhou: " + output);
            }
        } catch (IOException exception) {
            throw new IllegalStateException(exception);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(exception);
        }
    }
}
