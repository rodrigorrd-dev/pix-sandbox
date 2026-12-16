package br.com.pixmanager.utilitarios.core.port.in.otp;

import br.com.pixmanager.utilitarios.core.domain.entity.OtpMessage;

public interface OtpInboxUseCase {

    void accept(OtpMessage message);

    OtpMessage last(String destination);
}
