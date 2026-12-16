package br.com.pixmanager.dictgateway.shared.security;

import br.com.pixmanager.dictgateway.shared.properties.MtlsProperties;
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

    public MtlsCallerFilter(MtlsProperties mtls) {
        this.mtls = mtls;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if (!mtls.allowedClients().isEmpty() && !mtls.allowedClients().contains(commonName(request))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        chain.doFilter(request, response);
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
