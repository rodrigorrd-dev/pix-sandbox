package br.com.pixmanager.utilitarios.core.application.service.qr;

import br.com.pixmanager.utilitarios.core.domain.entity.BrCodeFactory;
import br.com.pixmanager.utilitarios.core.port.in.qr.GenerateBrCodeUseCase;

import java.math.BigDecimal;

/** BR-UTL-03. */
public class BrCodeService implements GenerateBrCodeUseCase {

    @Override
    public String staticCode(String key, BigDecimal amount, String name, String city) {
        return BrCodeFactory.staticCode(key, amount, name, city == null ? "SAO PAULO" : city);
    }
}
