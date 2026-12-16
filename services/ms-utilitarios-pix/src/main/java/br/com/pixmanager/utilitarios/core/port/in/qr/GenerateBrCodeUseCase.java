package br.com.pixmanager.utilitarios.core.port.in.qr;

import java.math.BigDecimal;

public interface GenerateBrCodeUseCase {

    String staticCode(String key, BigDecimal amount, String name, String city);
}
