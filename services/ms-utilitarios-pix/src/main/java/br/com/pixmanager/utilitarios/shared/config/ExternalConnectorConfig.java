package br.com.pixmanager.utilitarios.shared.config;

import org.apache.catalina.connector.Connector;
import org.apache.coyote.http11.Http11NioProtocol;
import org.apache.tomcat.util.net.SSLHostConfig;
import org.apache.tomcat.util.net.SSLHostConfigCertificate;
import br.com.pixmanager.utilitarios.shared.properties.UtilitiesProperties;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


/** Porta do "mundo externo" (webhook e QR exigem https): TLS com o certificado autoassinado de dev, sem certificado de cliente. */
@Configuration
public class ExternalConnectorConfig {

    @Bean
    WebServerFactoryCustomizer<TomcatServletWebServerFactory> externalConnector(UtilitiesProperties properties) {
        return factory -> {
            Connector connector = new Connector(TomcatServletWebServerFactory.DEFAULT_PROTOCOL);
            connector.setPort(properties.externalPort());
            connector.setScheme("https");
            connector.setSecure(true);
            Http11NioProtocol protocol = (Http11NioProtocol) connector.getProtocolHandler();
            protocol.setSSLEnabled(true);
            SSLHostConfig host = new SSLHostConfig();
            SSLHostConfigCertificate pem = new SSLHostConfigCertificate(host, SSLHostConfigCertificate.Type.RSA);
            pem.setCertificateFile(properties.certificate().toAbsolutePath().toString());
            pem.setCertificateKeyFile(properties.privateKey().toAbsolutePath().toString());
            host.addCertificate(pem);
            connector.addSslHostConfig(host);
            factory.addAdditionalTomcatConnectors(connector);
        };
    }
}
