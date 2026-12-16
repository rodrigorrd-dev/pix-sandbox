package br.com.pixmanager.utilitarios.shared.security;

import br.com.pixmanager.utilitarios.shared.properties.MtlsProperties;
import br.com.pixmanager.utilitarios.shared.properties.UtilitiesProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.naming.InvalidNameException;
import javax.naming.ldap.LdapName;
import java.io.IOException;
import java.security.cert.X509Certificate;

/** BR-TLS-02: o TLS prova QUEM chama; aqui decide-se se esse chamador (CN) é aceito. */
@Component
public class MtlsCallerFilter extends OncePerRequestFilter {

    private final MtlsProperties mtls;
    private final UtilitiesProperties utilities;

    public MtlsCallerFilter(MtlsProperties mtls, UtilitiesProperties utilities) {
        this.mtls = mtls;
        this.utilities = utilities;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if (request.getLocalPort() == utilities.externalPort()) {                 // BR-TLS-05: terceiros, sem certificado
            if (isThirdPartyRoute(request)) {
                chain.doFilter(request, response);
            } else {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
            return;
        }
        if (!mtls.allowedClients().isEmpty() && !mtls.allowedClients().contains(commonName(request))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        chain.doFilter(request, response);
    }

    private static boolean isThirdPartyRoute(HttpServletRequest request) {
        String path = request.getRequestURI();
        return "POST".equals(request.getMethod()) && path.matches("/webhook-receiver/(ok|fail)/pix")
                || "GET".equals(request.getMethod()) && path.matches("/qr/v2/[A-Za-z0-9.-]+");
    }

    private static String commonName(HttpServletRequest request) {
        if (!(request.getAttribute("jakarta.servlet.request.X509Certificate") instanceof X509Certificate[] certificates)
                || certificates.length == 0) {
            return "";
        }
        try {
            return new LdapName(certificates[0].getSubjectX500Principal().getName()).getRdns().stream()
                    .filter(rdn -> "CN".equalsIgnoreCase(rdn.getType())).map(rdn -> String.valueOf(rdn.getValue()))
                    .findFirst().orElse("");
        } catch (InvalidNameException exception) {
            return "";
        }
    }
}
